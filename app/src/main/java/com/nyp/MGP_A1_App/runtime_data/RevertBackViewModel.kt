package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel


interface I_RevertibleState {
    val prevState: Any?
    fun revertToPrevState()
}

/**
 * @param onRevertToPrevState
 * [prevState] will be passed into this function, which the user should implement the setter to set
 * the actual owning state to [prevState]
 */
data class RevertibleState<T : Any> (
    override val prevState: T,
    var onRevertToPrevState: (T) -> Unit
) : I_RevertibleState {

    override fun revertToPrevState() {
        onRevertToPrevState(prevState)
    }
}

enum class RevertType() {
    REVERT,
    EXIT
}

class RevertBackViewModel : ViewModel() {
    private val stack = mutableListOf<I_RevertibleState>()
    private val topIndex get() = stack.size - 1
    val revertType get() = if (stack.isNotEmpty()) RevertType.REVERT else RevertType.EXIT
    val top: I_RevertibleState? get() = if (stack.isNotEmpty()) stack[topIndex] else null
    var defaultRevertibleState: I_RevertibleState? = null
        private set

    fun <T : Any> setDefaultRevertibleState(revertibleState: RevertibleState<T>) {
        defaultRevertibleState = revertibleState
    }

    fun <T : Any> push(revertibleState: RevertibleState<T>) {
        stack.add(revertibleState)
    }
    fun <T : Any> replaceTop(revertibleState: RevertibleState<T>) {
        stack[topIndex] = revertibleState
    }
    fun <T : Any> pop() {
        stack.removeAt(topIndex)
    }

    fun revert() {
        stack[topIndex].revertToPrevState()
        stack.removeAt(topIndex)
    }

}