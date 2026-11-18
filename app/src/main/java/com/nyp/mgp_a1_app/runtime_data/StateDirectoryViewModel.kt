package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class DirectoryViewModel(
    private var dbVM: DatabaseViewModel
) : ViewModel() {
    /**
     * this should always contain at least 1 directory or else everything else will break
     *
     * call [trySetDefaultDirectoryState] or [replace] to init a stack
     */
    private val stateDirectoryStack = mutableListOf<StateDirectory>()
    /**
     * should always have the same value as topStateDirectory unless switched state
     *
     * incomplete directories will be buffered here temporarily when switch state
     */
    private val stateDirectoryBuffer = mutableListOf<StateDirectory>()
    val topStateDirectory: StateDirectory get() = stateDirectoryStack.last()
    val topStateDirectoryInBuffer: StateDirectory get() = stateDirectoryBuffer.last()
    val topIndex get() = stateDirectoryStack.size - 1
    val topIndexOfBuffer get() = stateDirectoryBuffer.size - 1
    private val _revertType = mutableStateOf(RevertType.DEFAULT)
    val revertType get() = _revertType.value
    val states = DirectoryStateHolder()

    /**
     * DANGEROUS
     *
     * clears all directories in the stack, next [trySetDefaultDirectoryState] will set the root state
     */
    fun clearDirectories() {
        stateDirectoryStack.clear()
        stateDirectoryBuffer.clear()
        updateRevertType()
    }

    /**
     * IMPORTANT
     *
     * if [stateDirectoryStack] is empty, [directoryState] will become the root state
     * required to make sure current state is always stored and all public val are valid
     */
    inline fun <reified T : I_DirectoryState> trySetDefaultDirectoryState(directoryState: RevertibleState<T>) {
        if (topIndexOfBuffer < 0)
            replace(directoryState)
        else if (!topStateDirectoryInBuffer.contains<T>())
            push(directoryState)
    }

    /**
     * push a directory that have [directoryState] as root
     */
    inline fun <reified T : I_DirectoryState> replace(directoryState: RevertibleState<T>) {
        println("DirectoryViewModel.replace() | pushing to stack with directory of root $directoryState")
        push(StateDirectory(listOf(directoryState)))
    }
    inline fun <reified T : I_DirectoryState> push(directoryState: RevertibleState<T>) {
        println("DirectoryViewModel.push() | pushing to stack by recompile directory with $directoryState")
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
        updateRevertType()

        println("DirectoryViewModel.push() | pushed to stack. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")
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
        updateRevertType()

        println("DirectoryViewModel | popped stack. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")
        return true
    }


    fun revert() {
        println("DirectoryViewModel | reverting directory. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")

        if (pop()) {
            topStateDirectory.revert()
            updateRevertType()
        }

        println("DirectoryViewModel | revert finished. current stack size: ${stateDirectoryStack.size}, directory: $topStateDirectory")
    }

    private fun updateRevertType() {
        _revertType.value = when (topIndex) {
            -1 -> RevertType.DEFAULT
            0 -> RevertType.EXIT
            else -> RevertType.REVERT
        }
    }

}

enum class RevertType {
    REVERT,
    EXIT,
    DEFAULT
}