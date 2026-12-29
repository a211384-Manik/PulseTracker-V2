package com.example.a211384_manikkavasagan_drnorizal_project2

import kotlinx.coroutines.flow.Flow

class ActivityRepository(
    private val activityDao: ActivityDao
) {

    fun getAllActivities(): Flow<List<ActivityEntity>> {
        return activityDao.getAllActivities()
    }

    suspend fun getActivityById(id: Long): ActivityEntity? {
        return activityDao.getActivityById(id)
    }

    suspend fun insertActivity(activity: ActivityEntity): Long {
        return activityDao.insertActivity(activity)
    }

    suspend fun updateActivity(activity: ActivityEntity) {
        activityDao.updateActivity(activity)
    }

    suspend fun deleteActivity(activity: ActivityEntity) {
        activityDao.deleteActivity(activity)
    }
}