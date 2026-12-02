package com.nyp.mgp_a1_app

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.MockInit
import com.nyp.mgp_a1_app.runtime_data.RevertType
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.state.Route
import com.nyp.mgp_a1_app.ui.pages.LoginPage
import com.nyp.mgp_a1_app.ui.pages.HomePage
import com.nyp.mgp_a1_app.ui.pages.AccountPage
import com.nyp.mgp_a1_app.ui.pages.CalendarPage
import com.nyp.mgp_a1_app.ui.pages.ProjectPage
import com.nyp.mgp_a1_app.ui.pages.TimeFilter
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.Tab
import com.nyp.mgp_a1_app.ui.pages.ExitAppDialog
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContent {
            ScaffoldingTheme(false) {
                AppScaffold(viewModel<DatabaseViewModel>())
            }
        }
    }
}

@Composable
fun AppScaffold(databaseVM: DatabaseViewModel) {

    if (databaseVM.accountVM.state.collectAsState().value is AccountState.LoggedIn)
        MainScaffold(databaseVM)
    else
        LoginPage(databaseVM = databaseVM)
}

@Composable
fun MainScaffold(databaseVM: DatabaseViewModel) {
    // rememberSaveable, not remember: the selected tab must survive a rotation.
    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
    val context = LocalContext.current
    var showExit by rememberSaveable { mutableStateOf(false) }

    val nav = databaseVM.navVM
    val route = nav.current

    if (MockInit.USE_REVERT_BACK)
        BackHandler(enabled = true) {
            val rbVM = databaseVM.revertBackVM
            when (rbVM.revertType) {
                RevertType.REVERT -> rbVM.revert()
                RevertType.EXIT -> showExit = true
            }
        }
    else
        BackHandler(enabled = nav.canPop) { nav.pop() }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = route.tab == tab,
                        onClick = {
                            val rbVM = databaseVM.revertBackVM
                            val topState = rbVM.top

                            if (topState == null) {
                                rbVM.push(RevertibleState(selectedTab) { prev -> selectedTab = prev })
                                selectedTab = tab
                                return@NavigationBarItem
                            }
                            else if (topState !is Tab) {

                            }


                            rbVM.replaceTop(RevertibleState(selectedTab) { prev -> selectedTab = prev })
                            selectedTab = tab
                        },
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
                Route.Projects -> ProjectPage(databaseVM = databaseVM)
                is Route.Calendar -> CalendarPage(
                    onViewSelected = { nav.push(route.copy(view = it)) },
                    onDateClick = { nav.push(Route.Calendar(TimeFilter.DAY, it.toEpochDay())) },
                    onDateChange = { nav.replaceTop(route.copy(epochDay = it.toEpochDay())) },
                    databaseVM = databaseVM
                )
                Route.Account -> AccountPage(databaseVM = databaseVM)
            }
        }
    }

    if (showExit) {
        ExitAppDialog(
            onDismiss = { showExit = false },
            onConfirmExit = { (context as? Activity)?.finish() }
        )
    }
}

@Preview
@Composable
fun MainActivityPreview() {
    ScaffoldingTheme(dynamicColor = false, false) {
        val dbVM = DatabaseViewModel()
        MainScaffold(dbVM)
    }
}