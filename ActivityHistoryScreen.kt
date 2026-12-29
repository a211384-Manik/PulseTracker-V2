package com.example.a211384_manikkavasagan_drnorizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ActivityHistoryScreen(
    activities: List<ActivityData>,
    onBackClick: () -> Unit,
    onAddActivityClick: () -> Unit,
    onActivitySelected: (ActivityData) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
            .padding(20.dp)
    ) {

        // Back navigation
        TextButton(onClick = onBackClick) {
            Text("← Back", color = NeonCyan)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Screen title
        Text(
            text = "Activity History",
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Review all your recorded fitness activities.",
            color = GrayText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Total activity count
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Total Activities",
                    color = GrayText,
                    fontSize = 16.sp
                )

                Text(
                    text = "${activities.size}",
                    color = NeonCyan,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Activity list
        if (activities.isEmpty()) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "No activities recorded yet.",
                    color = GrayText,
                    fontSize = 16.sp
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Display newest activities first
                items(
                    items = activities.reversed(),
                    key = { it.id }
                ) { activity ->

                    HistoryActivityCard(
                        activity = activity,
                        onClick = {
                            onActivitySelected(activity)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Add new activity
        Button(
            onClick = onAddActivityClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan,
                contentColor = NavyBlue
            )
        ) {

            Text(
                text = "+ Add New Activity",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// Reusable activity card
@Composable
private fun HistoryActivityCard(
    activity: ActivityData,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = activity.activityName,
                color = White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                StatItem(
                    label = "Distance",
                    finalDistance = "${activity.distance} km"
                )

                StatItem(
                    label = "Duration",
                    finalDistance = "${activity.duration} min"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(
                color = GrayText.copy(alpha = 0.2f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "View Activity Details →",
                color = NeonCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}