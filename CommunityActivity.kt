package com.example.a211384_manikkavasagan_drnorizal_project2.firebase

import com.google.firebase.Timestamp

data class CommunityActivity(
    val id: String = "",
    val userName: String = "",
    val activityName: String = "",
    val distance: Double = 0.0,
    val duration: Long = 0L,
    val timestamp: Timestamp? = null
)