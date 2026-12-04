package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Project
import com.nyp.mgp_a1_app.runtime_data.ProjectColumn
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.runtime_data.Task
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.ProjectPageState
import com.nyp.mgp_a1_app.state.ThemeMode
import com.nyp.mgp_a1_app.ui.ButtonIcon
import com.nyp.mgp_a1_app.ui.floating_overlay.CreateProjectDialog
import com.nyp.mgp_a1_app.ui.floating_overlay.CreateSingleTextFieldDialog
import com.nyp.mgp_a1_app.ui.floating_overlay.CreateTwoTextFieldDialog
import com.nyp.mgp_a1_app.ui.floating_overlay.SingleTextFieldDialogData
import com.nyp.mgp_a1_app.ui.floating_overlay.TwoTextFieldDialogData
import com.nyp.mgp_a1_app.ui.theme.CustomTheme
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale


@Composable
fun SpecificProjectPage(
    databaseVM: DatabaseViewModel,
    modifier: Modifier = Modifier
)
{

    val formatter = DateTimeFormatter
        .ofLocalizedDateTime(FormatStyle.MEDIUM)
        .withLocale(Locale.getDefault())

    val pVM = databaseVM.projectVM
    pVM.observeDirty()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val projectInFocus = pVM.projectInFocus.collectAsState().value
    val focusedProjectSyncState by pVM.focusedProjectSyncState.collectAsState()
    val density = LocalDensity.current

    println("test here is me im here $projectInFocus")

    var containerWidth by remember { mutableStateOf(0.dp) }

    val dVM = databaseVM.directoryVM
    var projectPageState by dVM.states.projectPageState
    var specificProjectPageState by dVM.states.specificProjectPageState
    dVM.trySetDefaultDirectoryState(RevertibleState(specificProjectPageState) { prev -> specificProjectPageState = prev })

    var showCreateColumnDialog by remember { mutableStateOf(false) }
    var showCreateTaskDialog by remember { mutableStateOf(false) }
    val lam: (String, String) -> Unit = { i, v ->

    }
    var createTaskCallback by remember { mutableStateOf(lam) }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        Column {
            Row(
                Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                ButtonIcon(
                    {
                        projectPageState = ProjectPageState.ALL
                        dVM.push(RevertibleState(projectPageState) { prev ->
                            projectPageState = prev
                        })
                        if (projectInFocus != null)
                            pVM.tryFixDirty(projectInFocus.id)
                        pVM.unfocusProject()
                    },
                    R.drawable.ic_arrow,
                    Modifier
                        .rotate(180f)
                        .size(40.dp)
                )

                Spacer(Modifier.width(10.dp))

                if (projectInFocus != null && !syncingProjects) {
                    Text(
                        projectInFocus.name,
                        Modifier.widthIn(max = 400.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2
                    )

                    Spacer(Modifier.weight(1f))

                    Spacer(Modifier.width(10.dp))

                    ButtonIcon(
                        {
                            showCreateColumnDialog = true
                        },
                        R.drawable.ic_plus,
                        Modifier
                            .rotate(180f)
                            .size(40.dp)
                    )
                }
                else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(CustomTheme.colorScheme.loading)
                    )
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "updated as of ",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.labelLarge,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1
                )

                if (projectInFocus != null && !syncingProjects) {
                    Text(
                        projectInFocus.lastEditDate.format(formatter),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.labelLarge,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                }
                else {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(CustomTheme.colorScheme.loading)
                    )
                }
            }

        }

        Box(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { sizePx ->
                    containerWidth = with(density) {
                        sizePx.width.toDp()
                    }
                }
        ) {
            LazyRow(
                Modifier.fillMaxHeight()
            ) {
                if (projectInFocus != null && !syncingProjects) {
                    val project = projectInFocus as Project
                    val columnList = project.columnList.toList()
                    items(columnList) { column ->
                        ProjectColumnUI({

                        },
                            { callback ->
                                showCreateTaskDialog = true
                                createTaskCallback = callback
                        }, project, column, containerWidth, density, databaseVM)
                    }
                } else {
                    items(3) {
                        LoadingProjectColumnUI(databaseVM)
                    }
                }
            }
        }
    }


    if (showCreateColumnDialog) {
        CreateSingleTextFieldDialog(
            SingleTextFieldDialogData(
                "Create Task",
                "Column Name",
                "Enter New Column Name"
            ),
            {
                showCreateColumnDialog = false
            },
            { name ->
                showCreateColumnDialog = false
                if (projectInFocus != null) {
                    databaseVM.projectVM.updateProject(projectInFocus.id) { project ->
                        project.columnList.add(ProjectColumn(name))
                    }
                }
            }
        )
    }

    if (showCreateTaskDialog) {
        CreateTwoTextFieldDialog(
            TwoTextFieldDialogData(
                "Create Column",
                "Task Name",
                "Enter New Task Name",
                "Task Description",
                "Enter New Task Description"
            ),
            {
                showCreateTaskDialog = false
            },
            { name, description ->
                showCreateTaskDialog = false
                createTaskCallback(name, description)
            }
        )
    }

}


@Composable
internal fun LoadingProjectColumnUI(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier) {

}

@Composable
internal fun ProjectColumnUI(
    onTaskClicked: (Task) -> Unit,
    onAddTaskClicked: ((String, String) -> Unit) -> Unit,
    project: Project,
    column: ProjectColumn,
    width: Dp,
    density: Density,
    databaseVM: DatabaseViewModel,
    modifier: Modifier = Modifier
) {

    Column(
        modifier
            .fillMaxHeight()
            .width(width)
            .padding(24.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                column.name,
                color = MaterialTheme.colorScheme.onSecondary,
                style = MaterialTheme.typography.titleLarge,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )

            Spacer(Modifier.weight(1f))

            Spacer(Modifier.width(10.dp))

            ButtonIcon(
                {
                    onAddTaskClicked { name, description ->
                        databaseVM.projectVM.updateColumn(project.id, column) { col ->
                            col.taskList.add(Task(name, description))
                        }
                    }
                },
                R.drawable.ic_plus,
                Modifier.size(30.dp)
            )
        }

        Box(
            Modifier
                .padding(24.dp, 14.dp, 24.dp, 24.dp)
        ) {
            LazyColumn(

            ) {
                items(column.taskList) { task ->
                    TaskRow(onTaskClicked, project, column, task, density, databaseVM)
                }
            }
        }
    }

}

@Composable
internal fun LoadingTaskRow(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier) {

}

@Composable
internal fun TaskRow(
    onTaskClicked: (Task) -> Unit,
    project: Project,
    column: ProjectColumn,
    task: Task,
    density: Density,
    databaseVM: DatabaseViewModel,
    modifier: Modifier = Modifier) {

    Button(
        {
            onTaskClicked(task)
        },
        modifier
            .fillMaxWidth()
            .padding(10.dp),
        true,
        RoundedCornerShape(20.dp),
        ButtonColors(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.onSurface,
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.onSurface
        )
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
                    task.name,
                    Modifier.widthIn(max = contentWidth - 30.dp),
                    color = MaterialTheme.colorScheme.onTertiary,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )
                Spacer(Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                ButtonIcon(
                    {
                        databaseVM.projectVM.updateTask(project.id, column, task) { t ->
                            t.done = !t.done
                        }
                    },
                    R.drawable.ic_check,
                    Modifier.size(20.dp),
                    Color.Transparent,
                    if (task.done) CustomTheme.colorScheme.checked else MaterialTheme.colorScheme.tertiary
                )
            }
            Text(
                task.description,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 4
            )
        }
    }

}

@Composable
internal fun FullTask(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier) {

}

@Preview
@Composable
internal fun SpecificProjectPagePreview() {
    val dbVM = DatabaseViewModel()

    dbVM.settingsVM.setThemeMode(ThemeMode.DARK)
    ScaffoldingTheme(false, dbVM.settingsVM.isDarkTheme()) {
        dbVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        if (true) {
            dbVM.projectVM.mock_EnableAll()
            dbVM.projectVM.focusProject(1u)
        }
        else {
            dbVM.projectVM.mock_DisableAll()
        }
        SpecificProjectPage(dbVM)
    }
}


@Preview
@Composable
internal fun ProjectColumnUIPreview() {
    val dbVM = DatabaseViewModel()

    dbVM.settingsVM.setThemeMode(ThemeMode.DARK)
    ScaffoldingTheme(false, dbVM.settingsVM.isDarkTheme()) {
        dbVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        if (true) {
            dbVM.projectVM.mock_EnableAll()
            dbVM.projectVM.focusProject(1u)
        }
        else {
            dbVM.projectVM.mock_DisableAll()
        }

        val project = dbVM.projectVM.getProjects()[0]

        ProjectColumnUI({}, {}, project, project.columnList[0], 400.dp, LocalDensity.current, dbVM)
    }
}


@Preview
@Composable
internal fun TaskRowPreview() {
    val dbVM = DatabaseViewModel()

    dbVM.settingsVM.setThemeMode(ThemeMode.DARK)
    ScaffoldingTheme(false, dbVM.settingsVM.isDarkTheme()) {
        dbVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        if (true) {
            dbVM.projectVM.mock_EnableAll()
            dbVM.projectVM.focusProject(1u)
        }
        else {
            dbVM.projectVM.mock_DisableAll()
        }

        val project = dbVM.projectVM.getProjects()[0]
        val column = project.columnList[0]
        val task = column.taskList[0]

        TaskRow({}, project, project.columnList[0], task, LocalDensity.current, dbVM)
    }
}
