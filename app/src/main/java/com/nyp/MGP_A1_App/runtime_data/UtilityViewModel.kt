package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class UtilityViewModel : ViewModel() {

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

}