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

    background = Color(0xFF212A2F),
    onBackground = Color(0xFF144A59),

    surface = Color(0xFF3C5760),
    onSurface = Color(0xFF0D272D),

    surfaceVariant = Color(0xFF4C625A),
    onSurfaceVariant = Color(0xFF0B2624)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4DDCFF),
    onPrimary = Color(0xFF06353A),

    secondary = Color(0xFF57B5FF),
    onSecondary = Color(0xFF072B44),

    tertiary = Color(0xFF657698),
    onTertiary = Color(0xFF273565),

    background = Color(0xFFD7FDFF),
    onBackground = Color(0xFF08343F),

    surface = Color(0xFFA5E1FC),
    onSurface = Color(0xFF175E81),

    surfaceVariant = Color(0xFFA4EFD6),
    onSurfaceVariant = Color(0xFF0C5049)
)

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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}