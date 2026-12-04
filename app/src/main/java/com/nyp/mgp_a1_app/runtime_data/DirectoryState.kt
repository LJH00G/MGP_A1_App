package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.nyp.mgp_a1_app.state.ProjectPageState
import com.nyp.mgp_a1_app.state.SpecificProjectPageState
import com.nyp.mgp_a1_app.state.Tab
import com.nyp.mgp_a1_app.state.TimeFilter
import java.time.LocalDate
import kotlin.reflect.KClass

/**
 * required interface that [I_RevertibleState] needs
 *
 * @property childStateType
 * defines what state that this state can follow up with in the state directory
 *
 * for example, the sample below shows an enum class where all enums default override [childStateType]
 * with null, and some enums override it with actual types inherited from [I_DirectoryState],
 * like[com.nyp.mgp_a1_app.state.TimeFilter]
 * @sample com.nyp.mgp_a1_app.state.Tab
 */
interface I_DirectoryState {
    val childStateType: KClass<out I_DirectoryState>?
}

data class DirectoryStateHolder(
    val mainTab: MutableState<Tab> = mutableStateOf(Tab.HOME),
    val calendarView: MutableState<TimeFilter> = mutableStateOf(TimeFilter.MONTH),
    val calendarDate: MutableState<LocalDate> = mutableStateOf(LocalDate.now()),
    val projectPageState: MutableState<ProjectPageState> = mutableStateOf(ProjectPageState.ALL),
    val specificProjectPageState: MutableState<SpecificProjectPageState> = mutableStateOf(SpecificProjectPageState.ALL)
)

