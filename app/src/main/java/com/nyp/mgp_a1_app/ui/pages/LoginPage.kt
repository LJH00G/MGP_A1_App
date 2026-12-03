package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.AccountViewModel
import com.nyp.mgp_a1_app.state.AccountState
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.state.cyclePasswordState
import com.nyp.mgp_a1_app.state.PasswordState

@Composable
fun LoginPage(databaseVM: DatabaseViewModel, modifier: Modifier = Modifier) {

    println("compose LoginPage")

    var usernameFieldInput by rememberSaveable { mutableStateOf("") }
    var passwordFieldInput by rememberSaveable { mutableStateOf("") }
    var passwordState by remember { mutableStateOf(PasswordState.NOT_VISIBLE) }
    val accountState = databaseVM.accountVM.state.collectAsState().value

    if (databaseVM.directoryVM.topIndex != -1)
        databaseVM.directoryVM.clearDirectories()

    Column(
        modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Login",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold)
        Spacer(modifier.size(20.dp))
        Text(
            "Username",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge)
        Spacer(modifier.size(10.dp))

        ElevatedCard(
            modifier.size(width = 260.dp, height = 60.dp),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 8.dp)
        ) {
            Column(
                modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                OutlinedTextField(
                    value = usernameFieldInput,
                    onValueChange = { usernameFieldInput = it },
                    placeholder = {
                        Text(
                            "Enter You Username Here",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                        errorBorderColor = MaterialTheme.colorScheme.surface,
                        disabledBorderColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        }

        Spacer(modifier.size(15.dp))
        Text(
            "Password",
            color = MaterialTheme.colorScheme.onBackground,
            style = MaterialTheme.typography.titleLarge)
        Spacer(modifier.size(10.dp))

        ElevatedCard(
            modifier.size(width = 260.dp, height = 60.dp),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 8.dp)
        ) {
            Column(
                modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                OutlinedTextField(
                    value = passwordFieldInput,
                    onValueChange = { passwordFieldInput = it },
                    placeholder = {
                        Text(
                            "Enter You Password Here",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    trailingIcon = {
                        Icon(
                            painterResource(passwordState.icon),
                            passwordState.label,
                            modifier.clickable { passwordState = cyclePasswordState(passwordState) }
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                        errorBorderColor = MaterialTheme.colorScheme.surface,
                        disabledBorderColor = MaterialTheme.colorScheme.surface
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    visualTransformation = if (passwordState == PasswordState.NOT_VISIBLE) PasswordVisualTransformation() else VisualTransformation.None
                )
            }
        }

        Spacer(modifier.size(60.dp))

        val btnWidth by animateDpAsState(targetValue = if (accountState != AccountState.Loading) 120.dp else 60.dp)
        Button(
            {
                passwordState = PasswordState.NOT_VISIBLE
                if (accountState != AccountState.Loading)
                    databaseVM.accountVM.login(usernameFieldInput, passwordFieldInput, databaseVM.projectVM)
            },
            modifier.size(btnWidth, 60.dp),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 6.dp,
                hoveredElevation = 8.dp,
                pressedElevation = 0.dp
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {

            if (accountState != AccountState.Loading) {
                Text(
                    "Login",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            else {
                val infiniteTransition = rememberInfiniteTransition()
                val angle by infiniteTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = -360f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    )
                )

                Icon(
                    painterResource(R.drawable.ic_loading),
                    "loading",
                    modifier.rotate(angle)
                )
            }
        }

        val failSizeMult by animateFloatAsState(targetValue = if (accountState is AccountState.Failed) 1f else 0f)

        Spacer(modifier.size(0.dp, 60.dp))

        ElevatedCard(
            modifier.size(width = 260.dp, height = 60.dp * failSizeMult),
            elevation = CardDefaults.elevatedCardElevation(
                defaultElevation = 8.dp)
        ) {
            Column(
                modifier.fillMaxSize().background(MaterialTheme.colorScheme.error).padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    (accountState as? AccountState.Failed)?.message ?: "",
                    color = MaterialTheme.colorScheme.onError,
                    style = MaterialTheme.typography.bodyMedium,
                    overflow = TextOverflow.MiddleEllipsis
                )
            }
        }
    }
}

@Preview
@Composable
fun LoginPagePreview() {
    ScaffoldingTheme(false, darkTheme = true) {
        val databaseVM = DatabaseViewModel()
        databaseVM.accountVM.mock_loginCustom(AccountState.LoggedIn)
        LoginPage(databaseVM = databaseVM)
    }
}