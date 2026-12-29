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
import java.util.Locale

@Composable
fun FitnessSummaryScreen(
    activityViewModel: ActivityViewModel,
    onBackClick: () -> Unit
) {

    var goalInput by rememberSaveable {
        mutableStateOf(
            activityViewModel.exerciseGoal.toString()
        )
    }

    val isGoalValid =
        goalInput.toIntOrNull()?.let { it > 0 } == true

    val progress = activityViewModel.goalProgress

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
            text = "Fitness Summary",
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Monitor your progress and achieve your fitness goals.",
            color = GrayText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Overall fitness statistics
        Text(
            text = "Overall Performance",
            color = NeonCyan,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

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

                SummaryStatRow(
                    label = "Total Activities",
                    value = activityViewModel
                        .totalActivities.toString()
                )

                HorizontalDivider(
                    color = GrayText.copy(alpha = 0.2f)
                )

                SummaryStatRow(
                    label = "Total Distance",
                    value = String.format(
                        Locale.US,
                        "%.2f km",
                        activityViewModel.totalDistance
                    )
                )

                HorizontalDivider(
                    color = GrayText.copy(alpha = 0.2f)
                )

                SummaryStatRow(
                    label = "Total Duration",
                    value = "${activityViewModel.totalDuration} min"
                )

                HorizontalDivider(
                    color = GrayText.copy(alpha = 0.2f)
                )

                SummaryStatRow(
                    label = "Average Pace",
                    value = String.format(
                        Locale.US,
                        "%.2f min/km",
                        activityViewModel.averagePace
                    )
                )

                HorizontalDivider(
                    color = GrayText.copy(alpha = 0.2f)
                )

                SummaryStatRow(
                    label = "Average Speed",
                    value = String.format(
                        Locale.US,
                        "%.2f km/h",
                        activityViewModel.averageSpeed
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Exercise goal
        Text(
            text = "Personal Exercise Goal",
            color = NeonCyan,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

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
                    text = "${activityViewModel.totalDuration} / " +
                            "${activityViewModel.exerciseGoal} minutes",
                    color = White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = {
                        (progress / 100f).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                    color = NeonCyan,
                    trackColor = NavyBlue
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = String.format(
                        Locale.US,
                        "%.1f%% completed",
                        progress
                    ),
                    color = NeonCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (progress >= 100f) {
                        "Congratulations! Goal achieved!"
                    } else {
                        "${(activityViewModel.exerciseGoal -
                                activityViewModel.totalDuration)
                            .coerceAtLeast(0)} minutes remaining."
                    },
                    color = GrayText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Editable exercise goal
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { goalInput = it },
                    label = {
                        Text("Exercise Goal (minutes)")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = goalInput.isNotEmpty() &&
                            !isGoalValid
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        goalInput.toIntOrNull()?.let {
                            activityViewModel.updateExerciseGoal(it)
                        }
                    },
                    enabled = isGoalValid,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = NavyBlue
                    )
                ) {
                    Text(
                        text = "Update Goal",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SDG 3 contribution
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                Text(
                    text = "SDG 3 – Good Health and Well-being",
                    color = NeonCyan,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tracking physical activity and setting " +
                            "personal fitness goals can encourage " +
                            "healthier and more active lifestyles.",
                    color = GrayText,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

// Reusable statistics component
@Composable
private fun SummaryStatRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            color = GrayText,
            fontSize = 15.sp
        )

        Text(
            text = value,
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}