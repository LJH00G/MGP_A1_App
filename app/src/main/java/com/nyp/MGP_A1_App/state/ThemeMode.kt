package com.nyp.mgp_a1_app.state

import androidx.annotation.DrawableRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.nyp.mgp_a1_app.R

enum class ThemeMode(@param:DrawableRes val icon: Int) {
    LIGHT(R.drawable.ic_sun),
    DARK(R.drawable.ic_moon),
    SYSTEM(R.drawable.ic_settings);

    @Composable
    fun isDarkTheme(): Boolean {
        return when (this) {
            LIGHT -> false
            DARK -> true
            SYSTEM -> isSystemInDarkTheme()
        }
    }
}