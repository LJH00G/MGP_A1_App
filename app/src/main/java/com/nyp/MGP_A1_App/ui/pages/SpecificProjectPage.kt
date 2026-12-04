package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.MainScaffold
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Project
import com.nyp.mgp_a1_app.runtime_data.ProjectColumn
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.ProjectPageState
import com.nyp.mgp_a1_app.state.Tab
import com.nyp.mgp_a1_app.state.ThemeMode
import com.nyp.mgp_a1_app.ui.ButtonIcon
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


@Composable
fun SpecificProjectPage(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier)
{
    val pVM = databaseVM.projectVM
    val projectList = pVM.getProjects()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val taskList by pVM.taskList.collectAsState()
    val taskListIsAvailable by pVM.taskListIsAvailable.collectAsState()
    val projectInFocus by pVM.projectInFocus.collectAsState()
    val focusedProjectSyncState by pVM.focusedProjectSyncState.collectAsState()

    val dVM = databaseVM.directoryVM
    var projectPageState by dVM.states.projectPageState
    var specificProjectPageState by dVM.states.specificProjectPageState
    dVM.trySetDefaultDirectoryState(RevertibleState(specificProjectPageState) { prev -> specificProjectPageState = prev })

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {

        Row(
            modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            ButtonIcon(
                {
                    projectPageState = ProjectPageState.ALL
                    dVM.push(RevertibleState(projectPageState) { prev ->
                        projectPageState = prev
                    })
                },
                R.drawable.ic_arrow,
                Modifier
                    .rotate(180f)
                    .size(40.dp)
            )

            Spacer(Modifier.width(10.dp))

            if (projectInFocus != null) {
                val project = projectInFocus as Project
                Text(
                    project.name,
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )
            }


        }

    }

}


@Composable
internal fun ProjectColumnUI() {

}

@Composable
internal fun TaskRow() {

}

@Composable
internal fun FullTask() {

}

@Preview
@Composable
internal fun SpecificProjectPagePreview() {
    val dbVM = DatabaseViewModel()

    dbVM.settingsVM.setThemeMode(ThemeMode.DARK)
    ScaffoldingTheme(false, dbVM.settingsVM.isDarkTheme()) {
        dbVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        dbVM.projectVM.mock_EnableAll()
        dbVM.projectVM.focusProject(1u)
        dbVM.directoryVM.states.mainTab.value = Tab.HOME
        SpecificProjectPage(dbVM)
    }
}
