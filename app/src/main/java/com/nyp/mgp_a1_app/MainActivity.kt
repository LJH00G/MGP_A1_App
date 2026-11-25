package com.nyp.mgp_a1_app

import android.accounts.Account
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.annotation.DrawableRes
import androidx.compose.material.icons.materialIcon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.runtime_data.AccountViewModel
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.ui.pages.*
import com.nyp.mgp_a1_app.ui.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

/**
 * The four bottom tabs. An enum keeps the list in one place — add a tab here
 * and the navigation bar updates itself.
 */
enum class Tab(val label: String, @param:DrawableRes val icon: Int) {
    PAGE1("Page 1", R.drawable.ic_home),
    PAGE2("Page 2", R.drawable.ic_email),
    PAGE3("Page 3", R.drawable.ic_list),
    PAGE4("Page 4", R.drawable.ic_star)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScaffoldingTheme(false) {
                AppScaffold(DatabaseViewModel())
            }
        }
    }
}

@Composable
fun AppScaffold(databaseVM: DatabaseViewModel) {

    val accountStats by databaseVM.accountVM.state.collectAsState()

    when (val current = accountStats) {
        is AccountState.LoggedOut -> LoginPage(accountState = current)
        is AccountState.Loading -> LoginPage(accountState = current)
        is AccountState.LoggedIn -> MainScaffold(databaseVM)
        is AccountState.Failed -> LoginPage(accountState = current)
    }
}

@Composable
fun MainScaffold(databaseVM: DatabaseViewModel) {
    // rememberSaveable, not remember: the selected tab must survive a rotation.
    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = {
                            // Icon() tints the image with the theme colour,
                            // which is what gives you selected / unselected
                            // states for free. Use Image() instead if you
                            // want the picture's own colours.
                            Icon(
                                painter = painterResource(tab.icon),
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) }
                        // unfinished work
//                        colors = NavigationBarItemColors(
//                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
//                            selectedTextColor = MaterialTheme.colorScheme.onPrimary,
//                            selectedIndicatorColor = MaterialTheme.colorScheme.primary,
//
//                        )
                    )
                }
            }
        }
    ) { padding ->
        // Use the padding Scaffold gives you, or your content hides behind
        // the navigation bar.
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                Tab.PAGE1 -> HomePage()
                Tab.PAGE2 -> ProjectPage()
                Tab.PAGE3 -> CalendarPage()
                Tab.PAGE4 -> AccountPage()
            }
        }
    }
}

@Preview
@Composable
fun MainActivityPreview() {
    ScaffoldingTheme(dynamicColor = false, false) {
        MainScaffold(DatabaseViewModel())
    }
}