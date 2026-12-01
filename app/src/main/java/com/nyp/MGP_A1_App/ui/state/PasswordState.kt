package com.nyp.mgp_a1_app.ui.state

import androidx.annotation.DrawableRes
import com.nyp.mgp_a1_app.R

enum class PasswordState(val label: String, @param:DrawableRes val icon: Int) {
    VISIBLE("Visible", R.drawable.ic_visible),
    NOT_VISIBLE("Not Visible", R.drawable.ic_not_visible)
}

fun cyclePasswordState(passwordState: PasswordState): PasswordState{
    return if (passwordState == PasswordState.VISIBLE) PasswordState.NOT_VISIBLE else PasswordState.VISIBLE;
}