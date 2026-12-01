package com.nyp.mgp_a1_app

import android.accounts.Account
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.materialIcon
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.runtime_data.AccountViewModel
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Route
import com.nyp.mgp_a1_app.ui.pages.LoginPage
import com.nyp.mgp_a1_app.ui.pages.HomePage
import com.nyp.mgp_a1_app.ui.pages.AccountPage
import com.nyp.mgp_a1_app.ui.pages.CalendarPage
import com.nyp.mgp_a1_app.ui.pages.ProjectPage
import com.nyp.mgp_a1_app.ui.pages.TimeFilter
import com.nyp.mgp_a1_app.ui.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import java.time.LocalDate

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

fun Tab.root(): Route = when (this) {
    Tab.PAGE1 -> Route.Home
    Tab.PAGE2 -> Route.Projects
    Tab.PAGE3 -> Route.Calendar()
    Tab.PAGE4 -> Route.Account
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ScaffoldingTheme(false) {
                AppScaffold(viewModel<DatabaseViewModel>())
            }
        }
    }
}

@Composable
fun AppScaffold(databaseVM: DatabaseViewModel) {

    val accountState by databaseVM.accountVM.state.collectAsState()

    if (accountState is AccountState.LoggedIn)
        MainScaffold(databaseVM)
    else
        LoginPage(accountVM = databaseVM.accountVM)
}

@Composable
fun MainScaffold(databaseVM: DatabaseViewModel) {
    // rememberSaveable, not remember: the selected tab must survive a rotation.
    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }

    val nav = databaseVM.navVM
    val route = nav.current

    BackHandler(enabled = nav.canPop) {
        nav.pop()
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = route.tab == tab,
                        onClick = { nav.switchTab(tab) },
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
                        label = { Text(tab.label) },
                        colors = NavigationBarItemColors(
                            selectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedIndicatorColor = MaterialTheme.colorScheme.surfaceVariant,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledIconColor = MaterialTheme.colorScheme.onBackground,
                            disabledTextColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                }
            }
        }
    ) { padding ->
        // Use the padding Scaffold gives you, or your content hides behind
        // the navigation bar.
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (route) {
                Route.Home -> HomePage(databaseVM = databaseVM)
                Route.Projects -> ProjectPage()
                is Route.Calendar -> CalendarPage(
                    view = route.view,
                    date = LocalDate.ofEpochDay(route.epochDay),
                    OnViewSelected = { nav.push(route.copy(view = it)) },
                    OnDateClick = { nav.push(Route.Calendar(TimeFilter.DAY, it.toEpochDay())) },
                    OnDateChange = { nav.replaceTop(route.copy(epochDay = it.toEpochDay())) },
                    databaseVM = databaseVM
                )
                Route.Account -> AccountPage()
            }
        }
    }
}

@Preview
@Composable
fun MainActivityPreview() {
    ScaffoldingTheme(dynamicColor = false, true) {
        MainScaffold(viewModel<DatabaseViewModel>())
    }
}