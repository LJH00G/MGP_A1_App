package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.state.ThemeMode
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


@Composable
fun AccountPage(modifier: Modifier = Modifier, databaseVM: DatabaseViewModel)
{
    val pVM = databaseVM.projectVM
    val projectList by pVM.projectList.collectAsState()
    val syncingProjects by pVM.syncingProjects.collectAsState()
    val sortedTaskList by pVM.sortedTaskList.collectAsState()
    val sortedTaskListIsAvailable by pVM.sortedTaskListIsAvailable.collectAsState()

    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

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
                Spacer(modifier.size(5.dp))
                if (sortedTaskListIsAvailable) {
                    BulletedItem(modifier, "Total Tasks: ${sortedTaskList.count()}")
                    Spacer(modifier.size(10.dp))
                    BulletedItem(modifier, "Total Tasks Completed: ${sortedTaskList.count { it.task.done }}")
                } else {
                    LoadingBullet(modifier, angle)
                    Spacer(modifier.size(10.dp))
                    LoadingBullet(modifier, angle)
                }
                HorizontalDivider(modifier.padding(top = 10.dp, bottom = 10.dp))
            }

            item {
                Text(
                    text = "Projects",
                    color = MaterialTheme.colorScheme.onSecondary,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier.size(7.dp))
                if (syncingProjects) {
                    LoadingBullet(modifier, angle)
                    Spacer(modifier.size(10.dp))
                    LoadingBullet(modifier, angle)
                    Spacer(modifier.size(10.dp))
                    LoadingBullet(modifier, angle)
                }
                else  {
                    BulletedItem(modifier, "Total Projects: ${projectList.count()}")
                    Spacer(modifier.size(10.dp))
                    BulletedItem(modifier, "Total Projects Completed: ${projectList.count { it.done }}")
                    Spacer(modifier.size(10.dp))
                    BulletedItem(modifier, "Total Projects Pinned: ${projectList.count { it.pinned }}")
                }
                HorizontalDivider(modifier.padding(top = 10.dp, bottom = 10.dp))
            }

            item {
                ElevatedButton(
                    onClick = {
                        // Needs to be wired to work
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError)) {
                    Text(
                        text = "Logout",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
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
    Row(modifier.fillMaxWidth()) {
        Text("•", modifier.padding(end = 8.dp), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondary)
        Text(text, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondary)
    }
}

@Composable
fun LoadingBullet(modifier: Modifier = Modifier, angle: Float) {
    Row(modifier.fillMaxWidth()) {
        Text("•", modifier.padding(top = 15.dp, end = 8.dp), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSecondary)
        Box(
            modifier
                .fillMaxWidth()
                .heightIn(min = 40.dp)
                .clip(
                    RoundedCornerShape(15.dp)
                )
                .background(
                    MaterialTheme.colorScheme.surface
                )
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_loading),
                "loading",
                modifier.rotate(angle),
                tint = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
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