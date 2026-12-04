package com.nyp.mgp_a1_app.state

import com.nyp.mgp_a1_app.runtime_data.I_DirectoryState
import kotlin.reflect.KClass

enum class ProjectPageState : I_DirectoryState {
    ALL,
    SPECIFIC { override val childStateType = SpecificProjectPageState::class };

    override val childStateType: KClass<out I_DirectoryState>? = null
}