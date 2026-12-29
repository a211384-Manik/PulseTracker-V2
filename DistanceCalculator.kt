package com.example.a211384_manikkavasagan_drnorizal_project2.sensor

import android.location.Location

object DistanceCalculator {

    /**
     * Calculates the distance between two GPS coordinates.
     *
     * @return Distance in metres.
     */
    fun calculateDistance(
        startLatitude: Double,
        startLongitude: Double,
        endLatitude: Double,
        endLongitude: Double
    ): Double {

        val results = FloatArray(1)

        Location.distanceBetween(
            startLatitude,
            startLongitude,
            endLatitude,
            endLongitude,
            results
        )

        return results[0].toDouble()
    }

}