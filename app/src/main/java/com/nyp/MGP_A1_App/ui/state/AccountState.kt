package com.nyp.mgp_a1_app.ui.state

import com.nyp.mgp_a1_app.runtime_data.Account

sealed interface AccountState {
    object LoggedOut : AccountState
    object Loading : AccountState
    object LoggedIn : AccountState
    data class Failed(val message: String) : AccountState
}
