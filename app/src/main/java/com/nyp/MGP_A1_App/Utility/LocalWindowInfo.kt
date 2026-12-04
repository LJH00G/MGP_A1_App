package com.nyp.mgp_a1_app.utility

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp

@Composable
fun windowHeight(): Dp {
    return with(LocalDensity.current) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
}
@Composable
fun windowHeight(density: Density): Dp {
    return with(density) {
        LocalWindowInfo.current.containerSize.height.toDp()
    }
}
@Composable
fun windowHeight(density: Density, localWindowInfo: WindowInfo): Dp {
    return with(density) {
        localWindowInfo.containerSize.height.toDp()
    }
}