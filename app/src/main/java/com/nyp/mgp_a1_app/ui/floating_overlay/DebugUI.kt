package com.nyp.mgp_a1_app.ui.floating_overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyp.mgp_a1_app.AppScaffold
import com.nyp.mgp_a1_app.runtime_data.DatabaseViewModel
import com.nyp.mgp_a1_app.state.ThemeMode
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme


@Composable
fun DebugUI(databaseVM: DatabaseViewModel) {

    var enabled by remember { mutableStateOf(false) }

    Column {
        Box(
            Modifier
                .size(40.dp)
                .background(Color(0xFFECA6FF))
                .clickable { enabled = !enabled }
        ) {
            Text("Debug", style = MaterialTheme.typography.labelSmall)
        }

        if (enabled) {
            Column(
                Modifier
                    .width(300.dp)
                    .border(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                DebugOptionRow(
                    "toggle loading UI",
                    {
                        val pVM = databaseVM.projectVM
                        if (pVM.mock_testingEnable)
                            pVM.mock_DisableAll()
                        else
                            pVM.mock_EnableAll()
                    }
                )
            }
        }
    }
}


@Composable
internal fun DebugOptionRow(label: String, onCLick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Spacer(Modifier.weight(1f))
        Row {
            Text(label, Modifier.padding(10.dp), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(40.dp)
                    .background(Color(0xFFECA6FF))
                    .clickable {onCLick()}
            )
        }
        Spacer(Modifier.weight(1f))
    }
}


@Preview
@Composable
internal fun DebugUIPreview() {
    val dbVM = DatabaseViewModel()

    dbVM.settingsVM.setThemeMode(ThemeMode.DARK)

    ScaffoldingTheme(
        false,
        dbVM.settingsVM.isDarkTheme()
    ) {
        Box(Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)) {
            DebugUI(dbVM)
        }
    }
}