package com.example.a211384_manikkavasagan_drnorizal_project2.viewmodel

import androidx.lifecycle.ViewModel
import com.example.a211384_manikkavasagan_drnorizal_project2.firebase.CommunityActivity
import com.example.a211384_manikkavasagan_drnorizal_project2.firebase.CommunityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CommunityViewModel : ViewModel() {

    private val repository = CommunityRepository()

    private val _activities =
        MutableStateFlow<List<CommunityActivity>>(emptyList())
    val activities: StateFlow<List<CommunityActivity>> = _activities

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadActivities() {
        _isLoading.value = true
        _error.value = null

        repository.getActivities { result, errorMessage ->

            _isLoading.value = false

            if (result != null) {
                _activities.value = result
            } else {
                _error.value = errorMessage ?: "Unable to load activities."
            }
        }
    }

    fun uploadActivity(
        userName: String,
        activityName: String,
        distance: Double,
        duration: Long
    ) {
        if (userName.isBlank() || activityName.isBlank()) {
            _error.value = "Please enter all required information."
            return
        }

        if (!distance.isFinite() || distance <= 0 || duration <= 0) {
            _error.value = "Distance and duration must be positive."
            return
        }

        _isUploading.value = true
        _error.value = null
        _message.value = null

        val activity = CommunityActivity(
            userName = userName.trim(),
            activityName = activityName.trim(),
            distance = distance,
            duration = duration
        )

        repository.uploadActivity(activity) { success, errorMessage ->

            _isUploading.value = false

            if (success) {
                _message.value = "Activity shared successfully!"
                loadActivities()
            } else {
                _error.value = errorMessage ?: "Upload failed."
            }
        }
    }

    fun clearMessages() {
        _message.value = null
        _error.value = null
    }
}