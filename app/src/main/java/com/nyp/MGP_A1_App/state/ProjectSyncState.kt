package com.nyp.mgp_a1_app.state

enum class ProjectSyncState {
    UNSYNCED,
    LOADING,
    SYNCED;

    fun toUIState(): UIProjectSyncState {
        return when (this) {
            UNSYNCED -> UIProjectSyncState.Unsynced
            LOADING -> UIProjectSyncState.Loading
            SYNCED -> UIProjectSyncState.Synced
        }
    }
}

sealed interface UIProjectSyncState {
    object Unsynced : UIProjectSyncState
    object Loading : UIProjectSyncState
    object Synced : UIProjectSyncState
    data class Failed(val message: String) : UIProjectSyncState
}