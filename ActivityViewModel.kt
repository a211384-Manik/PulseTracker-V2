package com.example.a211384_manikkavasagan_drnorizal_project2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ActivityViewModel(application: Application) :
    AndroidViewModel(application) {

    // Activity Repository
    private val activityRepository = ActivityRepository(
        PulseTrackerDatabase.getDatabase(application).activityDao()
    )

    // SharedPreferences for saving exercise goal
    private val sharedPreferences = application.getSharedPreferences(
        "PulseTrackerPreferences",
        Application.MODE_PRIVATE
    )

    // Observable activity list
    private val _activities = mutableStateListOf<ActivityData>()

    val activities: List<ActivityData>
        get() = _activities

    // Currently selected activity
    var selectedActivity by mutableStateOf<ActivityData?>(null)
        private set

    // Personal exercise goal (load saved value)
    var exerciseGoal by mutableStateOf(
        sharedPreferences.getInt("exercise_goal", 150)
    )
        private set

    // Load activities from Room
    init {
        viewModelScope.launch {

            // Insert sample activity only if database is empty
            if (activityRepository.getAllActivities().first().isEmpty()) {

                activityRepository.insertActivity(
                    ActivityEntity(
                        activityName = "Morning Campus Run",
                        distance = 5.2,
                        duration = 28
                    )
                )
            }

            // Observe database changes
            activityRepository.getAllActivities().collect { records ->

                _activities.clear()

                _activities.addAll(
                    records.map { entity ->
                        ActivityData(
                            id = entity.id,
                            activityName = entity.activityName,
                            distance = entity.distance,
                            duration = entity.duration
                        )
                    }
                )

                // Keep selected activity updated
                selectedActivity?.let { selected ->
                    selectedActivity =
                        _activities.find { it.id == selected.id }
                }
            }
        }
    }

    // Total number of activities
    val totalActivities: Int
        get() = _activities.size

    // Total distance
    val totalDistance: Double
        get() = _activities.sumOf { it.distance }

    // Total duration
    val totalDuration: Int
        get() = _activities.sumOf { it.duration }

    // Average pace
    val averagePace: Double
        get() = if (totalDistance > 0) {
            totalDuration / totalDistance
        } else {
            0.0
        }

    // Average speed
    val averageSpeed: Double
        get() = if (totalDuration > 0) {
            totalDistance / (totalDuration / 60.0)
        } else {
            0.0
        }

    // Exercise goal progress
    val goalProgress: Float
        get() = if (exerciseGoal > 0) {
            (totalDuration.toFloat() / exerciseGoal) * 100f
        } else {
            0f
        }

    // Add activity and save to Room
    fun addActivity(
        name: String,
        distance: Double,
        duration: Int
    ) {
        if (
            name.isBlank() ||
            !distance.isFinite() ||
            distance <= 0 ||
            duration <= 0
        ) {
            return
        }

        viewModelScope.launch {

            val newId = activityRepository.insertActivity(
                ActivityEntity(
                    activityName = name,
                    distance = distance,
                    duration = duration
                )
            )

            selectedActivity = ActivityData(
                id = newId,
                activityName = name,
                distance = distance,
                duration = duration
            )
        }
    }

    // Select activity
    fun selectActivity(activity: ActivityData) {
        selectedActivity = activity
    }

    // Update exercise goal and save permanently
    fun updateExerciseGoal(newGoal: Int) {
        if (newGoal > 0) {

            exerciseGoal = newGoal

            sharedPreferences.edit()
                .putInt("exercise_goal", newGoal)
                .apply()
        }
    }

    // Update activity distance
    fun updateActivityDistance(
        activityId: Long,
        additionalDistance: Double
    ): Boolean {

        val currentActivity =
            _activities.find { it.id == activityId }
                ?: return false

        if (
            !additionalDistance.isFinite() ||
            additionalDistance == 0.0
        ) {
            return false
        }

        val newDistance =
            currentActivity.distance + additionalDistance

        if (!newDistance.isFinite() || newDistance <= 0) {
            return false
        }

        val updatedActivity = currentActivity.copy(
            distance = newDistance
        )

        viewModelScope.launch {

            // Retrieve original activity from Room
            val existingEntity =
                activityRepository.getActivityById(activityId)

            // Update distance while preserving original timestamp
            existingEntity?.let { entity ->

                activityRepository.updateActivity(
                    entity.copy(
                        distance = newDistance
                    )
                )
            }
        }

        selectedActivity = updatedActivity

        return true
    }
}