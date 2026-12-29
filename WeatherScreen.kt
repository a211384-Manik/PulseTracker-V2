package com.example.a211384_manikkavasagan_drnorizal_project2.viewmodel

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a211384_manikkavasagan_drnorizal_project2.*
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun WeatherScreen(
    onBackClick: () -> Unit,
    weatherViewModel: WeatherViewModel = viewModel()
) {

    val context = LocalContext.current

    val weather by weatherViewModel.weather.collectAsState()
    val isLoading by weatherViewModel.isLoading.collectAsState()
    val error by weatherViewModel.error.collectAsState()

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var locationName by remember {
        mutableStateOf("Detecting your location...")
    }

    var locationStatus by remember {
        mutableStateOf("Getting current location...")
    }

    var isGettingLocation by remember {
        mutableStateOf(false)
    }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var currentLatitude by remember {
        mutableStateOf<Double?>(null)
    }

    var currentLongitude by remember {
        mutableStateOf<Double?>(null)
    }

    val coroutineScope = rememberCoroutineScope()

    // Reverse geocoding
    suspend fun getLocationName(
        latitude: Double,
        longitude: Double
    ): String {

        return withContext(Dispatchers.IO) {

            try {

                val geocoder = Geocoder(
                    context,
                    Locale.getDefault()
                )

                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1
                )

                val address = addresses?.firstOrNull()

                val city = address?.locality
                    ?: address?.subAdminArea
                    ?: address?.adminArea

                val state = address?.adminArea

                when {
                    city != null && state != null && city != state ->
                        "$city, $state"

                    city != null ->
                        city

                    else ->
                        "Current Location"
                }

            } catch (e: Exception) {

                "Current Location"
            }
        }
    }

    // Retrieve current GPS location
    fun detectLocation() {

        if (!hasLocationPermission) {
            locationStatus = "Location permission required"
            return
        }

        isGettingLocation = true
        locationStatus = "Detecting GPS location..."

        try {

            val cancellationTokenSource = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.token
            ).addOnSuccessListener { location: Location? ->

                if (location != null) {

                    if (location.accuracy > 100f) {

                        locationStatus = "GPS accuracy is too low"
                        isGettingLocation = false

                    } else {

                        currentLatitude = location.latitude
                        currentLongitude = location.longitude

                        coroutineScope.launch {

                            locationName = getLocationName(
                                location.latitude,
                                location.longitude
                            )

                            locationStatus = "Location detected successfully"

                            weatherViewModel.fetchWeather(
                                location.latitude,
                                location.longitude
                            )

                            isGettingLocation = false
                        }
                    }

                } else {

                    locationStatus = "Unable to detect GPS. Check location settings."
                    isGettingLocation = false
                }

            }.addOnFailureListener { exception ->

                locationStatus = exception.message
                    ?: "Unable to retrieve location"

                isGettingLocation = false
            }

        } catch (e: SecurityException) {

            locationStatus = "Location permission denied"
            isGettingLocation = false
        }
    }

// Location permission launcher
    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            hasLocationPermission =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (hasLocationPermission) {

                detectLocation()

            } else {

                locationStatus = "Please grant location permission"
                locationName = "Location unavailable"
            }
        }

// Request permission when screen opens
    LaunchedEffect(Unit) {

        if (hasLocationPermission) {

            detectLocation()

        } else {

            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        TextButton(onClick = onBackClick) {

            Text(
                text = "← Back",
                color = NeonCyan
            )
        }

        Text(
            text = "Outdoor Fitness",
            color = NeonCyan,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Weather conditions for your workout",
            color = GrayText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "📍 $locationName",
                    color = White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = locationStatus,
                    color = GrayText,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                when {

                    isGettingLocation || isLoading -> {

                        CircularProgressIndicator(
                            color = NeonCyan
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (isGettingLocation)
                                "Detecting your location..."
                            else
                                "Loading live weather...",
                            color = GrayText
                        )
                    }

                    error != null -> {

                        Text(
                            text = "Unable to load weather",
                            color = Color.Red
                        )

                        Text(
                            text = error ?: "",
                            color = GrayText,
                            fontSize = 12.sp
                        )
                    }

                    weather != null -> {

                        Text(
                            text = "${weather!!.temperature_2m}°C",
                            color = NeonCyan,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "Feels like ${weather!!.apparent_temperature}°C",
                            color = White,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        WeatherDetail(
                            "Humidity",
                            "${weather!!.relative_humidity_2m}%"
                        )

                        WeatherDetail(
                            "Wind Speed",
                            "${weather!!.wind_speed_10m} km/h"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(15.dp))

                Button(
                    onClick = {

                        if (hasLocationPermission) {

                            detectLocation()

                        } else {

                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    enabled = !isGettingLocation && !isLoading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan
                    )
                ) {

                    Text(
                        "Refresh Location & Weather",
                        color = NavyBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Outdoor workout advice
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp)
            ) {

                Text(
                    "Outdoor Workout Tip",
                    color = NeonCyan,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    "Check the temperature and humidity before exercising outdoors. " +
                            "Stay hydrated and adjust your workout intensity according to conditions.",
                    color = White,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan
            )
        ) {

            Text(
                "Back to Dashboard",
                color = NavyBlue
            )
        }
    }

}

@Composable
fun WeatherDetail(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),

        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            label,
            color = GrayText
        )

        Text(
            value,
            color = White,
            fontWeight = FontWeight.Bold
        )
    }

}