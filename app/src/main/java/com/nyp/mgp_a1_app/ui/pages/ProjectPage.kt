package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Project
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.ProjectPageState
import com.nyp.mgp_a1_app.ui.theme.CustomTheme
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import com.nyp.mgp_a1_app.utility.windowHeight

internal val loadingList = List<Int>(6) { it }

internal data class ProjectLoadingAnimValues (
    val mult1: Float,
    val mult2: Float
) {

    companion object {
        @Composable
        fun create(
            infiniteTransition: InfiniteTransition,
            specs1: InfiniteRepeatableSpec<Float>,
            specs2: InfiniteRepeatableSpec<Float>
        ): ProjectLoadingAnimValues {
            return ProjectLoadingAnimValues(
                infiniteTransition.animateFloat(
                    0f,
                    1f,
                    specs1
                ).value,
                infiniteTransition.animateFloat(
                    0f,
                    1f,
                    specs2
                ).value
            )
        }
    }

}


@Composable
fun ProjectPage(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier)
{
    val dVM = databaseVM.directoryVM
    var projectPageState by dVM.states.projectPageState
    dVM.trySetDefaultDirectoryState(RevertibleState(projectPageState) { prev -> projectPageState = prev })

    when (projectPageState) {
        ProjectPageState.ALL -> ShowAllProjects(databaseVM, modifier)
        ProjectPageState.SPECIFIC -> SpecificProjectPage(databaseVM, modifier)
    }
}

@Composable
internal fun ShowAllProjects(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier)
{
    val pVM = databaseVM.projectVM
    val projectList by pVM.projectList.collectAsState()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val sortedTaskList by pVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by pVM.sortedTaskListIsAvailable.collectAsState()
    val projectInFocus by pVM.projectInFocus.collectAsState()
    val focusedProjectSyncState by pVM.focusedProjectSyncState.collectAsState()
    val density = LocalDensity.current

    val infTrans = rememberInfiniteTransition()

    var containerHeight by remember { mutableStateOf(0.dp) }

    // test auto check update every 5s v
    val uVM = databaseVM.utilityVM
    var testDelayInvokeID by remember { mutableIntStateOf(0) }
    if (!syncingProjects) {
        if (!uVM.isCallbackDelayed(testDelayInvokeID)) {
            if (projectList.isNotEmpty())
                projectList.forEach {
                    it.versionID++; // modify version id so that it take longer to sync
                }
            testDelayInvokeID = uVM.delayCallback(5000) {
                pVM.trySyncAllProjects()
            }
        }
    }
    // test ^
    Box(
        modifier
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .onSizeChanged { sizePx ->
                containerHeight = with(density) {
                    sizePx.height.toDp()
                }
            }
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState())
        ) {
            Section(
                "All Projects",
                syncingProjects,
                projectList,
                { it.id.toInt() },
                Modifier.fillMaxWidth(),
                containerHeight,
                infTrans,
                density
            )
            Section(
                "Completed",
                syncingProjects,
                projectList,
                { it.id.toInt() },
                Modifier.fillMaxWidth(),
                containerHeight,
                infTrans,
                density
            )
        }
    }
}

@Composable
internal fun Section(
    header: String,
    showLoading: Boolean,
    list: List<Project>,
    key: (Project) -> Any,
    modifier: Modifier = Modifier,
    maxHeight: Dp = windowHeight(),
    infiniteTransition: InfiniteTransition = rememberInfiniteTransition(),
    density: Density = LocalDensity.current
) {
    var listOffset by remember { mutableStateOf(0.dp) }

    Column(modifier) {
        Text(
            header,
            Modifier.padding(10.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.onSecondary)
        )

        Box(
            Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coord ->
                    listOffset = with(density) {
                        coord.positionInParent().y.toDp()
                    }
                }
                .heightIn(max = maxHeight - listOffset)
                .padding(10.dp)
        ) {
            LazyColumn {
                if (showLoading)
                    items(loadingList, { it }) { i ->
                        LoadingProjectRowTile(
                            modifier,
                            ProjectLoadingAnimValues.create(
                                infiniteTransition,
                                infiniteRepeatable(
                                    tween(750, easing = EaseInOutCubic),
                                    RepeatMode.Reverse,
                                    StartOffset(i * 150, StartOffsetType.FastForward)
                                ),
                                infiniteRepeatable(
                                    tween(1000, easing = EaseInOutCubic),
                                    RepeatMode.Reverse,
                                    StartOffset(500 + i * 150, StartOffsetType.FastForward)
                                )
                            )
                        )
                    }
                else
                    items(list, key) { project ->
                        ProjectRowTile(modifier, project)
                    }
            }
        }
    }
}

@Composable
internal fun LoadingProjectRowTile(modifier: Modifier = Modifier, animValues: ProjectLoadingAnimValues) {
    Column(
        modifier
            .defaultMinSize(minHeight = 80.dp)
            .fillMaxWidth()
            .height((120f * (1f - 0.1f * animValues.mult2)).dp)
            .padding(5.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(CustomTheme.colorScheme.loading)
            .padding(15.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth(1 - 0.5f * animValues.mult1)
                .height(35.dp)
                .padding(5.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(CustomTheme.colorScheme.loading)
        )
        Box(
            Modifier
                .fillMaxWidth(1f)
                .fillMaxHeight()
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

internal const val previewDarkTheme = true

@Preview
@Composable
internal fun ProjectPagePreview_dark() {
    ScaffoldingTheme(false, darkTheme = previewDarkTheme) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseViewModel.projectVM.mock_EnableAll()
        ProjectPage(databaseVM = databaseViewModel)
    }
}

@Preview
@Composable
internal fun ProjectPagePreview_loading_dark() {
    ScaffoldingTheme(false, darkTheme = previewDarkTheme) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseViewModel.projectVM.mock_DisableAll()
        ProjectPage(databaseVM = databaseViewModel)
    }
}
