package com.nyp.mgp_a1_app.runtime_data

import kotlin.reflect.KClass


/**
 * interface that [StateDirectory] stores
 */
interface I_RevertibleState {
    val storedState: I_DirectoryState
    fun revertToStoredState() {}
}

/**
 * @param onSetAsState
 * [storedState] will be passed into this lambda, which the user should implement the setter to set
 * the actual state variable to [storedState]
 * it will be called in the function [revertToStoredState]
 */
data class RevertibleState<T : I_DirectoryState> (
    override val storedState: T,
    private val onSetAsState: (T) -> Unit
) : I_RevertibleState {
    override fun revertToStoredState() {
        onSetAsState(storedState)
    }

    override fun toString(): String {
        return "RevertibleState(storedState=$storedState)"
    }
}


/**
 * the complete directory constructed from states that the app is in, stored as stack
 */
data class StateDirectory(
    val stateStack: List<I_RevertibleState> = listOf()
) {
    val topIndex get() = stateStack.size - 1
    val topState get() = stateStack[topIndex]

    companion object {
        /**
         * create a new directory by trying to find a state in [existingStack] that has the same type
         * as [directoryState], and replace that state
         *
         * if cannot find a state in [existingStack] that has the same type as [directoryState],
         * try to add [directoryState] to the top of [existingStack]
         *
         * @return
         * recompiled directory
         *
         * return null instead if [directoryState] is the exact same as [existingStack].last()
         */
        inline fun <reified T : I_DirectoryState> recompile(existingStack: List<I_RevertibleState>, directoryState: RevertibleState<T>): StateDirectory? {
            val stack = existingStack.toMutableList()
            println("Directory.recompile() | recompile directory with existingStack: $existingStack and directoryState: $directoryState")

            var foundIt = -1
            for (i in stack.indices.reversed())
                if (stack[i].storedState is T)
                    foundIt = i

            if (foundIt == -1) {
                println("trying to add state to stack")

                if (stack.isNotEmpty()) {
                    val childType = stack.last().storedState.childStateType
                        ?: throw IllegalStateException("trying to add state but existingStack.last().storedState does not have a child state")
                    if (!childType.isInstance(directoryState.storedState))
                        throw IllegalArgumentException("trying to add state but directoryState.storedState is not a child state of existingStack.last().storedState")
                }

                stack.add(directoryState)
                println("added state to stack")
            }
            else {
                if (foundIt == stack.size - 1 && existingStack.last().storedState as T == directoryState.storedState) {
                    println("Directory.recompile() | directoryState is the same as existingStack.last(), discarding recompilation")
                    return null
                }

                val subDirectoryStates = stack.subList(foundIt, stack.size)
                println("removed subDirectoryStates: $subDirectoryStates")
                subDirectoryStates.clear()

                stack.add(directoryState)
            }

            println("Directory.recompile() | recompile directory finished, result stack: $stack")
            return StateDirectory(stack)
        }
    }

    inline fun <reified T : Any> contains(): Boolean {
        stateStack.forEach {
            if (it.storedState is T)
                return true
        }
        return false
    }

    fun revert() {
        stateStack.forEach {
            it.revertToStoredState()
        }
    }
}

