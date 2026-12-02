package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.R
import androidx.compose.material3.Icon
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.*
import androidx.compose.ui.draw.rotate
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.TaskRelation
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

enum class ScopePeek(val label: String) {
    PROJECT("Project"),
    TASK("Task")
}

@Composable
fun HomePage(modifier: Modifier = Modifier, databaseVM: DatabaseViewModel)
{ // Main Column
    var selectedScope by rememberSaveable { mutableStateOf(ScopePeek.PROJECT) }
    //val tasksPerProject: MutableList<MutableList<MutableList<Task>>> = mutableListOf()
    //for (i in 0..< databaseVM.projectVM.projectList.count()) {
        //tasksPerProject.add(mutableListOf())
        //for (j in 0..< databaseVM.projectVM.projectList[i].columnList.count()) {
            //tasksPerProject[i].add(mutableListOf())
            //for (k in 0..< databaseVM.projectVM.projectList[i].columnList[j].taskList.count()) {
                //tasksPerProject[i][j].add(databaseVM.projectVM.projectList[i].columnList[j].taskList[k])
            //}
        //}
    //}

    val pVM = databaseVM.projectVM
    val projectList by pVM.projectList.collectAsState()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val sortedTaskList by pVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by pVM.sortedTaskListIsAvailable.collectAsState()

    Column(modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(24.dp))
    {
        Text("Welcome back, ${databaseVM.accountVM.account.username}", color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier.size(10.dp))
        Row(modifier.fillMaxWidth())
        {
            Box(
                modifier
                    .width(160.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier
                    .fillMaxSize()
                    .padding(10.dp))
                {
                    Text(if (sortedTaskListIsAvailable) "${sortedTaskList.count()}" else "-", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    Text("Tasks due", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier.size(10.dp))
                    Column(
                        modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(5))
                            .background(MaterialTheme.colorScheme.background),
                        horizontalAlignment = Alignment.CenterHorizontally)
                    {
                        Text("Top Priority", modifier.padding(top = 10.dp), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier.size(10.dp))
                        if (sortedTaskListIsAvailable) {
                            LazyColumn(modifier.padding(10.dp)) {
                                items(sortedTaskList) { item ->
                                    Box(
                                        modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 40.dp)
                                            .clip(
                                                RoundedCornerShape(15.dp)
                                            )
                                            .background(
                                                MaterialTheme.colorScheme.surface
                                            )
                                            .padding(10.dp)
                                    ) {
                                        Column(modifier.fillMaxSize()) {
                                            Text(
                                                item.task.name,
                                                modifier.padding(5.dp),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Row() {
                                                for (tagColor in item.task.getAllTags(item.project)) {
                                                    Box(
                                                        modifier
                                                            .padding(PaddingValues(horizontal = 5.dp))
                                                            .size(5.dp)
                                                            .clip(CircleShape)
                                                            .background(tagColor.themedColor.color)
                                                    ) {}
                                                }
                                            }
                                        }
                                    }
                                    Spacer(modifier.size(10.dp))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier.width(10.dp))

            Column(modifier.fillMaxHeight()) {
                Box(
                    modifier
                        .fillMaxWidth()
                        .heightIn(min = 100.dp, max = 300.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier.padding(10.dp)) {
                        Row {
                            Icon(painter = painterResource(R.drawable.ic_pin), contentDescription = "", modifier.padding(top = 4.dp) , tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier.width(5.dp))
                            Text("Projects", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }

                        Spacer(modifier.size(10.dp))

                        if (syncingProjects) {
                            LazyColumn() {
                                items(projectList) { project ->
                                    if (project.pinned) {
                                        Box(
                                            modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 40.dp)
                                                .clip(
                                                    RoundedCornerShape(15.dp)
                                                )
                                                .background(MaterialTheme.colorScheme.surface)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                project.name,
                                                modifier.padding(5.dp),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier.size(10.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier.height(10.dp))

                Box(
                    modifier
                        .fillMaxSize()
                        .heightIn(min = 400.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier.padding(10.dp)) {
                        Text("Quick Access", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier.height(10.dp))
                        Row (modifier.fillMaxWidth()) {
                            Spacer(modifier.weight(0.2f))
                            Button({},
                                modifier
                                    .size(50.dp)
                                    .weight(1f),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Icon(painter = painterResource(R.drawable.ic_plus), contentDescription = "", modifier.size(30.dp).rotate(180f), tint = MaterialTheme.colorScheme.onPrimary)
                            }

                            Spacer(modifier.weight(0.2f))

                            Button({},
                                modifier
                                    .size(50.dp)
                                    .weight(1f),
                                contentPadding = PaddingValues(0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                Icon(painter = painterResource(R.drawable.ic_continue), contentDescription = "", modifier.size(30.dp).rotate(180f), tint = MaterialTheme.colorScheme.onPrimary)
                            }
                            Spacer(modifier.weight(0.2f))
                        }

                        Spacer(modifier.height(10.dp))
                        Text("Last Completed", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier.height(5.dp))
                        Column {
                            SecondaryTabRow(selectedTabIndex = selectedScope.ordinal, modifier.clip(
                                RoundedCornerShape(10.dp))) {
                                ScopePeek.entries.forEach {
                                    item -> Tab(
                                        selected = selectedScope == item,
                                        onClick = { selectedScope = item },
                                        text = { Text(item.label) }
                                    )
                                }
                            }

                            when (selectedScope) {
                                ScopePeek.PROJECT -> {
                                    if (sortedTaskListIsAvailable) {
                                        LazyColumn(modifier.padding(10.dp)) {
                                            items(sortedTaskList) { item ->
                                                Box(
                                                    modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 40.dp)
                                                        .clip(
                                                            RoundedCornerShape(15.dp)
                                                        )
                                                        .background(
                                                            MaterialTheme.colorScheme.surface
                                                        )
                                                        .padding(10.dp)
                                                ) {
                                                    Text(
                                                        item.task.name,
                                                        modifier.padding(5.dp),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                Spacer(modifier.size(10.dp))
                                            }
                                        }
                                    }
                                }
                                ScopePeek.TASK -> databaseVM.projectVM
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun HomePagePreview() {
    ScaffoldingTheme (dynamicColor = false, true) {
        val dataVM = viewModel<DatabaseViewModel>()
        dataVM.accountVM.login_mockCustom(AccountState.LoggedIn)
        HomePage(
            databaseVM = dataVM
        )
    }
}