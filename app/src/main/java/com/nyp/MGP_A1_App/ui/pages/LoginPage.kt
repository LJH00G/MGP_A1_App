package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

@Composable
fun LoginPage(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(24.dp)
    ) {

    }
}


@Preview
@Composable
fun LoginPagePreview() {
    ScaffoldingTheme {
        LoginPage()
    }
}