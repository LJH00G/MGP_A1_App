package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nyp.mgp_a1_app.ui.state.AccountState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DatabaseViewModel : ViewModel() {

    var accountVM: AccountViewModel = AccountViewModel()

}
