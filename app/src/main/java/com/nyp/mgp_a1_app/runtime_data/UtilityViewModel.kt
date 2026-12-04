package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class UtilityViewModel(
    private var dbVM: DatabaseViewModel
) : ViewModel() {

    /************************************ delayed callback ************************************/
    private val delayedCallbackJobMap = mutableMapOf<Int, Job>()
    private var idCounter = 0

    private fun getNewDelayedCallbackID(): Int {
        return idCounter++;
    }

    fun isCallbackDelayed(id: Int): Boolean {
        return delayedCallbackJobMap.contains(id)
    }

    fun removeDelayedCallback(id: Int) {
        delayedCallbackJobMap[id]?.cancel()
        println("UtilityViewModel.removeDelayedCallback() | removed delayed callback with id: $id")
        delayedCallbackJobMap.remove(id)
    }

    /**
     * returns id of the delayed invoke, which can be used to check if the delayed invoke is still waiting
     */
    fun delayCallback(delayMS: Int, callback: () -> Unit): Int {
        println("UtilityViewModel.delayCallback() | delaying callback: $callback by $delayMS ms")
        val id = getNewDelayedCallbackID()
        delayedCallbackJobMap[id] = viewModelScope.launch {
            try {
                delay(delayMS.milliseconds)
                callback()
            } catch (e: Exception) {
                println("UtilityViewModel.delayCallback() | caught exception from callback, e: ${e.message}")
            }
            finally {
                delayedCallbackJobMap.remove(id)
            }
        }

        return id;
    }


    /************************************ snack bar ************************************/
    val snackbarHostState = SnackbarHostState()


    fun sendSnackbarMessage(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = actionLabel != null,
        duration: SnackbarDuration = if (actionLabel == null) SnackbarDuration.Short else SnackbarDuration.Indefinite,
        resultCallback: ((SnackbarResult) -> Unit)? = null
    ) {
        val prevData = snackbarHostState.currentSnackbarData
        if (prevData != null) {
            prevData.dismiss()
            println("UtilityViewModel.sendSnackbarMessage() | dismissed previous message")
        }

        viewModelScope.launch {
            println("UtilityViewModel.sendSnackbarMessage() | message: $message")
            val result = snackbarHostState.showSnackbar(message, actionLabel, withDismissAction, duration)
            println("UtilityViewModel.sendSnackbarMessage() | showSnackbar returned result: $result")
            resultCallback?.invoke(result)
        }
    }

}