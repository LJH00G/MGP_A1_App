package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Project
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.CustomTheme
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


internal data class ProjectLoadingAnimValues (
    val mult1: Float,
    val mult2: Float
)


/**
 * display all projects
 */
@Composable
fun ProjectPage(modifier: Modifier = Modifier, databaseVM: DatabaseViewModel)
{
    val pVM = databaseVM.projectVM
    val projectList by pVM.projectList.collectAsState()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val sortedTaskList by pVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by pVM.sortedTaskListIsAvailable.collectAsState()
    val projectInFocus by pVM.projectInFocus.collectAsState()
    val focusedProjectSyncState by pVM.focusedProjectSyncState.collectAsState()

    val infiniteTransition = rememberInfiniteTransition()
    val animValues = ProjectLoadingAnimValues(
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000),
                repeatMode = RepeatMode.Reverse
            )
        ).value,
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, delayMillis = 500),
                repeatMode = RepeatMode.Reverse
            )
        ).value
    )

    // test auto check update every 5s v
    val uVM = databaseVM.utilityVM
    var testDelayInvokeID by remember { mutableIntStateOf(0) }
    if (!syncingProjects) {
        if (!uVM.isCallbackDelayed(testDelayInvokeID)) {
            if (projectList.isNotEmpty())
                projectList[0].versionID++; // modify version id so that it take longer to sync
            testDelayInvokeID = uVM.delayCallback(5000) {
                pVM.trySyncAllProjects()
            }
        }
    }
    // test ^

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Text(
            "All Projects",
            modifier.padding(10.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Box(
            modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.onSecondary)
        )

        Box(
            modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            if (syncingProjects) {
                Column {
                    LoadingProjectRowTile(modifier, animValues)
                    LoadingProjectRowTile(modifier, animValues)
                    LoadingProjectRowTile(modifier, animValues)
                }
            }
            else {
                LazyColumn {
                    items(projectList, { it.id.toInt() }) { project ->
                        ProjectRowTile(modifier, project)
                    }
                }
            }
        }


    }
}

@Composable
internal fun LoadingProjectRowTile(modifier: Modifier = Modifier, animValues: ProjectLoadingAnimValues) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CustomTheme.colorScheme.loading)
            .padding(15.dp)
    ) {
        Box(
            modifier
                .fillMaxWidth(0.5f)
                .height(35.dp)
                .padding(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(CustomTheme.colorScheme.loading)
        )
        Box(
            modifier
                .fillMaxWidth(1f)
                .height(20.dp)
                .padding(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(CustomTheme.colorScheme.loading)
        )
    }
}

@Composable
internal fun ProjectRowTile(modifier: Modifier = Modifier, project: Project) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(15.dp)
    ) {
        Text(
            project.name,
            color = MaterialTheme.colorScheme.onSecondary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            project.description,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


@Preview
@Composable
internal fun ProjectPagePreview() {
    ScaffoldingTheme(false, darkTheme = false) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseViewModel.projectVM.mock_EnableAll()
        ProjectPage(databaseVM = databaseViewModel)
    }
}

@Preview
@Composable
internal fun ProjectPagePreview_loading() {
    ScaffoldingTheme(false, darkTheme = false) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseViewModel.projectVM.mock_DisableAll()
        ProjectPage(databaseVM = databaseViewModel)
    }
}

@Preview
@Composable
internal fun ProjectPagePreview_dark() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseViewModel.projectVM.mock_EnableAll()
        ProjectPage(databaseVM = databaseViewModel)
    }
}

@Preview
@Composable
internal fun ProjectPagePreview_loading_dark() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseViewModel.projectVM.mock_DisableAll()
        ProjectPage(databaseVM = databaseViewModel)
    }
}
