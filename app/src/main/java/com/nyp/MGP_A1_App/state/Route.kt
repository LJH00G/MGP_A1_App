package com.nyp.mgp_a1_app.state

import kotlinx.serialization.Serializable
import com.nyp.mgp_a1_app.ui.pages.TimeFilter
import java.time.LocalDate

@Serializable
sealed interface Route {
    val tab: Tab
    @Serializable data object Home : Route { override val tab get() = Tab.PAGE1 }
    @Serializable data object Projects : Route { override val tab get() = Tab.PAGE2 }
    @Serializable data class Calendar(
        val view: TimeFilter = TimeFilter.MONTH,
        val epochDay : Long = LocalDate.now().toEpochDay()
    ) : Route { override val tab get() = Tab.PAGE3 }
    @Serializable data object Account : Route { override val tab get() = Tab.PAGE4 }
}