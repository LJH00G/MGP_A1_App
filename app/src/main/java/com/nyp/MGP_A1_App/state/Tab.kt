package com.nyp.mgp_a1_app.state

import androidx.annotation.DrawableRes
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.I_DirectoryState
import kotlin.reflect.KClass

/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(val label: String, @param:DrawableRes val icon: Int) : I_DirectoryState {

    HOME("Home", R.drawable.ic_home) {
        override val isFinal = true
    },
    PROJECTS("Projects", R.drawable.ic_email) {
        override val isFinal = true
    },
    CALENDAR("Calendar", R.drawable.ic_list) {
        override val childStateType = TimeFilter::class
        override val isFinal = false
    },
    ACCOUNT("Account", R.drawable.ic_star) {
        override val isFinal = true
    };

    override val childStateType: KClass<out I_DirectoryState>? = null
}