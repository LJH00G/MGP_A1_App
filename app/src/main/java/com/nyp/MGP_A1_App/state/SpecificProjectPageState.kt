package com.nyp.mgp_a1_app.state

import com.nyp.mgp_a1_app.runtime_data.I_DirectoryState
import kotlin.reflect.KClass

enum class SpecificProjectPageState : I_DirectoryState {

    ALL,
    CARD,
    SETTINGS;

    override val childStateType: KClass<out I_DirectoryState>? = null

}