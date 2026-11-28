package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import com.nyp.mgp_a1_app.R
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

enum class TimeFilter(val label: String) {
    DAY("Day"),
    WEEK("Week"),
    MONTH("Month")
}

class CalendarViewModel : ViewModel()
{
    val sampleTasks = listOf(
        ProjectTask(LocalDateTime.of(2026, 12, 5, 0, 0, 0), "Finish MGP"),
        ProjectTask(LocalDateTime.of(2026, 11, 28, 0, 0, 0), "Plan for birthday party"),
        ProjectTask(LocalDateTime.of(2026, 12, 11, 0, 0, 0), "Create art"),
        ProjectTask(LocalDateTime.of(2026, 12, 5, 0, 0, 0), "Finish MGP"),
        ProjectTask(LocalDateTime.of(2026, 11, 28, 0, 0, 0), "Plan for birthday party"),
        ProjectTask(LocalDateTime.of(2026, 12, 11, 0, 0, 0), "Create art"),
        ProjectTask(LocalDateTime.of(2026, 12, 5, 0, 0, 0), "Finish MGP"),
        ProjectTask(LocalDateTime.of(2026, 11, 28, 0, 0, 0), "Plan for birthday party"),
        ProjectTask(LocalDateTime.of(2026, 12, 11, 0, 0, 0), "Create art"),
        ProjectTask(LocalDateTime.of(2026, 12, 5, 0, 0, 0), "Finish MGP"),
        ProjectTask(LocalDateTime.of(2026, 11, 28, 0, 0, 0), "Plan for birthday party"),
        ProjectTask(LocalDateTime.of(2026, 12, 11, 0, 0, 0), "Create art")
    )

    val taskList = sampleTasks.sortedBy { it.deadline }.toMutableStateList()

    fun GetWeekOfYear(date: LocalDate = LocalDate.now()): Int {
        val weekFields = WeekFields.of(Locale.getDefault())
        return date.get(weekFields.weekOfYear())
    }
}

@Composable
fun CalendarPage(modifier: Modifier = Modifier, viewModel: CalendarViewModel = viewModel(), databaseVM: DatabaseViewModel)
{
    var selectedView by rememberSaveable { mutableStateOf(TimeFilter.WEEK) }

    Column(modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(24.dp))
    {
        SecondaryTabRow(selectedTabIndex = selectedView.ordinal, modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))) {
            TimeFilter.entries.forEach {
                    item -> Tab(
                selected = selectedView == item,
                onClick = { selectedView = item },
                text = { Text(item.label) }
            )
            }
        }

        Spacer(modifier.size(10.dp))

        when (selectedView) {
            TimeFilter.DAY -> {
                DayView(viewModel.taskList)
            }

            TimeFilter.WEEK -> {
                WeekView(viewModel.taskList)
            }

            TimeFilter.MONTH -> {

            }
        }
    }
}

@Composable
fun DayView(tasks: List<ProjectTask>, modifier: Modifier = Modifier) {
    var selectedDate by rememberSaveable { mutableStateOf(LocalDate.now()) }
    val tasksByHour = rememberSaveable(tasks, selectedDate) { tasks.filter { it.deadline.toLocalDate() == selectedDate } .groupBy { it.deadline.hour } }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = LocalDateTime.now().hour)
    val arrowButtonColors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)

    Column(modifier.fillMaxSize()) {
        Row(modifier.fillMaxWidth().height(80.dp).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {

            Button({selectedDate = selectedDate.minusDays(1)},
                modifier
                .size(50.dp),
                contentPadding = PaddingValues(0.dp),
                colors = arrowButtonColors) {
                Icon(painter = painterResource(R.drawable.ic_arrow), contentDescription = "", modifier.size(40.dp).rotate(180f), tint = MaterialTheme.colorScheme.onPrimary)
            }

            Spacer(modifier.width(20.dp))
            Text("$selectedDate", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.width(20.dp))

            Button({selectedDate = selectedDate.plusDays(1)},
                modifier
                    .size(50.dp),
                contentPadding = PaddingValues(0.dp),
                colors = arrowButtonColors) {
                Icon(painter = painterResource(R.drawable.ic_arrow), contentDescription = "", modifier.size(40.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }

        LazyColumn(modifier.fillMaxSize(), state = listState) {
            items (24, key = { it }) {
                    hour -> HourRow(hour = hour, tasks = tasksByHour[hour].orEmpty())
                            HorizontalDivider()
            }
        }
    }
}

@Composable
fun WeekView(tasks: List<ProjectTask>, modifier: Modifier = Modifier, viewModel: CalendarViewModel = viewModel()) {
    var selectedWeek by rememberSaveable { mutableIntStateOf(viewModel.GetWeekOfYear()) }
    val tasksByDay = remember(tasks, selectedWeek) { tasks.filter {viewModel.GetWeekOfYear(it.deadline.toLocalDate()) == selectedWeek} .groupBy { it.deadline.dayOfWeek } }
    val arrowButtonColors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = LocalDateTime.now().dayOfWeek.value)

    Column(modifier.fillMaxSize()) {
        Row(modifier.fillMaxWidth().height(80.dp).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {

            Button({},
                modifier
                    .size(50.dp),
                contentPadding = PaddingValues(0.dp),
                colors = arrowButtonColors) {
                Icon(painter = painterResource(R.drawable.ic_arrow), contentDescription = "", modifier.size(40.dp).rotate(180f), tint = MaterialTheme.colorScheme.onPrimary)
            }

            Spacer(modifier.width(20.dp))
            Text("Week $selectedWeek", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.width(20.dp))

            Button({},
                modifier
                    .size(50.dp),
                contentPadding = PaddingValues(0.dp),
                colors = arrowButtonColors) {
                Icon(painter = painterResource(R.drawable.ic_arrow), contentDescription = "", modifier.size(40.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }

        LazyRow(modifier.fillMaxSize(), state = listState) {
            items (7, key = { it }) {
                day -> DayColumn(day = day, tasks = tasksByDay[DayOfWeek.of(day + 1)].orEmpty())
                        VerticalDivider()
            }
        }
    }
}

@Composable
fun HourRow(hour: Int, tasks: List<ProjectTask>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = 64.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = LocalTime.of(hour, 0).format(DateTimeFormatter.ofPattern("h a")),
            modifier.width(64.dp).padding(8.dp),
            style = MaterialTheme.typography.labelMedium)

        LazyRow(modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)) {
            items (tasks) { task ->
                Box(modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp)) {

                    Text(task.taskName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

@Composable
fun DayColumn(day: Int, tasks: List<ProjectTask>, modifier: Modifier = Modifier) {
    Column(modifier
        .fillMaxHeight()
        .widthIn(min = 100.dp)
        .clip(RoundedCornerShape(20.dp))
        .padding(5.dp)
        .background(MaterialTheme.colorScheme.surface),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = DayOfWeek.of(day + 1).getDisplayName(TextStyle.SHORT, Locale.getDefault()), fontWeight = FontWeight.Bold)
        LazyColumn(modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)) {
            items(tasks) {
                task -> Box(
                    modifier.clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(task.taskName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surfaceVariant)
                }
            }
        }
    }
}

@Preview
@Composable
fun CalendarPagePreview() {
    ScaffoldingTheme (dynamicColor = false, false) {
        val dataVM = viewModel<DatabaseViewModel>()
        dataVM.accountVM.test("knight", "abc")
        CalendarPage(
            databaseVM = dataVM
        )
    }
}