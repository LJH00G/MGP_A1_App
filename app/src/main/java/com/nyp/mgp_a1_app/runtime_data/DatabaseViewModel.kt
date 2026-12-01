package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel

class DatabaseViewModel : ViewModel() {
    val accountVM = AccountViewModel()
    val projectVM = ProjectViewModel()
    val navVM = NavigationViewModel()
    val revertBackVM = RevertBackViewModel()
}
