package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.ui.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

@Composable
fun LoginPage(modifier: Modifier = Modifier, accountState: AccountState) {
    Column(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Login",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier.size(20.dp))
        Text(
            "Username",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge)
        Spacer(modifier.size(10.dp))

        ElevatedCard(
            modifier
                .size(width = 260.dp, height = 40.dp),
            colors = CardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                disabledContentColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 8.dp)) {
            Column(
                modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "input username",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }

        Spacer(modifier.size(15.dp))
        Text(
            "Password",
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleLarge)
        Spacer(modifier.size(10.dp))

        ElevatedCard(
            modifier
                .size(width = 260.dp, height = 40.dp),
            colors = CardColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,
                disabledContentColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 8.dp)) {
            Column(
                modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "input password",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}


@Preview
@Composable
fun LoginPagePreview() {
    ScaffoldingTheme(false, darkTheme = false) {
        LoginPage(accountState = AccountState.LoggedOut)
    }
}