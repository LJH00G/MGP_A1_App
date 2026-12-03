package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.mutableIntStateOf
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


class ProjectViewModel(
    private var dbVM: DatabaseViewModel
) : ViewModel() {

    private val _projectList = MutableStateFlow(MockInit.startupProjectList())
    /**
     * depends on [syncingProjects] == false
     */
    val projectList = _projectList.asStateFlow()
    private val _projectInFocus = MutableStateFlow<Project?>(null)
    val projectInFocus = _projectInFocus.asStateFlow()
    private val _focusedProjectSyncState = MutableStateFlow<UIProjectSyncState>(UIProjectSyncState.Unsynced)
    val focusedProjectSyncState = _focusedProjectSyncState.asStateFlow()
    private val _sortedTaskList = MutableStateFlow<List<TaskRelation>>(emptyList())
    /**
     * depends on [sortedTaskListIsAvailable] == true
     */
    val sortedTaskList = _sortedTaskList.asStateFlow()
    private val _sortedTaskListIsAvailable = MutableStateFlow(true)
    /**
     * depends on [syncingProjects] == false
     */
    val sortedTaskListIsAvailable = _sortedTaskListIsAvailable.asStateFlow()
    private val _syncingProjects = MutableStateFlow(false)
    val syncingProjects = _syncingProjects.asStateFlow()

    var stateObserver = mutableIntStateOf(0)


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

    fun trySyncAllProjects() {
        println("ProjectViewModel.trySyncAllProjects() | called, _syncingProjects.value: ${_syncingProjects.value}")

        if (_syncingProjects.value)
            return

        _projectList.value.forEach { project ->
            checkProjectVersionAndSync(project.id, project.versionID)
        }
        generateSortedTaskList()
    }

    fun saveProjectToCloud(projectID: UInt) {
        println("ProjectViewModel.saveProjectToCloud() | called, projectID: $projectID")
        val project = _projectList.value.find { project -> project.id == projectID }
        if (project == null)
            return

        if (project.syncState.value == ProjectSyncState.LOADING)
            return;
        project.syncState.update { ProjectSyncState.LOADING }

        if (isFocused(projectID))
            _focusedProjectSyncState.update { UIProjectSyncState.Loading }
        println("ProjectViewModel.saveProjectToCloud() | can run, projectID: $projectID")

        trackAllProjectSyncing()

        viewModelScope.launch(Dispatchers.Default) {

            val result = ProjectAPI.updateProject(project.toJSON())
            if (result.success) {
                if (isFocused(projectID))
                    _focusedProjectSyncState.update { UIProjectSyncState.Synced }
                project.syncState.update { ProjectSyncState.SYNCED }
                println("ProjectViewModel.saveProjectToCloud() | the project has been saved to cloud, projectID: $projectID")
            } else {
                if (isFocused(projectID))
                    _focusedProjectSyncState.update { UIProjectSyncState.Failed(result.errorMessage) }
                project.syncState.update { ProjectSyncState.UNSYNCED }
                println("ProjectViewModel.saveProjectToCloud() | failed with error ${result.errorMessage}, projectID: $projectID")
            }
        }
    }

    fun syncProjectWithCloud(projectID: UInt) {
        println("ProjectViewModel.syncProjectWithCloud() | called, projectID: $projectID")
        val project = _projectList.value.find { project -> project.id == projectID }
        if (project == null)
            return

        if (project.syncState.value == ProjectSyncState.LOADING)
            return;
        project.syncState.update { ProjectSyncState.LOADING }

        if (isFocused(projectID))
            _focusedProjectSyncState.update { UIProjectSyncState.Loading }
        println("ProjectViewModel.syncProjectWithCloud() | can run, projectID: $projectID")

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
                    println("ProjectViewModel.syncProjectWithCloud() | the project does not exist on cloud, projectID: $projectID")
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
                println("ProjectViewModel.syncProjectWithCloud() | project has been synced successfully, projectID: $projectID")
            }
            else {
                if (isFocused(projectID))
                    _focusedProjectSyncState.update { UIProjectSyncState.Failed(result.errorMessage) }
                project.syncState.update { ProjectSyncState.UNSYNCED }
                println("ProjectViewModel.syncProjectWithCloud() | failed with error ${result.errorMessage}, projectID: $projectID")
            }
        }
    }

    private fun syncProjectWithCloud_Internal(projectID: UInt, project: Project) {
        println("ProjectViewModel.syncProjectWithCloud_Internal() | called, projectID: $projectID")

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

        if (project.syncState.value == ProjectSyncState.LOADING)
            return;
        project.syncState.update { ProjectSyncState.LOADING }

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
        if (!_sortedTaskListIsAvailable.value)
            return

        _sortedTaskListIsAvailable.update { false }
        println("ProjectViewModel.generateSortedTaskList() | can generate")

        trackAllProjectSyncing()

        viewModelScope.launch(Dispatchers.Default) {

            _syncingProjects.first { !it }

            _sortedTaskList.update {
                val taskList = buildList {
                    for (project in _projectList.value)
                        for (column in project.columnList)
                            for (task in column.taskList)
                                add(TaskRelation(task, column, project))
                }
                taskList
            }

            _sortedTaskListIsAvailable.update { true }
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
                            state != ProjectSyncState.LOADING
                        }
                    }
                }
            }.first { it }

            _syncingProjects.update { false }
            println("ProjectViewModel.trackAllProjectSyncing() | ended tracking")

            withContext(Dispatchers.Main) {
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
                else {
                    dbVM.utilityVM.sendSnackbarMessage("all projects has successfully synced with cloud")
                }

            }
        }
    }



    var mock_testingEnable = false
        private set

    fun mock_EnableAll(focusedProjectSyncState: UIProjectSyncState = UIProjectSyncState.Synced) {
        mock_testingEnable = true
        _syncingProjects.value = false
        _sortedTaskListIsAvailable.value = true
        _focusedProjectSyncState.value = focusedProjectSyncState
    }
    fun mock_DisableAll(focusedProjectSyncState: UIProjectSyncState = UIProjectSyncState.Loading) {
        mock_testingEnable = false
        _syncingProjects.value = true
        _sortedTaskListIsAvailable.value = false
        _focusedProjectSyncState.value = focusedProjectSyncState
    }
}
