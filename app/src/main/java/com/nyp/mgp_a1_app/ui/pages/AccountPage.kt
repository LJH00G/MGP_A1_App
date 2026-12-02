package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


@Composable
fun AccountPage(modifier: Modifier = Modifier, databaseVM: DatabaseViewModel)
{

    Column (
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    )
    {
        Column(
            modifier.fillMaxWidth().padding(20.dp)
        ) {
            Text(
                databaseVM.accountVM.account.username,
                color = MaterialTheme.colorScheme.onSecondary,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                databaseVM.accountVM.account.email,
                color = MaterialTheme.colorScheme.onSecondary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Light
            )
        }

        Box(
            modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.onPrimary)
        )

    }
}

@Preview
@Composable
fun AccountPagePreview() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseVM = DatabaseViewModel()
        databaseVM.accountVM.login_mockCustom(AccountState.LoggedIn)
        AccountPage(databaseVM = databaseVM)
    }
}