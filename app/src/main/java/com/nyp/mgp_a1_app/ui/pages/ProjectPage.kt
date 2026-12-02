package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


/**
 * display all projects
 */
@Composable
fun ProjectPage(modifier: Modifier = Modifier, databaseVM: DatabaseViewModel)
{

}

@Preview
@Composable
fun ProjectPagePreview() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseViewModel = DatabaseViewModel()
        databaseViewModel.accountVM.login_mockCustom(AccountState.LoggedIn)
        ProjectPage(databaseVM = databaseViewModel)
    }
}