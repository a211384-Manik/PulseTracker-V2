package com.example.a211384_manikkavasagan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AddActivityScreen(
    onBackClick: () -> Unit,
    onSaveClick: (String, String, String) -> Unit
) {
    var activityName by rememberSaveable { mutableStateOf("") }
    var distance by rememberSaveable { mutableStateOf("") }
    var duration by rememberSaveable { mutableStateOf("") }

    // Input validation
    val isNameValid = activityName.isNotBlank()

    val isDistanceValid =
        distance.toDoubleOrNull()?.let {
            it.isFinite() && it > 0
        } == true

    val isDurationValid =
        duration.toIntOrNull()?.let {
            it > 0
        } == true

    val isFormValid =
        isNameValid && isDistanceValid && isDurationValid

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text("← Back", color = NeonCyan)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Add New Activity",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Record your exercise and track your fitness progress.",
            fontSize = 14.sp,
            color = GrayText
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Activity Information",
                    color = NeonCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Activity name
                OutlinedTextField(
                    value = activityName,
                    onValueChange = { activityName = it },
                    label = { Text("Activity Name") },
                    placeholder = { Text("e.g. Evening Walk") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = activityName.isNotEmpty() &&
                            !isNameValid
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Distance
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("Distance (km)") },
                    placeholder = { Text("e.g. 5.2") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = distance.isNotEmpty() &&
                            !isDistanceValid,
                    supportingText = {
                        if (distance.isNotEmpty() &&
                            !isDistanceValid
                        ) {
                            Text("Enter a distance greater than zero.")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Duration
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (minutes)") },
                    placeholder = { Text("e.g. 30") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = duration.isNotEmpty() &&
                            !isDurationValid,
                    supportingText = {
                        if (duration.isNotEmpty() &&
                            !isDurationValid
                        ) {
                            Text("Enter a positive whole number.")
                        }
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Save activity
                Button(
                    onClick = {
                        onSaveClick(
                            activityName.trim(),
                            distance,
                            duration
                        )
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = NavyBlue
                    )
                ) {
                    Text(
                        text = "Save Activity",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Cancel",
                        color = NeonCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "SDG 3 – Good Health and Well-being",
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Regular physical activity supports a healthier lifestyle and improves overall well-being.",
                    color = GrayText,
                    fontSize = 14.sp
                )
            }
        }
    }
}