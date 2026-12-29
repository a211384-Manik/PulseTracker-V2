package com.example.a211384_manikkavasagan_drnorizal_project2

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.a211384_manikkavasagan_drnorizal_project2.sensor.StepCounterScreen
import com.example.a211384_manikkavasagan_drnorizal_project2.viewmodel.WeatherScreen
import com.example.a211384_manikkavasagan_drnorizal_project2.firebase.CommunityScreen

@Composable
fun PulseTrackerNavigation() {

    val navController = rememberNavController()

    // Shared Activity ViewModel
    val activityViewModel: ActivityViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {

        // SCREEN 1: DASHBOARD
        composable("dashboard") {

            PulseTrackerApp(
                activities = activityViewModel.activities,

                onAddActivityClick = {
                    navController.navigate("add_activity")
                },

                onViewActivityClick = {
                    activityViewModel.activities.lastOrNull()?.let { activity ->
                        activityViewModel.selectActivity(activity)
                        navController.navigate("activity_details")
                    }
                },

                onActivitySelected = { activity ->
                    activityViewModel.selectActivity(activity)
                    navController.navigate("activity_details")
                },

                onHistoryClick = {
                    navController.navigate("activity_history")
                },

                onSummaryClick = {
                    navController.navigate("fitness_summary")
                },

                onDistanceUpdate = { activityId, additionalDistance ->
                    activityViewModel.updateActivityDistance(
                        activityId,
                        additionalDistance
                    )
                },

                onWeatherClick = {
                    navController.navigate("weather")
                },

                onCommunityClick = {
                    navController.navigate("community")
                },

                // Step Counter navigation
                onStepCounterClick = {
                    navController.navigate("step_counter")
                }
            )
        }

        // SCREEN 2: ADD ACTIVITY
        composable("add_activity") {

            AddActivityScreen(
                onBackClick = {
                    navController.popBackStack()
                },

                onSaveClick = { name, dist, time ->

                    val distance = dist.toDoubleOrNull()
                    val duration = time.toIntOrNull()

                    if (
                        name.isNotBlank() &&
                        distance != null &&
                        distance.isFinite() &&
                        distance > 0 &&
                        duration != null &&
                        duration > 0
                    ) {

                        activityViewModel.addActivity(
                            name = name.trim(),
                            distance = distance,
                            duration = duration
                        )

                        navController.navigate("activity_details") {
                            popUpTo("add_activity") {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        // SCREEN 3: ACTIVITY DETAILS
        composable("activity_details") {

            val activity = activityViewModel.selectedActivity

            if (activity != null) {

                ActivityDetailsScreen(
                    activityName = activity.activityName,
                    distance = activity.distance.toString(),
                    duration = activity.duration.toString(),
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // SCREEN 4: ACTIVITY HISTORY
        composable("activity_history") {

            ActivityHistoryScreen(
                activities = activityViewModel.activities,

                onBackClick = {
                    navController.popBackStack()
                },

                onAddActivityClick = {
                    navController.navigate("add_activity")
                },

                onActivitySelected = { activity ->
                    activityViewModel.selectActivity(activity)
                    navController.navigate("activity_details")
                }
            )
        }

        // SCREEN 5: FITNESS SUMMARY
        composable("fitness_summary") {

            FitnessSummaryScreen(
                activityViewModel = activityViewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // SCREEN 6: WEATHER & OUTDOOR FITNESS
        composable("weather") {

            WeatherScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // SCREEN 7: COMMUNITY FITNESS
        composable("community") {

            CommunityScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // SCREEN 8: STEP COUNTER
        composable("step_counter") {

            StepCounterScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}