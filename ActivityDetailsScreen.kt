package com.example.a211384_manikkavasagan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun ActivityDetailsScreen(
    activityName: String,
    distance: String,
    duration: String,
    onBackClick: () -> Unit
) {

    // Convert input into numerical values
    val distanceKm = distance.toDoubleOrNull() ?: 0.0
    val durationMin = duration.toIntOrNull() ?: 0

    // Calculate average pace
    val averagePace = if (distanceKm > 0) {
        durationMin / distanceKm
    } else {
        0.0
    }

    // Calculate average speed
    val averageSpeed = if (durationMin > 0) {
        distanceKm / (durationMin / 60.0)
    } else {
        0.0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text("← Back", color = NeonCyan)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Activity Details",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Review your exercise performance",
            color = GrayText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Activity information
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
                    text = "Activity Completed",
                    color = NeonCyan,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = activityName,
                    color = White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(24.dp))

                DetailStatRow(
                    label = "Distance",
                    value = "$distanceKm km"
                )

                HorizontalDivider(color = GrayText.copy(alpha = 0.2f))

                DetailStatRow(
                    label = "Duration",
                    value = "$durationMin minutes"
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Calculated performance
        Text(
            text = "Performance Analysis",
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

                DetailStatRow(
                    label = "Average Pace",
                    value = String.format(
                        Locale.US,
                        "%.2f min/km",
                        averagePace
                    )
                )

                HorizontalDivider(color = GrayText.copy(alpha = 0.2f))

                DetailStatRow(
                    label = "Average Speed",
                    value = String.format(
                        Locale.US,
                        "%.2f km/h",
                        averageSpeed
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // SDG 3 encouragement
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
                    text = "Keep Moving!",
                    color = NeonCyan,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Every activity contributes towards a healthier and more active lifestyle.",
                    color = GrayText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SDG 3 – Good Health and Well-being",
                    color = NeonCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan,
                contentColor = NavyBlue
            )
        ) {
            Text(
                text = "Done",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

// Reusable component for displaying statistics
@Composable
private fun DetailStatRow(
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
            fontSize = 16.sp
        )

        Text(
            text = value,
            color = White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}