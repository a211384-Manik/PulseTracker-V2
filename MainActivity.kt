package com.example.a211384_manikkavasagan_drnorizal_project2

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import java.util.Locale

// --------------------------------------------------
// APP COLOURS
// --------------------------------------------------

val NavyBlue = Color(0xFF0B132B)
val NeonCyan = Color(0xFF00E5FF)
val White = Color(0xFFFFFFFF)
val GrayText = Color(0xFFAAAAAA)
val CardBackground = Color(0xFF152238)

// --------------------------------------------------
// APP THEME
// --------------------------------------------------

@Composable
fun PulseTrackerTheme(content: @Composable () -> Unit) {

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NeonCyan,
            secondary = NeonCyan,
            background = NavyBlue,
            surface = CardBackground,
            onPrimary = NavyBlue,
            onBackground = White,
            onSurface = White
        ),
        content = content
    )
}

// --------------------------------------------------
// MAIN ACTIVITY
// --------------------------------------------------

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        setContent {
            PulseTrackerTheme {
                PulseTrackerNavigation()
            }
        }
    }
}

// --------------------------------------------------
// MAIN DASHBOARD
// --------------------------------------------------

@Composable
fun PulseTrackerApp(
    modifier: Modifier = Modifier,
    activities: List<ActivityData> = emptyList(),
    onAddActivityClick: () -> Unit = {},
    onViewActivityClick: () -> Unit = {},
    onActivitySelected: (ActivityData) -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onSummaryClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onCommunityClick: () -> Unit = {},
    onStepCounterClick: () -> Unit = {},
    onDistanceUpdate: (Long, Double) -> Boolean = { _, _ -> false }
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
    ) {

        TopBar()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            val featuredActivity = activities.lastOrNull()

            if (featuredActivity != null) {

                ActivityCard(
                    modifier = Modifier.fillMaxWidth(),
                    activity = featuredActivity,
                    onViewActivityClick = onViewActivityClick,
                    onDistanceUpdate = onDistanceUpdate
                )

            } else {

                Text(
                    text = "No activities recorded yet.",
                    color = GrayText,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // FITNESS SUMMARY

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        onSummaryClick()
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBackground
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Your Fitness Progress",
                        color = NeonCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (activities.size == 1)
                            "1 activity recorded"
                        else
                            "${activities.size} activities recorded",
                        color = White,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "View Fitness Summary →",
                        color = NeonCyan,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // WEATHER & OUTDOOR FITNESS

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        onWeatherClick()
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBackground
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Weather & Outdoor Fitness ☀️",
                        color = NeonCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Check live weather conditions before your workout.",
                        color = White,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "View Current Weather →",
                        color = NeonCyan,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STEP COUNTER SENSOR

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        onStepCounterClick()
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBackground
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Step Counter 👟",
                        color = NeonCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Track your daily steps using your device's hardware sensor.",
                        color = White,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Start Step Tracking →",
                        color = NeonCyan,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // COMMUNITY FITNESS

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBackground
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Community Fitness 🌍",
                        color = NeonCyan,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Share your workouts and explore community achievements.",
                        color = White,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Explore Community →",
                        color = NeonCyan,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable {
                                onCommunityClick()
                            }
                            .padding(vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // RECENT ACTIVITIES

            ActivityHistorySection(
                activities = activities.takeLast(3).reversed(),
                onActivitySelected = onActivitySelected
            )

            Button(
                onClick = onHistoryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan
                )
            ) {

                Text(
                    text = "View All Activities",
                    color = NavyBlue,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        BottomNavBar(
            onHomeClick = {},
            onHistoryClick = onHistoryClick,
            onAddActivityClick = onAddActivityClick,
            onSummaryClick = onSummaryClick
        )
    }
}

// --------------------------------------------------
// TOP BAR
// --------------------------------------------------

@Composable
fun TopBar(modifier: Modifier = Modifier) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = "PulseTracker",
            color = NeonCyan,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Image(
            painter = painterResource(id = R.drawable.profile_avatar),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
    }
}

// --------------------------------------------------
// ACTIVITY CARD
// --------------------------------------------------

@Composable
fun ActivityCard(
    activity: ActivityData,
    modifier: Modifier = Modifier,
    onViewActivityClick: () -> Unit = {},
    onDistanceUpdate: (Long, Double) -> Boolean = { _, _ -> false }
) {

    val context = LocalContext.current

    var inputDistance by remember(activity.id) {
        mutableStateOf("")
    }

    var isLiked by remember(activity.id) {
        mutableStateOf(false)
    }

    val pace = if (activity.distance > 0) {
        activity.duration / activity.distance
    } else {
        0.0
    }

    var isFormExpanded by remember(activity.id) {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {

        // USER INFORMATION

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Image(
                painter = painterResource(id = R.drawable.runner_avatar),
                contentDescription = "Runner Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
            )

            Column(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .weight(1f)
            ) {

                Text(
                    text = "Manikkavasagan (A211384)",
                    color = White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(3.dp))

                Text(
                    text = "Latest recorded activity",
                    color = GrayText,
                    fontSize = 12.sp
                )
            }

            IconButton(
                onClick = {
                    isLiked = !isLiked
                }
            ) {

                Text(
                    text = if (isLiked) "❤️" else "🤍",
                    fontSize = 20.sp
                )
            }
        }

        // ACTIVITY TITLE

        Text(
            text = activity.activityName,
            color = White,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // ACTIVITY STATISTICS

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            StatItem(
                label = "Distance",
                finalDistance = String.format(
                    Locale.US,
                    "%.2f km",
                    activity.distance
                )
            )

            StatItem(
                label = "Pace",
                finalDistance = String.format(
                    Locale.US,
                    "%.2f min/km",
                    pace
                )
            )

            StatItem(
                label = "Time",
                finalDistance = "${activity.duration} min"
            )
        }

        // RUNNING ROUTE MAP

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(CardBackground)
        ) {

            Image(
                painter = painterResource(id = R.drawable.run_map),
                contentDescription = "Illustrative running route map",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = "Sample route",
                color = NavyBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(NeonCyan)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // EXPANDABLE DISTANCE UPDATE CARD

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable {
                    isFormExpanded = !isFormExpanded
                }
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Log Additional Distance",
                        color = NeonCyan,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (isFormExpanded) "▲" else "▼",
                        color = NeonCyan,
                        fontSize = 12.sp
                    )
                }

                if (isFormExpanded) {

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputDistance,
                        onValueChange = {
                            inputDistance = it
                        },
                        label = {
                            Text(
                                text = "Enter extra distance (+/- km)",
                                color = GrayText
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GrayText,
                            focusedTextColor = White,
                            unfocusedTextColor = White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {

                            val addedVal = inputDistance.toDoubleOrNull()

                            if (
                                addedVal != null &&
                                addedVal.isFinite() &&
                                addedVal != 0.0 &&
                                onDistanceUpdate(activity.id, addedVal)
                            ) {

                                Toast.makeText(
                                    context,
                                    "Activity distance updated!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                inputDistance = ""
                                isFormExpanded = false

                            } else {

                                Toast.makeText(
                                    context,
                                    "Enter a valid adjustment that leaves a positive distance.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(
                            text = "Update Activity",
                            color = NavyBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ACTIVITY FOOTER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Latest Activity",
                color = GrayText,
                fontSize = 12.sp
            )

            Text(
                text = "View Activity →",
                color = NeonCyan,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable {
                    onViewActivityClick()
                }
            )
        }
    }
}

// --------------------------------------------------
// STATISTICS ITEM
// --------------------------------------------------

@Composable
fun StatItem(
    label: String,
    finalDistance: String,
    modifier: Modifier = Modifier
) {

    Column(modifier = modifier) {

        Text(
            text = label,
            color = GrayText,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = finalDistance,
            color = White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// --------------------------------------------------
// BOTTOM NAVIGATION BAR
// --------------------------------------------------

@Composable
fun BottomNavBar(
    modifier: Modifier = Modifier,
    onHomeClick: () -> Unit = {},
    onHistoryClick: () -> Unit = {},
    onAddActivityClick: () -> Unit = {},
    onSummaryClick: () -> Unit = {}
) {

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CardBackground)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {

        NavigationItem(
            icon = "⌂",
            label = "Home",
            onClick = onHomeClick
        )

        NavigationItem(
            icon = "☷",
            label = "History",
            onClick = onHistoryClick
        )

        NavigationItem(
            icon = "+",
            label = "Add",
            onClick = onAddActivityClick
        )

        NavigationItem(
            icon = "▥",
            label = "Summary",
            onClick = onSummaryClick
        )
    }
}

// --------------------------------------------------
// NAVIGATION ITEM
// --------------------------------------------------

@Composable
fun NavigationItem(
    icon: String,
    label: String,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .clickable {
                onClick()
            }
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = icon,
            color = NeonCyan,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = label,
            color = White,
            fontSize = 12.sp
        )
    }
}

// --------------------------------------------------
// ACTIVITY HISTORY SECTION
// --------------------------------------------------

@Composable
fun ActivityHistorySection(
    activities: List<ActivityData>,
    onActivitySelected: (ActivityData) -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(
            text = "Activity History",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = NeonCyan
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (activities.isEmpty()) {

            Text(
                text = "No activities recorded yet.",
                color = GrayText,
                fontSize = 14.sp
            )

        } else {

            activities.forEach { activity ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            onActivitySelected(activity)
                        },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = CardBackground
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = activity.activityName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = White
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Distance: ${activity.distance} km",
                            color = GrayText,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Duration: ${activity.duration} minutes",
                            color = GrayText,
                            fontSize = 14.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "View Details →",
                            color = NeonCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------
// PREVIEW
// --------------------------------------------------

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PulseTrackerAppPreview() {

    PulseTrackerTheme {

        PulseTrackerApp(
            activities = listOf(
                ActivityData(
                    1L,
                    "Morning Campus Run",
                    5.2,
                    28
                )
            )
        )
    }
}