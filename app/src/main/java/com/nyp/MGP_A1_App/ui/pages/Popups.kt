package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme
import kotlin.system.exitProcess

@Composable
fun PopupExitApp(modifier: Modifier = Modifier, onValueChange: () -> Unit) {
    Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier.fillMaxSize()) {
            Popup(alignment = Alignment.Center, onDismissRequest = {} ) {
                Box(modifier
                    .size(350.dp, 120.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .border(4.dp, MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(15.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(10.dp),
                    contentAlignment = Alignment.Center) {
                    Column(modifier.fillMaxHeight()) {
                        Text(
                            text = "Exit App?",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier.size(5.dp))
                        Row(modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy((10.dp))) {
                            Button(onClick = onValueChange, modifier.weight(1f)) {
                                Text(text = "No",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Button(onClick = {
                                println("exiting app")
                                exitProcess(0)
                            }, modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error)) {
                                Text(
                                    text = "Yes",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onError)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun ExitPreview() {
    ScaffoldingTheme(dynamicColor = false, darkTheme = true) {
        PopupExitApp(onValueChange = {})
    }
}