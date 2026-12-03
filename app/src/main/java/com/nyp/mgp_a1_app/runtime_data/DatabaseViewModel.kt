package com.nyp.mgp_a1_app.runtime_data

import androidx.lifecycle.ViewModel

class DatabaseViewModel : ViewModel() {
    val accountVM = AccountViewModel()
    val projectVM = ProjectViewModel()
    val directoryVM = DirectoryViewModel()
    val settingsVM = SettingsViewModel()
    val utilityVM = UtilityViewModel()
}
