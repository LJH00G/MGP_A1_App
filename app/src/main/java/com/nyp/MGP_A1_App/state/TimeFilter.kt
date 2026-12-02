package com.nyp.mgp_a1_app.state

import com.nyp.mgp_a1_app.runtime_data.I_DirectoryState
import kotlinx.serialization.Serializable
import kotlin.reflect.KClass

@Serializable
enum class TimeFilter(val label: String) : I_DirectoryState {

    DAY("Day") { override val isFinal = true },
    WEEK("Week") { override val isFinal = true },
    MONTH("Month") { override val isFinal = true };

    override val childStateType = null


}