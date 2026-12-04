package com.nyp.mgp_a1_app.state

import com.nyp.mgp_a1_app.runtime_data.I_DirectoryState
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable
enum class TimeFilter(val label: String) : I_DirectoryState {

    DAY("Day"),
    WEEK("Week"),
    MONTH("Month");

    override val childStateType = null

}