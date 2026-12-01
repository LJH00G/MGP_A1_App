package com.nyp.mgp_a1_app.state

import androidx.annotation.DrawableRes
import com.nyp.mgp_a1_app.R

/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(val label: String, @param:DrawableRes val icon: Int) {
    PAGE1("Page 1", R.drawable.ic_home),
    PAGE2("Page 2", R.drawable.ic_email),
    PAGE3("Page 3", R.drawable.ic_list),
    PAGE4("Page 4", R.drawable.ic_star);

    fun root(): Route = when (this) {
        Tab.PAGE1 -> Route.Home
        Tab.PAGE2 -> Route.Projects
        Tab.PAGE3 -> Route.Calendar()
        Tab.PAGE4 -> Route.Account
    }
}