package com.nyp.mgp_a1_app.state

import androidx.annotation.DrawableRes
import com.nyp.mgp_a1_app.R

enum class ThemeMode(@param:DrawableRes val id: Int) {
    LIGHT(R.drawable.ic_sun),
    DARK(R.drawable.ic_moon),
    SYSTEM(R.drawable.ic_settings)
}