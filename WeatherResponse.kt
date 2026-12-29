package com.example.a211384_manikkavasagan_drnorizal_project2.api

data class WeatherResponse(
    val current: CurrentWeather
)

data class CurrentWeather(
    val temperature_2m: Double,
    val relative_humidity_2m: Int,
    val apparent_temperature: Double,
    val wind_speed_10m: Double
)