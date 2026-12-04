package com.nyp.mgp_a1_app

import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.runtime_data.Debug
import com.nyp.mgp_a1_app.runtime_data.RevertibleState
import com.nyp.mgp_a1_app.runtime_data.RevertType
import com.nyp.mgp_a1_app.ui.pages.LoginPage
import com.nyp.mgp_a1_app.ui.pages.HomePage
import com.nyp.mgp_a1_app.ui.pages.AccountPage
import com.nyp.mgp_a1_app.ui.pages.CalendarPage
import com.nyp.mgp_a1_app.ui.pages.ProjectPage
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.Tab
import com.nyp.mgp_a1_app.ui.floating_overlay.DebugUI
import com.nyp.mgp_a1_app.ui.floating_overlay.ExitAppDialog
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

class MainActivity : ComponentActivity() {
    private val dbVM: DatabaseViewModel by viewModels()

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

        // Aizzul's note: I put this here so that it only runs once every app launch
        if (savedInstanceState == null) {
            if (Debug.ENABLED) {
                println("MainActivity() | debug enabled")
                dbVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
            }
            println("MainActivity() | app started, account state: ${dbVM.accountVM.state}")
        }

        setContent {

            ScaffoldingTheme(
                false,
                dbVM.settingsVM.isDarkTheme()
            ) {
                AppScaffold(dbVM)
            }
        }
    }
}

@Composable
fun AppScaffold(databaseVM: DatabaseViewModel) {

    println("AppScaffold() | account state: ${databaseVM.accountVM.state}")
    if (databaseVM.accountVM.state is AccountState.LoggedIn)
        MainScaffold(databaseVM)
    else
        LoginPage(databaseVM)
}

@Composable
fun MainScaffold(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier) {

    println("compose MainScaffold")

    val context = LocalContext.current
    var showExit by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val dVM = databaseVM.directoryVM
    var selectedTab by dVM.states.mainTab

    val uVM = databaseVM.utilityVM
    val revertType = dVM.revertType
    BackHandler(enabled = revertType != RevertType.DEFAULT) {
        when (revertType) {
            RevertType.REVERT -> dVM.revert()
            RevertType.EXIT -> showExit = true
            RevertType.DEFAULT -> {}
        }
    }

    databaseVM.directoryVM.trySetDefaultDirectoryState(RevertibleState(selectedTab) { state -> selectedTab = state })

    Scaffold(
        modifier,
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
        },
        snackbarHost = {
            SnackbarHost(uVM.snackbarHostState) { data ->
                Snackbar(
                    data,
                    Modifier,
                    true,
                    RoundedCornerShape(10.dp),
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.onTertiary,
                    MaterialTheme.colorScheme.secondary,
                    MaterialTheme.colorScheme.onSecondary,
                    MaterialTheme.colorScheme.onSurface
                )
            }
        }
    ) { padding ->
        // Use the padding Scaffold gives you, or your content hides behind
        // the navigation bar.
        Box(Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                Tab.HOME -> HomePage(databaseVM)
                Tab.PROJECTS -> ProjectPage(databaseVM)
                Tab.CALENDAR -> CalendarPage(databaseVM)
                Tab.ACCOUNT -> AccountPage(databaseVM)
            }
        }
    }



    if (showExit) {
        ExitAppDialog(
            onDismiss = { showExit = false },
            onConfirmExit = { (context as? Activity)?.finish() }
        )
    }

    // debug floating ui
    if (Debug.ENABLED)
        DebugUI(databaseVM)
}

@Preview
@Composable
fun MainScaffoldPreview() {
    val dbVM = DatabaseViewModel()

    ScaffoldingTheme(false, dbVM.settingsVM.isDarkTheme()) {
        dbVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        dbVM.projectVM.mock_DisableAll()
        dbVM.directoryVM.states.mainTab.value = Tab.HOME
        MainScaffold(dbVM)
    }
}
