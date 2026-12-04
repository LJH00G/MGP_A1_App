package com.nyp.mgp_a1_app.state

enum class ProjectSyncState {
    UNSYNCED,
    UPLOADING,
    DOWNLOADING,
    SYNCED;

    fun toUIState(): UIProjectSyncState {
        return when (this) {
            UNSYNCED -> UIProjectSyncState.Unsynced
            UPLOADING -> UIProjectSyncState.Loading
            DOWNLOADING -> UIProjectSyncState.Loading
            SYNCED -> UIProjectSyncState.Synced
        }
    }

    fun isLoading(): Boolean {
        return when (this) {
            UPLOADING -> true
            DOWNLOADING -> true
            else -> false
        }
    }


}

sealed interface UIProjectSyncState {
    object Unsynced : UIProjectSyncState
    object Loading : UIProjectSyncState
    object Synced : UIProjectSyncState
    data class Failed(val message: String) : UIProjectSyncState
}