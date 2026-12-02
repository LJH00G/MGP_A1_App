package com.nyp.mgp_a1_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import com.nyp.mgp_a1_app.ui.pages.PopupExitApp
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    var selectedTab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var showExitPopup by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        val rbVM = databaseVM.directoryVM
        when (rbVM.revertType) {
            RevertType.REVERT -> rbVM.revert()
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
                            val dVM = databaseVM.directoryVM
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

    AnimatedVisibility(
        visible = showExitPopup,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .pointerInput(Unit) { detectTapGestures {} } )
    }

    if (showExitPopup) PopupExitApp(onValueChange = { showExitPopup = false } )
}

@Preview
@Composable
fun MainActivityPreview() {
    ScaffoldingTheme(dynamicColor = false, false) {
        val dbVM = DatabaseViewModel()
        MainScaffold(dbVM)
    }
}