package com.nyp.mgp_a1_app.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.nyp.mgp_a1_app.R
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


@Composable
fun ButtonIcon(
    onClick: () -> Unit,
    @DrawableRes iconID: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick,
        modifier,
        colors = ButtonColors(
            containerColor,
            contentColor,
            containerColor,
            contentColor
        ),
        contentPadding = PaddingValues()
    ) {
        Icon(
            painterResource(iconID),
            null
        )
    }
}

@Preview
@Composable
fun MainScaffoldPreview() {
    val dbVM = DatabaseViewModel()

    ScaffoldingTheme(false, dbVM.settingsVM.isDarkTheme()) {
        ButtonIcon({}, R.drawable.ic_plus)
    }
}
