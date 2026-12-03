package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.nyp.mgp_a1_app.runtime_data.ProjectViewModel
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.runtime_data.TaskRelation
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.TimeFilter
import com.nyp.mgp_a1_app.ui.theme.CustomTheme
import java.time.DayOfWeek
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters
import java.util.Locale

fun getStartOfWeek(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

@Composable
fun CalendarPage(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier)
{
    val dVM = databaseVM.directoryVM
    var view by dVM.states.calendarView
    var date by dVM.states.calendarDate

    fun changeView(viewFilter: TimeFilter) {
        view = viewFilter
        databaseVM.directoryVM.push(RevertibleState(viewFilter) { prev -> view = prev })
    }

    databaseVM.directoryVM.trySetDefaultDirectoryState(RevertibleState(view) { state -> view = state } )

    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .padding(24.dp))
    {
        Text("Project Calendar", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        HorizontalDivider(modifier.fillMaxWidth().height(10.dp), thickness = 2.dp, color = MaterialTheme.colorScheme.onSurface)
        SecondaryTabRow(selectedTabIndex = view.ordinal,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(
                    border = BorderStroke(
                        2.dp,
                        MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(20.dp)),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            indicator = {},
            divider = {}) {
            TimeFilter.entries.forEach {
                viewFilter ->
                val background by animateColorAsState(
                    targetValue = if (view == viewFilter) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(50),
                    label = "tabBackground"
                )

                val labelColor by animateColorAsState(
                    targetValue = if (view == viewFilter) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(50),
                    label = "tabLabel"
                )

                Tab(
                    selected = view == viewFilter,
                    onClick = { changeView(viewFilter) },
                    modifier.clip(RoundedCornerShape(20.dp)).background(background),
                    text = { Text(viewFilter.label, color = labelColor) }
            )
            }
        }

        Spacer(modifier.size(10.dp))

        when (view) {
            TimeFilter.DAY -> {
                DayView(databaseVM.projectVM, date, onDateChange = { date = it }, angle )
            }

            TimeFilter.WEEK -> {
                WeekView(databaseVM.projectVM, angle)
            }

            TimeFilter.MONTH -> {
                MonthView(databaseVM.projectVM, onDateClick = {
                    changeView(TimeFilter.DAY)
                    date = it
                }, angle)
            }
        }
    }
}

@Composable
fun DayView(projectVM: ProjectViewModel, selectedDate: LocalDate, onDateChange: (LocalDate) -> Unit, loadingAngle: Float, modifier: Modifier = Modifier) {

    val sortedTaskList by projectVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by projectVM.sortedTaskListIsAvailable.collectAsState()

    if (sortedTaskListIsAvailable) {
        val tasksByHour = rememberSaveable(sortedTaskList, selectedDate) { sortedTaskList.filter { it.task.endDate == selectedDate } .groupBy { it.task.endDate.hour } }
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = LocalDateTime.now().hour)
        val arrowButtonColors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)

        Column(modifier.fillMaxSize()) {
            Row(modifier.fillMaxWidth().height(80.dp).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {

                Button({onDateChange(selectedDate.minusDays(1))},
                    modifier
                        .size(50.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = arrowButtonColors) {
                    Icon(painter = painterResource(R.drawable.ic_arrow), contentDescription = "", modifier.size(40.dp).rotate(180f), tint = MaterialTheme.colorScheme.onPrimary)
                }

                Spacer(modifier.width(20.dp))
                Text("$selectedDate", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier.width(20.dp))

                Button({onDateChange(selectedDate.plusDays(1))},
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
    else {
        repeat(15) {
            Box(
                modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .clip(
                        RoundedCornerShape(15.dp)
                    )
                    .background(
                        CustomTheme.colorScheme.loading
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_loading),
                    "loading",
                    modifier.rotate(loadingAngle),
                    tint = CustomTheme.colorScheme.onLoading
                )
            }

            Spacer(modifier.size(10.dp))
        }
    }
}

@Composable
fun WeekView(projectVM: ProjectViewModel, loadingAngle: Float, modifier: Modifier = Modifier) {

    val sortedTaskList by projectVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by projectVM.sortedTaskListIsAvailable.collectAsState()

    if (sortedTaskListIsAvailable) {
        val dateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy")
        val today = remember { LocalDate.now() }

        val minWeekStart = remember(today) { getStartOfWeek(LocalDate.of(today.year - 1,1,1)) }
        val maxWeekStart = remember(today) { getStartOfWeek(LocalDate.of(today.year + 1, 1, 1)) }

        var weekStartEpoch by rememberSaveable { mutableLongStateOf(getStartOfWeek(today).toEpochDay()) }
        val weekStart = LocalDate.ofEpochDay(weekStartEpoch)
        val weekEnd = weekStart.plusDays(6)
        val weekNumber = weekStart.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)

        fun shiftWeek(delta: Long)  {
            val next = weekStart.plusWeeks(delta)
            weekStartEpoch = when {
                next < minWeekStart -> minWeekStart.toEpochDay()
                next > maxWeekStart -> maxWeekStart.toEpochDay()
                else -> next.toEpochDay()
            }
        }

        val tasksByDay = remember(sortedTaskList, weekStartEpoch) { sortedTaskList.filter { it.task.endDate.toLocalDate() in weekStart..weekEnd } .groupBy { it.task.endDate.dayOfWeek } }
        val arrowButtonColors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = today.dayOfWeek.value)

        Column(modifier.fillMaxSize()) {
            Row(modifier.fillMaxWidth().height(80.dp).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center) {

                Button({ shiftWeek(-1) },
                    modifier
                        .size(50.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = arrowButtonColors) {
                    Icon(painter = painterResource(R.drawable.ic_arrow), contentDescription = "", modifier.size(40.dp).rotate(180f), tint = MaterialTheme.colorScheme.onPrimary)
                }

                Spacer(modifier.width(20.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Week $weekNumber", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "${weekStart.format(dateFormatter)} - ${weekEnd.format(dateFormatter)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(modifier.width(20.dp))

                Button({ shiftWeek(1) },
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
    else {
        repeat(15) {
            Box(
                modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .clip(
                        RoundedCornerShape(15.dp)
                    )
                    .background(
                        CustomTheme.colorScheme.loading
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_loading),
                    "loading",
                    modifier.rotate(loadingAngle),
                    tint = CustomTheme.colorScheme.onLoading
                )
            }

            Spacer(modifier.size(10.dp))
        }
    }
}

@Composable
fun MonthView(projectVM: ProjectViewModel, onDateClick: (LocalDate) -> Unit, loadingAngle: Float, modifier: Modifier = Modifier) {

    val sortedTaskList by projectVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by projectVM.sortedTaskListIsAvailable.collectAsState()

    if (sortedTaskListIsAvailable) {
        val today = LocalDate.now()
        val taskCounts = remember(sortedTaskList) { sortedTaskList.groupingBy { it.task.endDate.toLocalDate() }.eachCount() }
        val previousMonths = (1..12).map { YearMonth.of(today.year - 1, it) }
        val currentMonths = (1..12).map { YearMonth.of(today.year, it) }
        val nextMonths = (1..12).map { YearMonth.of(today.year + 1, it) }
        val months = remember { previousMonths + currentMonths + nextMonths }
        val listState = rememberLazyListState(initialFirstVisibleItemIndex = today.monthValue + 11)

        LazyColumn(modifier.
        fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)) {
            items(months, key = { it.toString() } ) {
                    month -> MonthSection(month = month, taskCounts = taskCounts, today = today, onDateClick = onDateClick)
            }
        }
    }
    else {
        repeat(15) {
            Box(
                modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .clip(
                        RoundedCornerShape(15.dp)
                    )
                    .background(
                        CustomTheme.colorScheme.loading
                    )
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_loading),
                    "loading",
                    modifier.rotate(loadingAngle),
                    tint = CustomTheme.colorScheme.onLoading
                )
            }

            Spacer(modifier.size(10.dp))
        }
    }
}

@Composable
fun HourRow(hour: Int, tasks: List<TaskRelation>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().heightIn(min = 64.dp).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = LocalTime.of(hour, 0).format(DateTimeFormatter.ofPattern("h a")),
            modifier.width(64.dp).padding(8.dp),
            style = MaterialTheme.typography.labelMedium)

        LazyRow(modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)) {
            items (tasks) { item ->
                Box(modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp)) {

                    Text(item.task.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surfaceVariant)
                    Row {
                        for (tagColor in item.task.getAllTags(item.project)) {
                            Box(modifier
                                .padding(PaddingValues(horizontal = 5.dp))
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(tagColor.themedColor.color)) {}
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DayColumn(day: Int, tasks: List<TaskRelation>, modifier: Modifier = Modifier) {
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
                item -> Box(
                    modifier.clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(item.task.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.surfaceVariant)
                    Row {
                        for (tagColor in item.task.getAllTags(item.project)) {
                            Box(
                                modifier
                                    .padding(top = 18.dp, end = 5.dp)
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(tagColor.themedColor.color)
                            )
                    }
                }
                }
            }
        }
    }
}

@Composable
fun MonthSection(month: YearMonth, taskCounts: Map<LocalDate, Int>, today: LocalDate, onDateClick: (LocalDate) -> Unit, modifier: Modifier = Modifier) {
    val leadingBlanks = month.atDay(1).dayOfWeek.value - 1
    val cells = remember(month) { List(leadingBlanks) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) } }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier.height(4.dp))
        Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DayOfWeek.entries.forEach {
                dayOfWeek -> Text(
                    text = dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                    modifier = modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        cells.chunked(7).forEach { week ->
            Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                week.forEach { date ->
                    if (date == null) {
                        Spacer(modifier.weight(1f))
                    } else {
                        DataCell(
                            date = date,
                            taskCount = taskCounts[date] ?: 0,
                            isToday = date == today,
                            onClick = { onDateClick(date) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                repeat(7 - week.size) { Spacer(modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun DataCell(date: LocalDate, taskCount: Int, isToday: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val intensity = minOf(taskCount, 4) / 4f
    val containerColor = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primary, intensity)
    val contentColor = if (intensity >= 0.5f) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Button(
        onClick = onClick,
        modifier.aspectRatio(1f),
        shape = RoundedCornerShape(6.dp),
        contentPadding = PaddingValues(0.dp),
        border = if (isToday) BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface) else null,
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor)
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Preview
@Composable
fun CalendarPagePreview() {
    ScaffoldingTheme (dynamicColor = false, false) {
        val dataVM = viewModel<DatabaseViewModel>()
        dataVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        dataVM.projectVM.mock_EnableAll()
        CalendarPage(databaseVM = dataVM)
    }
}

@Preview
@Composable
fun CalendarPagePreview_loading() {
    ScaffoldingTheme (dynamicColor = false, false) {
        val dataVM = viewModel<DatabaseViewModel>()
        dataVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        dataVM.projectVM.mock_DisableAll()
        CalendarPage(databaseVM = dataVM)
    }
}