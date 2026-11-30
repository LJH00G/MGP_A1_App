package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.ui.state.AccountState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AccountViewModel : ViewModel() {
    private val _state = MutableStateFlow<AccountState>(AccountState.LoggedOut)
    val state: StateFlow<AccountState> = _state
    var account: Account = Account()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = AccountState.Loading

            val result = AccountAPI.login(username, password);
            if (result.value != null) {
                account = result.value
                _state.value = AccountState.LoggedIn;
            }
            else {
                _state.value = AccountState.Failed(result.errorMessage);
            }
        }
    }

    fun logout() {
        _state.value = AccountState.LoggedOut
    }

    fun login_mockCustom(accountState: AccountState) {
        _state.value = accountState;
        if (accountState == AccountState.LoggedIn)
            account = Account(0, "qwerty", "qwerty@email.com", "qwerty123NYP")
    }


}
