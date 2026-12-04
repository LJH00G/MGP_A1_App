package com.nyp.mgp_a1_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.nyp.mgp_a1_app.state.ThemeMode

data class ThemedColor(
    val light: Color,
    val dark: Color
) {
    val color: Color get() = if (CustomTheme.isDarkTheme) dark else light
}

