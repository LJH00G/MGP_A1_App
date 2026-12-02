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
import com.nyp.mgp_a1_app.ui.pages.PopupExitApp
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import java.time.LocalDate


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

    if (databaseVM.accountVM.state.collectAsState().value is AccountState.LoggedIn)
        MainScaffold(databaseVM)
    else
        LoginPage(accountVM = databaseVM.accountVM)
}

@Composable
fun MainScaffold(databaseVM: DatabaseViewModel) {
    // rememberSaveable, not remember: the selected tab must survive a rotation.
    // var selectedTab by rememberSaveable { mutableStateOf(Tab.PAGE1) }
    var showExitPopup by remember { mutableStateOf(false) }

    val nav = databaseVM.navVM
    val route = nav.current

    if (MockInit.USE_REVERT_BACK)
        BackHandler(enabled = true) {
            val rbVM = databaseVM.revertBackVM
            when (rbVM.revertType) {
                RevertType.REVERT -> rbVM.revert()
                RevertType.EXIT -> showExitPopup = true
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
                            if (MockInit.USE_REVERT_BACK) {
                                val rbVM = databaseVM.revertBackVM

                                if (rbVM.top == null) {
                                    rbVM.push(RevertibleState(route.tab) { prev -> nav.pop() })
                                    nav.switchTab(tab)
                                    return@NavigationBarItem
                                }

                                rbVM.replaceTop(RevertibleState(route.tab) { prev -> nav.pop() })
                                nav.switchTab(tab)
                            }
                            else
                                nav.switchTab(tab)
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
                    view = route.view,
                    date = LocalDate.ofEpochDay(route.epochDay),
                    onViewSelected = { nav.push(route.copy(view = it)) },
                    onDateClick = { nav.push(Route.Calendar(TimeFilter.DAY, it.toEpochDay())) },
                    onDateChange = { nav.replaceTop(route.copy(epochDay = it.toEpochDay())) },
                    databaseVM = databaseVM
                )
                Route.Account -> AccountPage(databaseVM = databaseVM)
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