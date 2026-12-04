package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel

class DatabaseViewModel : ViewModel() {
    val accountVM = AccountViewModel(this)
    val projectVM = ProjectViewModel(this)
    val directoryVM = DirectoryViewModel(this)
    val settingsVM = SettingsViewModel(this)
    val utilityVM = UtilityViewModel(this)
}
