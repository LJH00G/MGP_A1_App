package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel


@Composable
fun SpecificProjectPage(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier)
{
    val pVM = databaseVM.projectVM
    val projectList by pVM.projectList.collectAsState()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val sortedTaskList by pVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by pVM.sortedTaskListIsAvailable.collectAsState()
    val projectInFocus by pVM.projectInFocus.collectAsState()
    val focusedProjectSyncState by pVM.focusedProjectSyncState.collectAsState()

//    val dVM = databaseVM.directoryVM
//    var projectPageState by dVM.states.projectPageState
//    dVM.trySetDefaultDirectoryState(RevertibleState(projectPageState) { prev -> projectPageState = prev })

}