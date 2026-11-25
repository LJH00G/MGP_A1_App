package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.ui.state.AccountState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AccountViewModel : ViewModel() {
    private val _state = MutableStateFlow<AccountState>(AccountState.Loading)
    val state: StateFlow<AccountState> = _state
    var account: Account = Account()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = AccountState.Loading
            try {
                _state.value = AccountState.LoggedIn;
                account = AccountAPI.login(username, password);
            } catch (e: Exception) {
                _state.value = AccountState.Failed("connection timeout, please try again later");
            }
        }
    }

    fun test(username: String, password: String)
    {
        account = Account(0, username, password)
    }

}
