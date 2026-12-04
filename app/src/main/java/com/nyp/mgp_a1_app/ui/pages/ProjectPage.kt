package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Project
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.ProjectPageState
import com.nyp.mgp_a1_app.ui.floating_overlay.CreateProjectDialog
import com.nyp.mgp_a1_app.ui.theme.CustomTheme
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import com.nyp.mgp_a1_app.utility.windowHeight

internal val loadingList = List(6) { it }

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
internal fun ShowAllProjects(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier) {

    val pVM = databaseVM.projectVM
    val projectList = pVM.getProjects()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val density = LocalDensity.current
    pVM.observeDirty()

    val infTrans = rememberInfiniteTransition()

    var containerHeight by remember { mutableStateOf(0.dp) }
    var showCreateProjectDialog by remember { mutableStateOf(false) }


    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Box(
                Modifier
                    .size(2.dp, 40.dp)
                    .background(MaterialTheme.colorScheme.onSecondary)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                "Projects",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(20.dp))
            Button(
                {
                    pVM.trySyncAllProjects()
                },
                Modifier.size(40.dp),
                colors = ButtonColors(
                    Color.Transparent,
                    MaterialTheme.colorScheme.onBackground,
                    Color.Transparent,
                    Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Icon(
                    painterResource(R.drawable.ic_sync_cloud),
                    "sync all projects"
                )
            }
            Spacer(Modifier.weight(1f))
            Button(
                {
                    if (syncingProjects)
                        databaseVM.utilityVM.sendSnackbarMessage(
                            "please wait until projects finish syncing",
                            duration = SnackbarDuration.Short
                        )
                    else
                        showCreateProjectDialog = true
                },
                Modifier.size(40.dp),
                contentPadding = PaddingValues()
            ) {
                Icon(
                    painterResource(R.drawable.ic_plus),
                    "edit"
                )
            }
        }


        Column(
            Modifier
                .fillMaxHeight(1f)
                .onSizeChanged { sizePx ->
                    containerHeight = with(density) {
                        sizePx.height.toDp()
                    }
                }
                .verticalScroll(rememberScrollState())
                .padding(24.dp, 0.dp, 24.dp, 24.dp)
        ) {
            Section(
                databaseVM,
                "On Going",
                syncingProjects,
                projectList.filter { !it.done },
                { it.id.toInt() },
                Modifier.fillMaxWidth(),
                containerHeight,
                infTrans,
                density
            )
            Section(
                databaseVM,
                "Completed",
                syncingProjects,
                projectList.filter { it.done },
                { it.id.toInt() },
                Modifier.fillMaxWidth(),
                containerHeight,
                infTrans,
                density
            )
        }
    }


    if (showCreateProjectDialog) {
        CreateProjectDialog(
            {
                showCreateProjectDialog = false
            },
            { w, s ->
            }
        )
    }
}

@Composable
internal fun Section(
    databaseVM: DatabaseViewModel,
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
            color = MaterialTheme.colorScheme.onSecondary,
            style = MaterialTheme.typography.titleLarge
        )

        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.onTertiary)
        )

        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .onGloballyPositioned { coord ->
                    listOffset = with(density) {
                        coord.positionInParent().y.toDp()
                    }
                }
                .heightIn(max = maxHeight - listOffset - 20.dp)
                .padding(10.dp)
        ) {
            LazyColumn {
                if (showLoading)
                    items(loadingList, { it }) { i ->
                        LoadingProjectRowTile(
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
                        ProjectRowTile(
                            databaseVM,
                            project,
                            onClick = {
                                databaseVM.utilityVM.sendSnackbarMessage("done? | ${project.done}", withDismissAction = true)
                                databaseVM.utilityVM.sendSnackbarMessage("pinned? | ${project.pinned}", withDismissAction = true)
                            },
                            density = density
                        )
                    }
            }
        }
    }
}

@Composable
internal fun LoadingProjectRowTile(animValues: ProjectLoadingAnimValues, modifier: Modifier = Modifier) {
    Column(
        modifier
            .defaultMinSize(minHeight = 80.dp)
            .fillMaxWidth()
            .height((130f * (1f - 0.1f * animValues.mult2)).dp)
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
internal fun ProjectRowTile(databaseVM: DatabaseViewModel, project: Project, onClick: () -> Unit, modifier: Modifier = Modifier, density: Density = LocalDensity.current) {

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val targetAnimScale =
        if (isPressed)
            0.95f
        else if (isHovered)
            1.025f
        else if (isFocused)
            1.0125f
        else
            1f

    val animScale by animateFloatAsState(
        targetAnimScale,
        spring(
            Spring.DampingRatioNoBouncy,
            Spring.StiffnessHigh
        )
    )
    FloatingActionButton (
        onClick,
        modifier
            .fillMaxWidth()
            .scale(animScale)
            .padding(5.dp, 10.dp),
        RoundedCornerShape(20.dp),
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.onSurface,
        FloatingActionButtonDefaults.elevation(
            8.dp,
            1.dp,
            12.dp,
            16.dp
        ),
        interactionSource
    ) {
        var contentWidth by remember { mutableStateOf(0.dp) }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(15.dp)
                .onSizeChanged { sizePx ->
                    contentWidth = with(density) {
                        sizePx.width.toDp()
                    }
                }
        ) {
            Row {
                Text(
                    project.name,
                    Modifier.widthIn(max = contentWidth - 60.dp),
                    color = MaterialTheme.colorScheme.onTertiary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                Button(
                    {
                        databaseVM.projectVM.updateProject(project.id) {
                            it.done = !it.done
                        }
                        databaseVM.projectVM.tryFixDirty(project.id)
                    },
                    Modifier.size(20.dp),
                    colors = ButtonColors(
                        Color.Transparent,
                        if (project.done) CustomTheme.colorScheme.checked else MaterialTheme.colorScheme.tertiary,
                        Color.Transparent,
                        Color.Transparent
                    ),
                    contentPadding = PaddingValues()
                ) {
                    Icon(
                        painterResource(R.drawable.ic_check),
                        "ping"
                    )
                }
                Spacer(Modifier.width(10.dp))
                Button(
                    {
                        databaseVM.projectVM.updateProject(project.id) {
                            it.pinned = !it.pinned
                        }
                        databaseVM.projectVM.tryFixDirty(project.id)
                    },
                    Modifier.size(20.dp),
                    colors = ButtonColors(
                        Color.Transparent,
                        if (project.pinned) CustomTheme.colorScheme.pinned else MaterialTheme.colorScheme.tertiary,
                        Color.Transparent,
                        Color.Transparent
                    ),
                    contentPadding = PaddingValues()
                ) {
                    Icon(
                        painterResource(R.drawable.ic_pin),
                        "done"
                    )
                }
            }
            Text(
                project.description,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 4
            )
        }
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
        ProjectPage(databaseViewModel)
    }
}

@Preview
@Composable
internal fun ProjectRowTilePreview() {
    ScaffoldingTheme(false, darkTheme = previewDarkTheme) {
        val databaseViewModel = DatabaseViewModel()
        val project = Project(7654u, "project testt wertyuuytre ghdfdw grefdw w df fdsefdgfd", "desc smt smt idk \nwhass is it working??? \n\nidk bro :sob:", done = true, pinned = true)
        ProjectRowTile(databaseViewModel, project, {})
    }
}

@Preview
@Composable
internal fun LoadingProjectRowTilePreview() {
    ScaffoldingTheme(false, darkTheme = previewDarkTheme) {
        val databaseViewModel = DatabaseViewModel()
        LoadingProjectRowTile(ProjectLoadingAnimValues(0f, 0f))
    }
}
