package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.json.JSONObject

class ProjectViewModel : ViewModel() {

    val projectList: MutableList<Project> = MockInit.startupProjectAsMutableList()
    var projectInFocus: Project? = null
        private set

    fun saveProjectToCloud(project: Project) {
        viewModelScope.launch {

        }
    }

    fun syncProjectWithCloud(projectID: UInt) {
        viewModelScope.launch {

        }
    }

    fun checkProjectVersion(projectVersionID: UInt) {
        viewModelScope.launch {

        }
    }

}
