package com.nyp.mgp_a1_app.ui.floating_overlay

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nyp.mgp_a1_app.ui.theme.ScaffoldingTheme

@Composable
fun ExitAppDialog(onDismiss: () -> Unit, onConfirmExit: () -> Unit, modifier: Modifier = Modifier) {
    Dialog(onDismissRequest = onDismiss) {
        Column(modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .border(4.dp, MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Exit App?",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "No",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onConfirmExit,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text(
                        text = "Yes",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onError
                    )
                }
            }
        }
    }
}

@Composable
fun CreateProjectDialog(onCancel: () -> Unit, onCreate: (String, String) -> Unit, modifier: Modifier = Modifier) {
    var projectNameFieldInput by rememberSaveable { mutableStateOf("") }
    var projectDescriptionFieldInput by rememberSaveable { mutableStateOf("") }

    Dialog(onDismissRequest = onCancel) {
        Column(modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .border(4.dp, MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
            verticalArrangement = Arrangement.Center) {
            Text(
                "Create Project",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold)
            Spacer(modifier.size(20.dp))
            Text(
                "Project Name",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.size(10.dp))

            ElevatedCard(
                modifier.size(width = 260.dp, height = 60.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp)
            ) {
                Column(
                    modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = projectNameFieldInput,
                        onValueChange = { projectNameFieldInput = it },
                        placeholder = {
                            Text(
                                "Enter project name",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                            errorBorderColor = MaterialTheme.colorScheme.surface,
                            disabledBorderColor = MaterialTheme.colorScheme.surface
                        ),
                    )
                }
            }

            Spacer(modifier.size(15.dp))
            Text(
                "Project Description",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.size(10.dp))

            ElevatedCard(
                modifier.size(width = 260.dp, height = 60.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp)
            ) {
                Column(
                    modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = projectDescriptionFieldInput,
                        onValueChange = { projectDescriptionFieldInput = it },
                        placeholder = {
                            Text(
                                "Describe your project",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                            errorBorderColor = MaterialTheme.colorScheme.surface,
                            disabledBorderColor = MaterialTheme.colorScheme.surface
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.size(20.dp))
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ElevatedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError)) {

                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                ElevatedButton(
                    onClick = { onCreate(projectNameFieldInput, projectDescriptionFieldInput) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text(
                        text = "Create",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

data class TwoTextFieldDialogData(
    val title: String,
    val field1Label: String,
    val field1PlaceHolder: String,
    val field2Label: String,
    val field2PlaceHolder: String
)

@Composable
fun CreateTwoTextFieldDialog(twoTextFieldDialogData: TwoTextFieldDialogData, onCancel: () -> Unit, onCreate: (String, String) -> Unit, modifier: Modifier = Modifier) {
    var projectNameFieldInput by rememberSaveable { mutableStateOf("") }
    var projectDescriptionFieldInput by rememberSaveable { mutableStateOf("") }

    Dialog(onDismissRequest = onCancel) {
        Column(modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .border(4.dp, MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
            verticalArrangement = Arrangement.Center) {
            Text(
                twoTextFieldDialogData.title,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold)
            Spacer(modifier.size(20.dp))
            Text(
                twoTextFieldDialogData.field1Label,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.size(10.dp))

            ElevatedCard(
                modifier.size(width = 260.dp, height = 60.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp)
            ) {
                Column(
                    modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = projectNameFieldInput,
                        onValueChange = { projectNameFieldInput = it },
                        placeholder = {
                            Text(
                                twoTextFieldDialogData.field1PlaceHolder,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                            errorBorderColor = MaterialTheme.colorScheme.surface,
                            disabledBorderColor = MaterialTheme.colorScheme.surface
                        ),
                    )
                }
            }

            Spacer(modifier.size(15.dp))
            Text(
                twoTextFieldDialogData.field2Label,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.size(10.dp))

            ElevatedCard(
                modifier.size(width = 260.dp, height = 60.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp)
            ) {
                Column(
                    modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = projectDescriptionFieldInput,
                        onValueChange = { projectDescriptionFieldInput = it },
                        placeholder = {
                            Text(
                                twoTextFieldDialogData.field2PlaceHolder,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                            errorBorderColor = MaterialTheme.colorScheme.surface,
                            disabledBorderColor = MaterialTheme.colorScheme.surface
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.size(20.dp))
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ElevatedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError)) {

                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                ElevatedButton(
                    onClick = { onCreate(projectNameFieldInput, projectDescriptionFieldInput) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text(
                        text = "Create",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


data class SingleTextFieldDialogData(
    val title: String,
    val fieldLabel: String,
    val fieldPlaceHolder: String
)

@Composable
fun CreateSingleTextFieldDialog(singleTextFieldDialogData: SingleTextFieldDialogData, onCancel: () -> Unit, onCreate: (String) -> Unit, modifier: Modifier = Modifier) {
    var projectNameFieldInput by rememberSaveable { mutableStateOf("") }

    Dialog(onDismissRequest = onCancel) {
        Column(modifier = modifier
            .clip(RoundedCornerShape(15.dp))
            .border(4.dp, MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(15.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
            verticalArrangement = Arrangement.Center) {
            Text(
                singleTextFieldDialogData.title,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold)
            Spacer(modifier.size(20.dp))
            Text(
                singleTextFieldDialogData.fieldLabel,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge)
            Spacer(modifier.size(10.dp))

            ElevatedCard(
                modifier.size(width = 260.dp, height = 60.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp)
            ) {
                Column(
                    modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    OutlinedTextField(
                        value = projectNameFieldInput,
                        onValueChange = { projectNameFieldInput = it },
                        placeholder = {
                            Text(
                                singleTextFieldDialogData.fieldPlaceHolder,
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.surface,
                            unfocusedBorderColor = MaterialTheme.colorScheme.surface,
                            errorBorderColor = MaterialTheme.colorScheme.surface,
                            disabledBorderColor = MaterialTheme.colorScheme.surface
                        ),
                    )
                }
            }

            Spacer(modifier = Modifier.size(20.dp))
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ElevatedButton(
                    onClick = onCancel,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError)) {

                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                ElevatedButton(
                    onClick = { onCreate(projectNameFieldInput) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text(
                        text = "Create",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}


@Preview
@Composable
fun ExitPreview() {
    ScaffoldingTheme(dynamicColor = false, darkTheme = true) {
        ExitAppDialog(
            {},
            {}
        )
    }
}