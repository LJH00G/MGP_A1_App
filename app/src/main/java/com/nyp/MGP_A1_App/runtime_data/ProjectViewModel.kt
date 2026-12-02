package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.state.ProjectSyncState
import com.nyp.mgp_a1_app.state.UIProjectSyncState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class ProjectViewModel : ViewModel() {
    private val _projectList: MutableList<Project> = MockInit.startupProjectAsMutableList()
    val projectList: SnapshotStateList<Project> = _projectList.toMutableStateList()
    val _projectInFocus = MutableStateFlow<Project?>(null)
    val projectInFocus = _projectInFocus.asStateFlow()
    private val _focusedProjectSyncState = MutableStateFlow<UIProjectSyncState>(UIProjectSyncState.Unsynced)
    val focusedProjectSyncState = _focusedProjectSyncState.asStateFlow()


    fun focusProject(projectID: UInt) {
        if (projectID == Project.INVALID_ID) {
            unfocusProject()
            return
        }

        val project = _projectList.find { project -> project.id == projectID }
        if (project == null) {
            unfocusProject()
            return
        }

        _projectInFocus.value = project
        _focusedProjectSyncState.value = project.syncState.toUIState()
    }

    fun unfocusProject() {
        _projectInFocus.value = null
        _focusedProjectSyncState.value = UIProjectSyncState.Unsynced
    }

    fun trySyncAllProjects() {

    }

    fun saveProjectToCloud(project: Project) {

        if (project.syncState == ProjectSyncState.LOADING)
            return;

        val isFocusedProject = _projectInFocus.value === project

        if (isFocusedProject)
            _focusedProjectSyncState.value = UIProjectSyncState.Loading
        project.syncState = ProjectSyncState.LOADING

        viewModelScope.launch {

            val result = ProjectAPI.updateProject(project.toJSON())
            if (result.success) {
                if (isFocusedProject)
                    _focusedProjectSyncState.value = UIProjectSyncState.Synced
                project.syncState = ProjectSyncState.SYNCED
            } else {
                if (isFocusedProject)
                    _focusedProjectSyncState.value = UIProjectSyncState.Failed(result.errorMessage)
                project.syncState = ProjectSyncState.UNSYNCED
            }
        }
    }

    fun syncProjectWithCloud(projectID: UInt) {
        val project = _projectList.find { project -> project.id == projectID }
        if (project == null)
            return

        if (project.syncState == ProjectSyncState.LOADING)
            return

        val isFocusedProject = _projectInFocus.value === project

        if (isFocusedProject)
            _focusedProjectSyncState.value = UIProjectSyncState.Loading
        project.syncState = ProjectSyncState.LOADING

        viewModelScope.launch {

            val result = ProjectAPI.getProject(projectID)
            if (result.value != null) {
                val index = _projectList.indexOfFirst { project -> project.id == projectID }
                val updatedProject = _projectList.set(index, result.value)

                if (isFocusedProject) {
                    _projectInFocus.value = updatedProject
                    _focusedProjectSyncState.value = UIProjectSyncState.Synced
                }
                updatedProject.syncState = ProjectSyncState.SYNCED
            }
            else {
                if (isFocusedProject)
                    _focusedProjectSyncState.value = UIProjectSyncState.Failed(result.errorMessage)
                project.syncState = ProjectSyncState.UNSYNCED
            }
        }
    }

    fun checkProjectVersion(projectID: UInt, projectVersionID: UInt) {
        val project = _projectList.find { project -> project.id == projectID }
        if (project == null)
            return;

        if (project.syncState == ProjectSyncState.LOADING)
            return;

        val isFocusedProject = _projectInFocus.value === project

        if (isFocusedProject)
            _focusedProjectSyncState.value = UIProjectSyncState.Loading
        project.syncState = ProjectSyncState.LOADING

        viewModelScope.launch {

            val result = ProjectAPI.getProjectVersionID(projectID, projectVersionID)
            if (result.value != null) {
                if (project.versionID == result.value) {
                    if (isFocusedProject)
                        _focusedProjectSyncState.value = UIProjectSyncState.Synced
                    project.syncState = ProjectSyncState.SYNCED
                    return@launch
                }

                syncProjectWithCloud(projectID)
            } else {
                if (isFocusedProject)
                    _focusedProjectSyncState.value = UIProjectSyncState.Failed(result.errorMessage)
                project.syncState = ProjectSyncState.UNSYNCED
            }
        }
    }

    fun getSortedTaskList() : List<TaskRelation> {
        val taskList = mutableListOf<TaskRelation>()
        for (project in projectList) {
            for (column in project.columnList) {
                for (task in column.taskList) {
                    taskList.add(TaskRelation(task, column, project))
                }
            }
        }

        taskList.sortedBy { it.task.endDate }
        return taskList
    }
}
