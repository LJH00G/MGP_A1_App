package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.nyp.mgp_a1_app.state.Tab
import com.nyp.mgp_a1_app.state.Route

class NavigationViewModel : ViewModel() {
    private val _stack = mutableStateListOf<Route>(Route.Home)
    val current: Route get() = _stack.last()
    val canPop: Boolean get() = _stack.size > 1

    fun push(route: Route) { if (route != current) _stack.add(route) }
    fun replaceTop(route: Route) { _stack[_stack.lastIndex] = route }
    fun pop() { if (canPop) _stack.removeAt(_stack.lastIndex) }

    // If the tab has a recent screen, go to that, or else just start fresh at the default root
    fun switchTab(tab: Tab) {
        if (current.tab == tab) return
        val i = _stack.indexOfLast { it.tab == tab }
        if (i >= 0) _stack.add(_stack.removeAt(i)) else _stack.add(tab.root())
    }

    // Call this function when logging out (AccountPage)
    fun resetNavigation() { _stack.clear(); _stack.add(Route.Home) }
}

