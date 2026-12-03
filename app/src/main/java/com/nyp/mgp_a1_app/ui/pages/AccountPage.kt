package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.ThemeMode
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
        AccountPageHeader(modifier, databaseVM)
        HorizontalDivider()

        LazyColumn(modifier.fillMaxSize().padding(24.dp)) {
            item {
                Text(
                    text = "Tasks",
                    color = MaterialTheme.colorScheme.onSecondary,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

    }
}

@Composable
fun AccountPageHeader(modifier: Modifier = Modifier, databaseVM: DatabaseViewModel) {
    val selectedMode = databaseVM.settingsVM.themeMode.collectAsStateWithLifecycle().value
    Row(modifier.fillMaxWidth()) {
        Column(
            modifier
                .fillMaxWidth()
                .padding(20.dp)
                .weight(2f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                databaseVM.accountVM.account.username,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                databaseVM.accountVM.account.email,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Light
            )
        }

        Spacer(modifier.weight(0.1f))

        SecondaryTabRow(
            selectedTabIndex = selectedMode.ordinal,
            modifier = Modifier
                .weight(1f)
                .padding(top = 24.dp)
                .clip(RoundedCornerShape(15.dp))
                .border(
                    border = BorderStroke(
                        2.dp,
                        MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(15.dp)),
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            indicator = {},
            divider = {} ) {
            ThemeMode.entries.forEach {
                    item -> val selected = selectedMode == item
                val background by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                    animationSpec = tween(200),
                    label = "tabBackground"
                )

                val iconTint by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "tabIcon"
                )

                Tab(
                    selected = selected,
                    onClick = {
                        databaseVM.settingsVM.setThemeMode(item)
                    },
                    modifier = Modifier
                        .clip(RoundedCornerShape(15.dp))
                        .background(background),
                    icon = {
                        Icon(
                            painter = painterResource(item.icon),
                            contentDescription = "",
                            tint = iconTint)
                    }
                )
            }
        }
    }
}

@Composable
fun BulletedItem(modifier: Modifier = Modifier, text: String = "") {

}

@Preview
@Composable
fun AccountPagePreview() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseVM = DatabaseViewModel()
        databaseVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseVM.projectVM.mock_EnableAll()
        AccountPage(databaseVM = databaseVM)
    }
}

@Preview
@Composable
fun AccountPagePreview_loading() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseVM = DatabaseViewModel()
        databaseVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        databaseVM.projectVM.mock_DisableAll()
        AccountPage(databaseVM = databaseVM)
    }
}