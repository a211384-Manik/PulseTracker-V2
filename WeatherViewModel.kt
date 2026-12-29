package com.example.a211384_manikkavasagan_drnorizal_project2.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a211384_manikkavasagan_drnorizal_project2.api.CurrentWeather
import com.example.a211384_manikkavasagan_drnorizal_project2.api.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val _weather = MutableStateFlow<CurrentWeather?>(null)
    val weather: StateFlow<CurrentWeather?> = _weather

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun fetchWeather(latitude: Double, longitude: Double) {

        viewModelScope.launch {

            _isLoading.value = true
            _error.value = null

            try {

                val response = RetrofitClient.weatherApi.getCurrentWeather(
                    latitude = latitude,
                    longitude = longitude
                )

                _weather.value = response.current

            } catch (e: Exception) {

                _error.value = e.message ?: "Unable to load weather"

            } finally {

                _isLoading.value = false
            }
        }
    }

}