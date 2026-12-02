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
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.runtime_data.RevertType
import com.nyp.mgp_a1_app.ui.pages.LoginPage
import com.nyp.mgp_a1_app.ui.pages.HomePage
import com.nyp.mgp_a1_app.ui.pages.AccountPage
import com.nyp.mgp_a1_app.ui.pages.CalendarPage
import com.nyp.mgp_a1_app.ui.pages.ProjectPage
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.Tab
import com.nyp.mgp_a1_app.ui.pages.ExitAppDialog
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContent {
            val dbVM = DatabaseViewModel()
            dbVM.accountVM.login_mockCustom(AccountState.LoggedIn)
            println("app started")
            ScaffoldingTheme(false) {
                AppScaffold(dbVM)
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

    println("compose MainScaffold")

    // rememberSaveable, not remember: the selected tab must survive a rotation.
    var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
    val context = LocalContext.current
    var showExit by rememberSaveable { mutableStateOf(false) }

    val dVM = databaseVM.directoryVM
    var selectedTab by dVM.states.mainTab

    BackHandler(enabled = true) {
        when (dVM.revertType) {
            RevertType.REVERT -> dVM.revert()
            RevertType.EXIT -> showExitPopup = true
        }
    }

    databaseVM.directoryVM.trySetDefaultDirectoryState(RevertibleState(selectedTab) { state -> selectedTab = state })

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                Tab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = {
                            println("selectedTab: $selectedTab, setting it as $tab")

                            selectedTab = tab
                            dVM.push(RevertibleState(selectedTab) { prev -> selectedTab = prev })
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
            when (selectedTab) {
                Tab.HOME -> HomePage(databaseVM = databaseVM)
                Tab.PROJECTS -> ProjectPage(databaseVM = databaseVM)
                Tab.CALENDAR -> CalendarPage(databaseVM = databaseVM)
                Tab.ACCOUNT -> AccountPage(databaseVM = databaseVM)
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