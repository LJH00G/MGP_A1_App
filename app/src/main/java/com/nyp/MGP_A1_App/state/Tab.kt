package com.nyp.mgp_a1_app.state

import androidx.annotation.DrawableRes
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.I_DirectoryState
import kotlin.reflect.KClass

enum class Tab(val label: String, @param:DrawableRes val icon: Int) : I_DirectoryState {

    HOME("Home", R.drawable.ic_home),
    PROJECTS("Projects", R.drawable.ic_email) { override val childStateType = ProjectPageState::class },
    CALENDAR("Calendar", R.drawable.ic_list) { override val childStateType = TimeFilter::class },
    ACCOUNT("Account", R.drawable.ic_star);

    override val childStateType: KClass<out I_DirectoryState>? = null
}