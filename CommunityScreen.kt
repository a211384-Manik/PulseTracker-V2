package com.example.a211384_manikkavasagan_drnorizal_project2.firebase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a211384_manikkavasagan_drnorizal_project2.*
import com.example.a211384_manikkavasagan_drnorizal_project2.viewmodel.CommunityViewModel

@Composable
fun CommunityScreen(
    onBackClick: () -> Unit,
    communityViewModel: CommunityViewModel = viewModel()
) {
    val activities by communityViewModel.activities.collectAsState()
    val isLoading by communityViewModel.isLoading.collectAsState()
    val isUploading by communityViewModel.isUploading.collectAsState()
    val message by communityViewModel.message.collectAsState()
    val error by communityViewModel.error.collectAsState()

    var userName by remember { mutableStateOf("") }
    var activityName by remember { mutableStateOf("Running") }
    var distance by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        communityViewModel.loadActivities()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "← Back",
            color = NeonCyan,
            fontSize = 16.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Text(
            text = "Community Fitness",
            color = NeonCyan,
            fontSize = 27.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Share your fitness achievements",
            color = GrayText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Share Your Activity",
                    color = NeonCyan,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text("Your Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = activityName,
                    onValueChange = { activityName = it },
                    label = { Text("Activity Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("Distance (km)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (minutes)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        communityViewModel.uploadActivity(
                            userName = userName,
                            activityName = activityName,
                            distance = distance.toDoubleOrNull() ?: 0.0,
                            duration = duration.toLongOrNull() ?: 0L
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isUploading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan
                    )
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = NavyBlue
                        )
                    } else {
                        Text(
                            "Share Activity",
                            color = NavyBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                message?.let {
                    Text(
                        text = it,
                        color = NeonCyan,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                error?.let {
                    Text(
                        text = it,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Community Activities",
                color = NeonCyan,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = { communityViewModel.loadActivities() }
            ) {
                Text("Refresh", color = NeonCyan)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = NeonCyan,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            activities.isEmpty() -> {
                Text(
                    text = "No community activities yet. Be the first to share!",
                    color = GrayText,
                    fontSize = 14.sp
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(activities) { activity ->
                        CommunityActivityCard(activity)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan
            )
        ) {
            Text("Back to Dashboard", color = NavyBlue)
        }
    }
}

@Composable
fun CommunityActivityCard(activity: CommunityActivity) {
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
                text = activity.userName,
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )

            Text(
                text = activity.activityName,
                color = White,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Distance: ${activity.distance} km",
                color = GrayText
            )

            Text(
                text = "Duration: ${activity.duration} minutes",
                color = GrayText
            )
        }
    }
}