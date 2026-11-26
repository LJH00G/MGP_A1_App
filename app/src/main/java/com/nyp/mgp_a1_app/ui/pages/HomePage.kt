package com.nyp.mgp_a1_app.ui.pages

import androidx.annotation.RestrictTo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.R
import androidx.compose.material3.Icon
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.*
import com.nyp.mgp_a1_app.runtime_data.Account
import com.nyp.mgp_a1_app.runtime_data.AccountViewModel
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.ui.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import java.time.LocalDate

data class ProjectTask(var deadline: LocalDate, var taskName: String, var taskDescription: String = "")
enum class ScopePeek(val label: String) {
    PROJECT("Project"),
    TASK("Task")
}

class HomeViewModel : ViewModel()
{
    val sampleTasks = listOf(
        ProjectTask(LocalDate.of(2026, 12, 5), "Finish MGP"),
        ProjectTask(LocalDate.of(2026, 11, 28), "Plan for birthday party"),
        ProjectTask(LocalDate.of(2026, 12, 11), "Create art"),
        ProjectTask(LocalDate.of(2026, 12, 5), "Finish MGP"),
        ProjectTask(LocalDate.of(2026, 11, 28), "Plan for birthday party"),
        ProjectTask(LocalDate.of(2026, 12, 11), "Create art"),
        ProjectTask(LocalDate.of(2026, 12, 5), "Finish MGP"),
        ProjectTask(LocalDate.of(2026, 11, 28), "Plan for birthday party"),
        ProjectTask(LocalDate.of(2026, 12, 11), "Create art"),
        ProjectTask(LocalDate.of(2026, 12, 5), "Finish MGP"),
        ProjectTask(LocalDate.of(2026, 11, 28), "Plan for birthday party"),
        ProjectTask(LocalDate.of(2026, 12, 11), "Create art")
    )

    val taskList = sampleTasks.sortedBy { it.deadline }.toMutableStateList()
}

@Composable
fun HomePage(modifier: Modifier = Modifier, viewModel: HomeViewModel = viewModel(), databaseVM: DatabaseViewModel)
{ // Main Column
    var selectedScope by rememberSaveable { mutableStateOf(ScopePeek.PROJECT) }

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
                    Text("${viewModel.taskList.count()}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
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
                        LazyColumn(modifier.padding(10.dp)) {
                            items(viewModel.taskList) {
                                item -> Box(modifier
                                .fillMaxWidth()
                                .heightIn(min = 40.dp)
                                .clip(
                                    RoundedCornerShape(15.dp)
                                )
                                .background(
                                    MaterialTheme.colorScheme.surface
                                )
                                .padding(10.dp)) {
                                    Text(item.taskName, modifier.padding(5.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier.size(10.dp))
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
                        .heightIn(min = 100.dp, max = 400.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier.padding(10.dp)) {
                        Row() {
                            Icon(painter = painterResource(R.drawable.ic_pin), contentDescription = "", modifier.padding(top = 4.dp),tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier.width(5.dp))
                            Text("Projects", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }

                Spacer(modifier.height(10.dp))

                Box(
                    modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier.padding(10.dp)) {
                        Text("Quick Peek", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier.height(10.dp))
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
                                    LazyColumn(modifier.padding(10.dp)) {
                                        items(viewModel.taskList) {
                                                item -> Box(modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 40.dp)
                                            .clip(
                                                RoundedCornerShape(15.dp)
                                            )
                                            .background(
                                                MaterialTheme.colorScheme.surface
                                            )
                                            .padding(10.dp)) {
                                            Text(item.taskName, modifier.padding(5.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                            Spacer(modifier.size(10.dp))
                                        }
                                    }
                                }
                                ScopePeek.TASK -> viewModel.taskList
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
    ScaffoldingTheme (dynamicColor = false, false) {
        val dataVM = DatabaseViewModel()
        dataVM.accountVM.test("lastknight", "abc")
        HomePage(
            databaseVM = dataVM
        )
    }
}