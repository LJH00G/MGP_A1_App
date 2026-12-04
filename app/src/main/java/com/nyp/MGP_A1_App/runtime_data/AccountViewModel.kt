package com.nyp.mgp_a1_app.runtime_data

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.state.AccountState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AccountViewModel(
    private var dbVM: DatabaseViewModel
) : ViewModel() {
    private val _state = mutableStateOf<AccountState>(AccountState.LoggedOut)
    val state get() = _state.value

    var account = Account()
        private set

    fun login(username: String, password: String) {

        if (_state == AccountState.Loading)
            return
        _state.value = AccountState.Loading

        viewModelScope.launch {

            val result = AccountAPI.login(username, password);
            if (result.value != null) {
                if (result.value.username == username && result.value.password == password) {
                    account = result.value
                    _state.value = AccountState.LoggedIn

                    dbVM.projectVM.trySyncAllProjects()
                    return@launch
                }

                _state.value = AccountState.Failed("username or password is incorrect, please try again");
            }
            else {
                _state.value = AccountState.Failed(result.errorMessage);
            }
        }
    }

    fun logout() {
        _state.value = AccountState.LoggedOut
        account = Account()
    }


    fun mock_loginCustom(accountState: AccountState) {
        println("AccountViewModel.mock_loginCustom() | called with $accountState")
        _state.value = accountState;
        if (accountState == AccountState.LoggedIn)
            account = Account(1u, "qwerty", "qwerty@email.com", "qwerty123NYP")
        dbVM.projectVM.mock_EnableAll()
    }


}
