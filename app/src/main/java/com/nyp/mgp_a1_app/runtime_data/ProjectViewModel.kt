package com.nyp.mgp_a1_app.runtime_data

import android.util.Log
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.state.ProjectSyncState
import com.nyp.mgp_a1_app.state.UIProjectSyncState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.filter
import kotlin.collections.map
import kotlin.random.Random
import kotlin.random.nextUInt

class ProjectViewModel(
    private var dbVM: DatabaseViewModel
) : ViewModel() {

    private val _projectList = MutableStateFlow(MockInit.startupProjectList())
    private val _projectInFocus = MutableStateFlow<Project?>(null)
    val projectInFocus = _projectInFocus.asStateFlow()
    private val _focusedProjectSyncState = MutableStateFlow<UIProjectSyncState>(UIProjectSyncState.Unsynced)
    val focusedProjectSyncState = _focusedProjectSyncState.asStateFlow()

    /**
     * this is not thread safe, so all modification must be done in the main thread
     */
    private val _dirtyProjects = SnapshotStateMap<UInt, Project>()
    val dirtyProjects get() = _dirtyProjects.toMap()
    val dirtyProjectsAsList get() = _dirtyProjects.values.toList()
    private val _taskList = MutableStateFlow<List<TaskRelation>>(emptyList())
    /**
     * depends on [_taskListIsAvailable] == true
     */
    val taskList = _taskList.asStateFlow()
    private val _taskListIsAvailable = MutableStateFlow(true)
    /**
     * depends on [syncingProjects] == false
     */
    val taskListIsAvailable = _taskListIsAvailable.asStateFlow()
    private val _syncingProjects = MutableStateFlow(false)
    val syncingProjects = _syncingProjects.asStateFlow()
    val hasDirtyProject get() = _dirtyProjects.isNotEmpty()
    private val _fixingDirtyList = MutableStateFlow(false)
    val fixingDirtyList = _fixingDirtyList.asStateFlow()


    fun observeDirty() {
        _dirtyProjects.toMap()
        println("ProjectViewModel.observeDirty() | ${_dirtyProjects.values.toList()}")
    }

    /**
     * internally uses remember to cache list
     *
     * @return
     * if [syncingProjects], return [emptyList]
     *
     * else return combined [_projectList] and [_dirtyProjects] filtered with { [Project.versionID] != [Project.INVALID_VERSION_ID] }
     */
    @Composable
    fun getProjects(): List<Project> {
        val syncingProjects = syncingProjects.collectAsState().value
        val projectList = _projectList.collectAsState().value
        val dirtyProjects = dirtyProjectsAsList

        return remember(syncingProjects, projectList, dirtyProjects) {
            getFilterProjects(syncingProjects, projectList, dirtyProjects)
        }
    }

    private fun buildProjectList_Internal(): List<Project> {
        return getFilterProjects(
            _syncingProjects.value,
            _projectList.value,
            dirtyProjectsAsList
        )
    }

    private fun getFilterProjects(syncingProjects: Boolean, projectList: List<Project>, dirtyProjects: List<Project>, filter: ((Project) -> Boolean)? = null): List<Project> {
        return if (syncingProjects)
            emptyList()
        else {
            (projectList + dirtyProjects).distinctBy {
                it.id
            }.filter {
                it.versionID != Project.INVALID_VERSION_ID &&
                        ((filter != null && filter.invoke(it)) || filter == null)
            }
        }
    }


    private fun generateNewProjectID(): UInt {
        var newID = Project.INVALID_ID
        val list = buildProjectList_Internal()

        do {
            newID = Random.nextUInt()
        } while (list.any { it.id == newID })

        return newID
    }

    /**
     * calling [observeDirty] in a composable will allow this to trigger a recomposition
     */
    fun updateTask(
        projectID: UInt,
        inputColumn: ProjectColumn,
        inputTask: Task,
        change: (Task) -> Unit
    ) = updateColumn(projectID, inputColumn) { column ->
        val foundTask = column.taskList.find { task ->
            task === inputTask
        }
        if (foundTask == null) {
            println("ProjectViewModel.updateTask() | foundTask is null")
            return@updateColumn
        }
        change(foundTask)
    }

    /**
     * calling [observeDirty] in a composable will allow this to trigger a recomposition
     */
    fun updateColumn(
        projectID: UInt,
        inputColumn: ProjectColumn,
        change: (ProjectColumn) -> Unit
    ) = updateProject(projectID) { project ->
        val foundCol = project.columnList.find { column ->
            column === inputColumn
        }
        if (foundCol == null) {
            println("ProjectViewModel.updateProject() | foundCol is null")
            return@updateProject
        }
        change(foundCol)
    }

    /**
     * calling [observeDirty] in a composable will allow this to trigger a recomposition
     */
    fun makeNewProject(name: String, description: String? = null) {
        println("ProjectViewModel.makeNewProject() | called with name: $name and description: $description")

        if (!_syncingProjects.value) {
            val newID = generateNewProjectID()
            _dirtyProjects[newID] = Project(newID, name, description ?: "")
            println("ProjectViewModel.makeNewProject() | generated newID $newID and created project in dirty list")
        }

        println("ProjectViewModel.makeNewProject() | ended")
    }

    /**
     * calling [observeDirty] in a composable will allow this to trigger a recomposition
     */
     fun updateProject(
        projectID: UInt,
        change: (Project) -> Unit
     ) = modifyProject(projectID, change)

    /**
     * calling [observeDirty] in a composable will allow this to trigger a recomposition
     */
    fun deleteProject(
        projectID: UInt
    ) = modifyProject(projectID, overrideNewVersion = 0u)

    private fun modifyProject(projectID: UInt, change: ((Project) -> Unit)? = null, overrideNewVersion: UInt? = null) {
        println("ProjectViewModel.modifyProject() | called with projectID $projectID")

        if (!_syncingProjects.value) {

            val dirtyProject = _dirtyProjects[projectID]

            if (dirtyProject != null) {
                println("ProjectViewModel.modifyProject() | found project in dirty list, copying")
                val copied = dirtyProject.copy(
                    newVersionID = overrideNewVersion
                )
                if (change != null) {
                    println("ProjectViewModel.modifyProject() | has changes, applying")
                    change(copied)
                }
                _dirtyProjects[projectID] = copied
                return
            }

            val project = _projectList.value.find { it.id == projectID }

            if (project != null) {
                println("ProjectViewModel.modifyProject() | no project in dirty list, copying to dirty list")
                project.syncState.value = ProjectSyncState.UNSYNCED
                val copied = project.copy(
                    newVersionID = overrideNewVersion ?: (project.versionID + 1u)
                )
                if (change != null) {
                    println("ProjectViewModel.modifyProject() | has changes, applying")
                    change(copied)
                }
                _dirtyProjects[projectID] = copied
            }
        }

        println("ProjectViewModel.modifyProject() | ended")
    }

    /**
     * @param onFinish
     * takes in a boolean indicating whether tried fixing
     */
    fun tryFixAllDirty(onFinish: ((Boolean) -> Unit)? = null) {
        println("ProjectViewModel.tryFixAllDirty() | called")

        if (_syncingProjects.value || !hasDirtyProject) {
            println("ProjectViewModel.tryFixAllDirty() | finished without changes")
            onFinish?.invoke(false)
            return
        }

        viewModelScope.launch {

            println("ProjectViewModel.tryFixAllDirty() | _dirtyProjects.size ${_dirtyProjects.size}")

            _dirtyProjects.keys.toList().forEach {
                if (deepDirtyCheck(it))
                    saveProjectToCloud(it)
                else {
                    println("ProjectViewModel.tryFixAllDirty() | project of id $it is not truly dirty, removing from dirty list")
                    _dirtyProjects.remove(it)
                }
            }

            _syncingProjects.first { !it }

            println("ProjectViewModel.tryFixAllDirty() | _dirtyProjects.values: ${_dirtyProjects.values.toList()}")

            var count = 0
            _projectList.value.forEach {
                println("try fix all dirty test: ${it.syncState.value}")
                if (it.syncState.value != ProjectSyncState.SYNCED)
                    count++
            }

            if (count > 0) {
                dbVM.utilityVM.sendSnackbarMessage(
                    "$count project has failed update to cloud",
                    "try again?"
                ) { result ->
                    when (result) {
                        SnackbarResult.Dismissed -> {}
                        SnackbarResult.ActionPerformed -> tryFixAllDirty()
                    }
                }
            }
            else
                dbVM.utilityVM.sendSnackbarMessage("all dirty projects has successfully updated to cloud")

            println("ProjectViewModel.tryFixAllDirty() | finished")

            onFinish?.invoke(true)
        }
    }

    /**
     * @param onFinish
     * takes in a boolean indicating whether tried fixing
     */
    fun tryFixDirty(projectID: UInt, onFinish: ((Boolean) -> Unit)? = null) {
        println("ProjectViewModel.tryFixDirty() | called with projectID $projectID")

        if (_syncingProjects.value || !hasDirtyProject) {
            println("ProjectViewModel.tryFixDirty() | finished without changes")
            onFinish?.invoke(false)
            return
        }

        viewModelScope.launch {

            if (deepDirtyCheck(projectID))
                saveProjectToCloud(projectID)
            else {
                println("ProjectViewModel.tryFixDirty() | project is not truly dirty, removing from dirty list")
                _dirtyProjects.remove(projectID)
            }

            _syncingProjects.first { !it }

            val project = _projectList.value.find { it.id == projectID }
            if (project == null)
                dbVM.utilityVM.sendSnackbarMessage("fatal error: project does not exist")
            else if (project.syncState.value != ProjectSyncState.SYNCED) {
                println(System.identityHashCode(project).toString() + " projectID: $projectID")
                dbVM.utilityVM.sendSnackbarMessage(
                    "project has failed update to cloud",
                    "try again?"
                ) { result ->
                    when (result) {
                        SnackbarResult.Dismissed -> {}
                        SnackbarResult.ActionPerformed -> tryFixAllDirty()
                    }
                }
            }
            else
                dbVM.utilityVM.sendSnackbarMessage("dirty project has successfully updated to cloud")

            println("ProjectViewModel.tryFixDirty() | finished")

            onFinish?.invoke(true)
        }
    }

    fun isProjectDirty(projectID: UInt): Boolean {
        return _dirtyProjects[projectID] != null
    }

    private fun deepDirtyCheck(projectID: UInt): Boolean {
        val project = _projectList.value.find { it.id == projectID }
        return project == null || _dirtyProjects[projectID] != project
    }

    /**
     * can only be called in main thread due to [_dirtyProjects]
     */
    private fun applyDirtyFix(projectID: UInt) {

        val existingProject = _projectList.value.find { it.id == projectID }

        if (existingProject != null) {
            _projectList.value = _projectList.value.map { project ->
                if (projectID == project.id) {
                    val dirtyProject = _dirtyProjects.remove(projectID)
                    if (dirtyProject != null) {
                        println("ProjectViewModel.applyDirtyFix() | fixed dirty of project with id $projectID")
                        dirtyProject
                    }
                    else {
                        Log.e(
                            "ProjectViewModel.applyDirtyFix()",
                            " IMPOSSIBLE: _dirtyProjects does not contain projectID $projectID when this function is called "
                        )
                        project
                    }
                }
                else
                    project
            }
        }
        else {
            val dirtyProject = _dirtyProjects.remove(projectID)
            if (dirtyProject != null) {
                _projectList.value += dirtyProject
                println("ProjectViewModel.applyDirtyFix() | added project with id $projectID as actual existing project, and removed from dirty list")
            }
            else {
                Log.e(
                    "ProjectViewModel.applyDirtyFix()",
                    " IMPOSSIBLE: _dirtyProjects does not contain projectID $projectID when this function is called "
                )
            }
        }
    }

    fun isFocused(projectID: UInt): Boolean {
        return _projectInFocus.value?.id == projectID
    }

    fun focusProject(projectID: UInt) {
        if (projectID == Project.INVALID_ID) {
            unfocusProject()
            return
        }

        val project = _projectList.value.find { project -> project.id == projectID }
        if (project == null) {
            unfocusProject()
            return
        }

        _projectInFocus.update { project }
        _focusedProjectSyncState.update { project.syncState.value.toUIState() }
    }

    fun unfocusProject() {
        _projectInFocus.update { null }
        _focusedProjectSyncState.update { UIProjectSyncState.Unsynced }
    }

    /**
     * does not sync dirty project, user must apply changes or revert project before syncing a dirty project
     *
     * @param onFinish
     * takes in a boolean indicating whether tried syncing
     */
    fun trySyncAllProjects(onFinish: ((Boolean) -> Unit)? = null) {
        println("ProjectViewModel.trySyncAllProjects() | called, _syncingProjects.value: ${_syncingProjects.value}")

        if (_syncingProjects.value) {
            println("ProjectViewModel.trySyncAllProjects() | finished without changes")
            onFinish?.invoke(false)
            return
        }

        viewModelScope.launch {

            _projectList.value.forEach { project ->
                if (!isProjectDirty(project.id))
                    checkProjectVersionAndSync(project.id, project.versionID)
            }
            generateSortedTaskList()

            _syncingProjects.first { !it }

            var count = 0
            _projectList.value.forEach {
                if (it.syncState.value != ProjectSyncState.SYNCED)
                    count++
            }

            if (count > 0) {
                dbVM.utilityVM.sendSnackbarMessage(
                    "$count project has failed to sync with cloud",
                    "try again?"
                ) { result ->
                    when (result) {
                        SnackbarResult.Dismissed -> {}
                        SnackbarResult.ActionPerformed -> trySyncAllProjects()
                    }
                }
            }
            else
                dbVM.utilityVM.sendSnackbarMessage("all projects has successfully synced with cloud")

            println("ProjectViewModel.trySyncAllProjects() | finished, projectList.size: ${_projectList.value.size}")

            onFinish?.invoke(true)
        }
    }

    private fun saveProjectToCloud(projectID: UInt) {
        println("ProjectViewModel.saveProjectToCloud() | called, projectID: $projectID")
        var foundProject = _projectList.value.find { project -> project.id == projectID }
        if (foundProject == null)  {
            foundProject = dirtyProjects[projectID]
        }
        val project = foundProject
        if (project == null) {
            println("ProjectViewModel.saveProjectToCloud() | project cannot be found, ending")
            return
        }

        if (project.syncState.value.isLoading())
            return;
        project.syncState.update { ProjectSyncState.UPLOADING }

        if (isFocused(projectID))
            _focusedProjectSyncState.update { UIProjectSyncState.Loading }
        println("ProjectViewModel.saveProjectToCloud() | can run, projectID: $projectID")

        trackAllProjectSyncing()

        viewModelScope.launch(Dispatchers.Default) {

            val result = ProjectAPI.updateProject(project.toJSON())
            if (result.success) {
                withContext(Dispatchers.Main) {
                    applyDirtyFix(project.id)
                    println("ProjectViewModel.saveProjectToCloud() | project has been removed from dirty list, projectID: $projectID, ${project.syncState.value}")
                }

                val updatedProject = _projectList.value.find { project -> project.id == projectID }

                if (updatedProject == null) {
                    if (isFocused(projectID))
                        _focusedProjectSyncState.update { UIProjectSyncState.Failed("project does not exist") }
                    println("ProjectViewModel.saveProjectToCloud() | failed with error project does not exist, projectID: $projectID, ${project.syncState.value}")
                }
                else {
                    if (isFocused(projectID))
                        _focusedProjectSyncState.update { UIProjectSyncState.Synced }
                    updatedProject.syncState.update { ProjectSyncState.SYNCED }
                    println("ProjectViewModel.saveProjectToCloud() | the project has been saved to cloud, projectID: $projectID, ${updatedProject.syncState.value}")
                }
            }
            else {
                if (isFocused(projectID))
                    _focusedProjectSyncState.update { UIProjectSyncState.Failed(result.errorMessage) }
                project.syncState.update { ProjectSyncState.UNSYNCED }
                println("ProjectViewModel.saveProjectToCloud() | failed with error ${result.errorMessage}, projectID: $projectID, ${project.syncState.value}")
            }
        }
    }

    fun syncProjectWithCloud(projectID: UInt) {
        println("ProjectViewModel.syncProjectWithCloud() | called, projectID: $projectID")
        val project = _projectList.value.find { project -> project.id == projectID }
        if (project == null)
            return

        if (project.syncState.value.isLoading())
            return;
        project.syncState.update { ProjectSyncState.DOWNLOADING }

        if (isFocused(projectID))
            _focusedProjectSyncState.update { UIProjectSyncState.Loading }
        println("ProjectViewModel.syncProjectWithCloud() | can run, projectID: $projectID")

        syncProjectWithCloud_Internal(projectID, project)

        println("ProjectViewModel.syncProjectWithCloud() | ended by passing work to syncProjectWithCloud_Internal()")
    }

    private fun syncProjectWithCloud_Internal(projectID: UInt, project: Project) {
        println("ProjectViewModel.syncProjectWithCloud_Internal() | called, projectID: $projectID")

        trackAllProjectSyncing()

        viewModelScope.launch(Dispatchers.Default) {

            val result = ProjectAPI.getProject(projectID)
            if (result.value != null) {
                if (!result.value.valid()) {
                    _projectList.update {
                        it.filterNot { project ->
                            project.id == projectID
                        }
                    }
                    if (isFocused(projectID)) {
                        _projectInFocus.update { null }
                        _focusedProjectSyncState.update { UIProjectSyncState.Failed("the project does not exist on cloud") }
                    }
                    println("ProjectViewModel.syncProjectWithCloud_Internal() | the project does not exist on cloud, projectID: $projectID")
                    return@launch
                }

                val updatedProject = result.value
                _projectList.update {
                    it.map { project ->
                        if (project.id == projectID) updatedProject else project
                    }
                }

                if (isFocused(projectID)) {
                    _projectInFocus.update { updatedProject }
                    _focusedProjectSyncState.update { UIProjectSyncState.Synced }
                }
                updatedProject.syncState.update { ProjectSyncState.SYNCED }
                println("ProjectViewModel.syncProjectWithCloud_Internal() | project has been synced successfully, projectID: $projectID")
            }
            else {
                if (isFocused(projectID))
                    _focusedProjectSyncState.update { UIProjectSyncState.Failed(result.errorMessage) }
                project.syncState.update { ProjectSyncState.UNSYNCED }
                println("ProjectViewModel.syncProjectWithCloud_Internal() | failed with error ${result.errorMessage}, projectID: $projectID")
            }
        }
    }

    /**
     * automatically calls [syncProjectWithCloud] if [projectVersionID] is different from result from cloud
     */
    fun checkProjectVersionAndSync(projectID: UInt, projectVersionID: UInt) {
        println("ProjectViewModel.checkProjectVersionAndSync() | called, projectID: $projectID")
        val project = _projectList.value.find { project -> project.id == projectID }
        if (project == null)
            return;

        if (project.syncState.value.isLoading())
            return;
        project.syncState.update { ProjectSyncState.DOWNLOADING }

        if (isFocused(projectID))
            _focusedProjectSyncState.update { UIProjectSyncState.Loading }
        println("ProjectViewModel.checkProjectVersionAndSync() | can run, projectID: $projectID")

        trackAllProjectSyncing()

        viewModelScope.launch(Dispatchers.Default) {

            val result = ProjectAPI.getProjectVersionID(projectID, projectVersionID)
            if (result.value != null) {
                if (result.value == Project.INVALID_VERSION_ID) {
                    _projectList.update {
                        it.filterNot { project ->
                            project.id == projectID
                        }
                    }
                    if (isFocused(projectID)) {
                        _projectInFocus.update { null }
                        _focusedProjectSyncState.update { UIProjectSyncState.Failed("the project does not exist on cloud") }
                    }
                    println("ProjectViewModel.checkProjectVersionAndSync() | the project do not exist on cloud, projectID: $projectID")
                    return@launch
                }
                else if (project.versionID == result.value) {
                    if (isFocused(projectID))
                        _focusedProjectSyncState.update { UIProjectSyncState.Synced }
                    project.syncState.update { ProjectSyncState.SYNCED }
                    println("ProjectViewModel.checkProjectVersionAndSync() | the project is up to date, projectID: $projectID")
                    return@launch
                }

                syncProjectWithCloud_Internal(projectID, project)

                println("ProjectViewModel.checkProjectVersionAndSync() | by passing work to syncProjectWithCloud_Internal()")
            } else {
                if (isFocused(projectID))
                    _focusedProjectSyncState.update { UIProjectSyncState.Failed(result.errorMessage) }
                project.syncState.update { ProjectSyncState.UNSYNCED }
                println("ProjectViewModel.checkProjectVersionAndSync() | failed with error ${result.errorMessage}, projectID: $projectID")
            }
        }
    }

    fun generateSortedTaskList() {
        println("ProjectViewModel.generateSortedTaskList() | called")
        if (!_taskListIsAvailable.value)
            return

        _taskListIsAvailable.update { false }
        println("ProjectViewModel.generateSortedTaskList() | can generate")

        trackAllProjectSyncing()

        viewModelScope.launch(Dispatchers.Default) {

            _syncingProjects.first { !it }

            val filteredList = buildProjectList_Internal()

            _taskList.update {
                buildList {
                    for (project in filteredList)
                        for (column in project.columnList)
                            for (task in column.taskList)
                                add(TaskRelation(task, column, project))
                }
            }

            _taskListIsAvailable.update { true }
            println("ProjectViewModel.generateSortedTaskList() | generated")
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun trackAllProjectSyncing() {
        if (_syncingProjects.value)
            return

        _syncingProjects.update { true }
        println("ProjectViewModel.trackAllProjectSyncing() | started tracking")

        viewModelScope.launch(Dispatchers.Default) {

            _projectList.flatMapLatest { // use latest list
                if (it.isEmpty())
                    flowOf(true)
                else {
                    combine(
                        it.map { project ->
                            project.syncState
                        }
                    ) { states ->
                        println("ProjectViewModel.trackAllProjectSyncing() | emitted " + states.contentToString())
                        states.all { state ->
                            !state.isLoading()
                        }
                    }
                }
            }.first { it }

            _syncingProjects.update { false }
            println("ProjectViewModel.trackAllProjectSyncing() | ended tracking")
        }
    }



    var mock_testingEnable = false
        private set

    fun mock_EnableAll(focusedProjectSyncState: UIProjectSyncState = UIProjectSyncState.Synced) {
        println("AccountViewModel.mock_EnableAll() | called")
        mock_testingEnable = true
        _syncingProjects.value = false
        _fixingDirtyList.value = false
        _taskListIsAvailable.value = true
        _focusedProjectSyncState.value = focusedProjectSyncState
    }
    fun mock_DisableAll(focusedProjectSyncState: UIProjectSyncState = UIProjectSyncState.Loading) {
        println("AccountViewModel.mock_DisableAll() | called")
        mock_testingEnable = false
        _syncingProjects.value = true
        _fixingDirtyList.value = true
        _taskListIsAvailable.value = false
        _focusedProjectSyncState.value = focusedProjectSyncState
    }
}
