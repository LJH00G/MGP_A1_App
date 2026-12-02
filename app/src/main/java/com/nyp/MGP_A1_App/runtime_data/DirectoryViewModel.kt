package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel
import kotlin.reflect.KClass

interface I_DirectoryState {
    val childStateType: KClass<out I_DirectoryState>?
    val isFinal: Boolean
}

interface I_RevertibleState {
    val storedState: I_DirectoryState
    fun revertToStoredState() {}
}

/**
 * @param onSetAsState
 * [storedState] will be passed into this function, which the user should implement the setter to set
 * the actual owning state to [storedState]
 */
data class RevertibleState<T : I_DirectoryState> (
    override val storedState: T,
    val onSetAsState: (T) -> Unit
) : I_RevertibleState {
    override fun revertToStoredState() {
        onSetAsState(storedState)
    }
}



data class Directory(
    val stateStack: List<I_RevertibleState> = listOf()
) {
    val topIndex get() = stateStack.size - 1
    val topState get() = stateStack[topIndex]

    companion object {
        inline fun <reified T : I_DirectoryState> create(existingStack: List<I_RevertibleState>, directoryState: RevertibleState<T>): Directory {
            val stack = existingStack.toMutableList()
            println("Directory.create() | regenerating directory with existingStack: $existingStack and directoryState: $directoryState")

            var foundIt = -1
            for (i in stack.indices.reversed())
                if (stack[i].storedState is T)
                    foundIt = i

            if (foundIt == -1) {
                println("trying to append state to stack")

                if (stack.isNotEmpty()) {
                    val childType = stack.last().storedState.childStateType
                        ?: throw IllegalStateException("trying to append state but existingStack.last().storedState does not have a child state")
                    if (!childType.isInstance(directoryState.storedState))
                        throw IllegalArgumentException("trying to append state but directoryState.storedState is not a child state of existingStack.last().storedState")
                }

                stack.add(directoryState)
                println("appended")
            }
            else {
                val subDirectoryStates = stack.subList(foundIt, stack.size)
                println("removed subDirectoryStates: $subDirectoryStates")
                subDirectoryStates.clear()

                stack.add(directoryState)
            }

            println("Directory.create() | regenerate directory finished, result stack: $stack")
            return Directory(stack)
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


class DirectoryViewModel : ViewModel() {

    private val directoryStack = mutableListOf<Directory>()
    private val tempDirectories = mutableListOf<Directory>()
    val topDirectory: Directory get() = directoryStack.last()
    val topDirectoryTemp: Directory get() = tempDirectories.last()
    val topIndex get() = directoryStack.size - 1
    val topIndexTemp get() = tempDirectories.size - 1

    val revertType get() = if (topIndex >= 1) RevertType.REVERT else RevertType.EXIT

    /**
     * required to make sure current state is always stored, and all public val are valid
     */
    inline fun <reified T : I_DirectoryState> trySetDefaultDirectoryState(directoryState: RevertibleState<T>) {
        if (topIndex < 0)
            init(directoryState)
        else if (!topDirectoryTemp.contains<T>())
            push(directoryState)
    }

    inline fun <reified T : I_DirectoryState> init(directoryState: RevertibleState<T>) {
        push(Directory.create(listOf(), directoryState))
    }
    inline fun <reified T : I_DirectoryState> push(directoryState: RevertibleState<T>) {
        push(Directory.create(topDirectoryTemp.stateStack, directoryState))
    }

    fun push(directory: Directory) {
        tempDirectories.add(directory)

        if (!tempDirectories[topIndexTemp].topState.storedState.isFinal)
            return

        directoryStack.add(tempDirectories[topIndexTemp])
        tempDirectories.clear()
        tempDirectories.add(topDirectory)

        println("DirectoryViewModel | pushed to stack. current stack size: ${directoryStack.size}, directory: ${directoryStack[topIndex]}")
    }

    /**
     * @return whether pop success
     */
    fun pop(): Boolean {
        if (topIndex < 1) {
            println("DirectoryViewModel | pop stack failed, cannot pop stack with size of 1")
            return false
        }

        directoryStack.removeAt(topIndex)
        tempDirectories[0] = topDirectory

        println("DirectoryViewModel | popped stack. current stack size: ${directoryStack.size}, directory: ${directoryStack[topIndex]}")
        return true
    }


    fun revert() {
        println("DirectoryViewModel | reverting directory. current stack size: ${directoryStack.size}, directory: ${directoryStack[topIndex]}")

        if (pop()) {
            directoryStack[topIndex].revert()
        }

        println("DirectoryViewModel | revert finished. current stack size: ${directoryStack.size}, directory: ${directoryStack[topIndex]}")
    }

}

enum class RevertType {
    REVERT,
    EXIT
}