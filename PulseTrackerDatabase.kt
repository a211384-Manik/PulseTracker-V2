package com.example.a211384_manikkavasagan_drnorizal_project2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ActivityEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PulseTrackerDatabase : RoomDatabase() {

    abstract fun activityDao(): ActivityDao

    companion object {

        @Volatile
        private var INSTANCE: PulseTrackerDatabase? = null

        fun getDatabase(context: Context): PulseTrackerDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PulseTrackerDatabase::class.java,
                    "pulsetracker_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }

}