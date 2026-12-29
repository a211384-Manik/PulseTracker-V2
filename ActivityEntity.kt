package com.example.a211384_manikkavasagan_drnorizal_project2

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val activityName: String,

    val distance: Double,

    val duration: Int,

    val timestamp: Long = System.currentTimeMillis()
)