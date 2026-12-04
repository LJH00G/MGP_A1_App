package com.nyp.mgp_a1_app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF0B5867),
    onPrimary = Color(0xFF7EFAFF),

    secondary = Color(0xFF0A2A42),
    onSecondary = Color(0xFF85CAFF),

    tertiary = Color(0xFF3F4660),
    onTertiary = Color(0xFF435BAD),

    background = Color(0xFF1A1C21),
    onBackground = Color(0xFF607575),

    surface = Color(0xFF1D242A),
    onSurface = Color(0xFF546B75),

    surfaceVariant = Color(0xFF293134),
    onSurfaceVariant = Color(0xFF718891),

    error = Color(0xFF481616),
    onError = Color(0xFFFF0000)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF7EFAFF),
    onPrimary = Color(0xFF084148),

    secondary = Color(0xFF57B5FF),
    onSecondary = Color(0xFF072B44),

    tertiary = Color(0xFF657698),
    onTertiary = Color(0xFF273565),

    background = Color(0xFFE0FFFD),
    onBackground = Color(0xFF0D4F5D),

    surface = Color(0xFFABECFF),
    onSurface = Color(0xFF175E81),

    surfaceVariant = Color(0xFFC9ECFF),
    onSurfaceVariant = Color(0xFF2E729B),

    error = Color(0xFFFFB0C7),
    onError = Color(0xFFFF0000)
)


data class CustomColorScheme (
    val loading: Color,
    val onLoading: Color,
    val checked: Color,
    val pinned: Color
)

val darkCustomColorScheme = CustomColorScheme(
    loading = Color(0x0D6BC8FF),
    onLoading = Color(0x8074C1FF),
    checked = Color(0xFF92FFB5),
    pinned = Color(0xFFFFEE9C)
)

val lightCustomColorScheme = CustomColorScheme(
    loading = Color(0x1400BEFF),
    onLoading = Color(0x800079FF),
    checked = Color(0xFF2CC969),
    pinned = Color(0xFFC9C12C)
)

data object CustomTheme {

    var colorScheme = lightCustomColorScheme
        private set

    var isDarkTheme = false
        private set

    @Composable
    fun Init(darkTheme: Boolean = isSystemInDarkTheme()) {
        colorScheme = if (darkTheme) darkCustomColorScheme else lightCustomColorScheme
        isDarkTheme = darkTheme
    }
}


@Composable
fun ScaffoldingTheme(
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CustomTheme.Init(darkTheme)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}