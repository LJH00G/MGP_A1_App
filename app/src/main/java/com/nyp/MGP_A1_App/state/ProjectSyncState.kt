package com.nyp.mgp_a1_app.state

sealed interface ProjectSyncState {
    object Unsynced : ProjectSyncState
    object Loading : ProjectSyncState
    object Synced : ProjectSyncState
    data class Failed(val message: String) : ProjectSyncState
}