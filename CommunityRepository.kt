package com.example.a211384_manikkavasagan_drnorizal_project2.firebase

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class CommunityRepository {

    private val db = FirebaseFirestore.getInstance()

    private val communityCollection =
        db.collection("community_activities")

    // Upload an activity to Firestore
    fun uploadActivity(
        activity: CommunityActivity,
        onResult: (Boolean, String?) -> Unit
    ) {
        val activityData = hashMapOf(
            "userName" to activity.userName,
            "activityName" to activity.activityName,
            "distance" to activity.distance,
            "duration" to activity.duration,
            "timestamp" to FieldValue.serverTimestamp()
        )

        communityCollection.add(activityData)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.message)
            }
    }

    // Retrieve community activities
    fun getActivities(
        onResult: (List<CommunityActivity>?, String?) -> Unit
    ) {
        communityCollection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener { documents ->

                val activities = documents.map { document ->

                    CommunityActivity(
                        id = document.id,
                        userName = document.getString("userName") ?: "",
                        activityName = document.getString("activityName") ?: "",
                        distance = document.getDouble("distance") ?: 0.0,
                        duration = document.getLong("duration") ?: 0L,
                        timestamp = document.getTimestamp("timestamp")
                    )
                }

                onResult(activities, null)
            }
            .addOnFailureListener { exception ->
                onResult(null, exception.message)
            }
    }
}