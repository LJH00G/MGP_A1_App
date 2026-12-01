package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.state.AccountState
import kotlinx.coroutines.launch

class AccountViewModel : ViewModel() {
    var state: AccountState = AccountState.LoggedOut
        private set
    var account = Account()
        private set

    fun login(username: String, password: String) {
        viewModelScope.launch {
            state = AccountState.Loading

            val result = AccountAPI.login(username, password);
            if (result.value != null) {
                account = result.value
                state = AccountState.LoggedIn;
            }
            else {
                state = AccountState.Failed(result.errorMessage);
            }
        }
    }

    fun logout() {
        state = AccountState.LoggedOut
        account = Account()
    }

    fun login_mockCustom(accountState: AccountState) {
        state = accountState;
        if (accountState == AccountState.LoggedIn)
            account = Account(1u, "qwerty", "qwerty@email.com", "qwerty123NYP")
    }


}
