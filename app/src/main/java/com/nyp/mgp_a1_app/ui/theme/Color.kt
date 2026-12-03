package com.nyp.mgp_a1_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nyp.mgp_a1_app.state.ThemeMode

data class ThemedColor(
    val light: Color,
    val dark: Color
){
    val color: Color @Composable get() = if (isSystemInDarkTheme()) dark else light
    @Composable fun getColor(theme: ThemeMode) : Color {
        return when (theme) {
            ThemeMode.LIGHT -> light
            ThemeMode.DARK -> dark
            ThemeMode.SYSTEM -> if (isSystemInDarkTheme()) dark else light
        }
    }
}