package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel

class DatabaseViewModel : ViewModel() {
    var accountVM: AccountViewModel = AccountViewModel()
    var navVM: NavigationViewModel = NavigationViewModel()
}
