package com.nyp.mgp_a1_app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark

data class ThemedColor(
    val light: Color,
    val dark: Color
){
    @Composable
    fun color(): Color {
        return if (isSystemInDarkTheme()) dark else light
    }
}