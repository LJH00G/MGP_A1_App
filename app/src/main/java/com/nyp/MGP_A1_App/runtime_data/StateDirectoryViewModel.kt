package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel

class DirectoryViewModel : ViewModel() {
    private val stateDirectoryStack = mutableListOf<StateDirectory>() // this should always contain at least 1 directory, unless trySetDefaultDirectoryState was never called
    private val stateDirectoryBuffer = mutableListOf<StateDirectory>() // this should always have the same value as topStateDirectory, unless switched state and directories will be buffered here temporarily
    val topStateDirectory: StateDirectory get() = stateDirectoryStack.last()
    val topStateDirectoryInBuffer: StateDirectory get() = stateDirectoryBuffer.last()
    val topIndex get() = stateDirectoryStack.size - 1
    val topIndexOfBuffer get() = stateDirectoryBuffer.size - 1
    val revertType get() = if (topIndex >= 1) RevertType.REVERT else RevertType.EXIT

    val states = DirectoryStateHolder()

    /**
     * IMPORTANT
     *
     * required to make sure current state is always stored and all public val are valid
     */
    inline fun <reified T : I_DirectoryState> trySetDefaultDirectoryState(directoryState: RevertibleState<T>) {
        if (topIndex < 0)
            init(directoryState)
        else if (!topStateDirectoryInBuffer.contains<T>())
            push(directoryState)
    }

    inline fun <reified T : I_DirectoryState> init(directoryState: RevertibleState<T>) {
        push(StateDirectory(listOf(directoryState)))
    }
    inline fun <reified T : I_DirectoryState> push(directoryState: RevertibleState<T>) {
        val recompiledDirectory = StateDirectory.recompile(topStateDirectoryInBuffer.stateStack, directoryState)
        if (recompiledDirectory != null)
            push(recompiledDirectory)
    }

    fun push(stateDirectory: StateDirectory) {
        stateDirectoryBuffer.add(stateDirectory)

        if (topStateDirectoryInBuffer.topState.storedState.childStateType != null)
            return

        stateDirectoryStack.add(topStateDirectoryInBuffer)
        stateDirectoryBuffer.clear()
        stateDirectoryBuffer.add(topStateDirectory)

        println("DirectoryViewModel | pushed to stack. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")
    }

    /**
     * @return whether pop success
     */
    fun pop(): Boolean {
        if (topIndex < 1) {
            println("DirectoryViewModel | pop stack failed, cannot pop stack with size of 1")
            return false
        }

        stateDirectoryStack.removeAt(topIndex)
        stateDirectoryBuffer[0] = topStateDirectory

        println("DirectoryViewModel | popped stack. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")
        return true
    }


    fun revert() {
        println("DirectoryViewModel | reverting directory. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")

        if (pop()) {
            topStateDirectory.revert()
        }

        println("DirectoryViewModel | revert finished. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")
    }

}

enum class RevertType {
    REVERT,
    EXIT
}