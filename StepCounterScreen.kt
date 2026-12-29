package com.example.a211384_manikkavasagan_drnorizal_project2.sensor

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.a211384_manikkavasagan_drnorizal_project2.*
import kotlin.math.sqrt

@Composable
fun StepCounterScreen(
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    // SENSOR MANAGER
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    val accelerometer = remember {
        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    // LOCATION TRACKER
    val locationTracker = remember(context) {
        LocationTracker(context)
    }

    // STEP COUNTER
    var steps by remember { mutableIntStateOf(0) }

    // GPS INFORMATION
    var distance by remember { mutableDoubleStateOf(0.0) }
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }

    var estimatedSteps by remember { mutableIntStateOf(0) }

    var previousLocation by remember {
        mutableStateOf<Location?>(null)
    }

    var gpsStatus by remember {
        mutableStateOf("Waiting for GPS...")
    }

    val sensorAvailable = accelerometer != null

    // LOCATION PERMISSION
    var locationPermissionGranted by remember {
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

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            locationPermissionGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            gpsStatus = if (locationPermissionGranted) {
                "Waiting for GPS fix..."
            } else {
                "Location permission denied"
            }
        }

    // ACCELEROMETER STEP DETECTION
    DisposableEffect(accelerometer) {

        if (accelerometer != null) {

            var gravityX = 0f
            var gravityY = 0f
            var gravityZ = 0f

            var wasAboveThreshold = false
            var lastStepTime = 0L

            val alpha = 0.8f
            val threshold = 2.0f
            val stepDelay = 350L

            val listener = object : SensorEventListener {

                override fun onSensorChanged(event: SensorEvent?) {

                    if (event == null) return

                    val x = event.values[0]
                    val y = event.values[1]
                    val z = event.values[2]

                    gravityX = alpha * gravityX + (1 - alpha) * x
                    gravityY = alpha * gravityY + (1 - alpha) * y
                    gravityZ = alpha * gravityZ + (1 - alpha) * z

                    val linearX = x - gravityX
                    val linearY = y - gravityY
                    val linearZ = z - gravityZ

                    val magnitude = sqrt(
                        linearX * linearX +
                                linearY * linearY +
                                linearZ * linearZ
                    )

                    val currentTime = System.currentTimeMillis()

                    if (
                        magnitude > threshold &&
                        !wasAboveThreshold &&
                        currentTime - lastStepTime > stepDelay
                    ) {
                        steps++
                        lastStepTime = currentTime
                    }

                    wasAboveThreshold = magnitude > threshold
                }

                override fun onAccuracyChanged(
                    sensor: Sensor?,
                    accuracy: Int
                ) {}
            }

            sensorManager.registerListener(
                listener,
                accelerometer,
                SensorManager.SENSOR_DELAY_UI
            )

            onDispose {
                sensorManager.unregisterListener(listener)
            }

        } else {
            onDispose {}
        }
    }

    // GPS LOCATION TRACKING
    DisposableEffect(locationPermissionGranted) {

        if (locationPermissionGranted) {

            gpsStatus = "Waiting for GPS fix..."

            try {

                locationTracker.startTracking { location ->

                    // Ignore inaccurate GPS readings
                    if (location.accuracy > 30f) {
                        gpsStatus = "GPS signal accuracy is low"
                        return@startTracking
                    }

                    latitude = location.latitude
                    longitude = location.longitude

                    val previous = previousLocation

                    if (previous != null) {

                        val movement =
                            DistanceCalculator.calculateDistance(
                                previous.latitude,
                                previous.longitude,
                                location.latitude,
                                location.longitude
                            )

                        val elapsedSeconds =
                            (location.elapsedRealtimeNanos -
                                    previous.elapsedRealtimeNanos) / 1_000_000_000.0

                        val speed = if (elapsedSeconds > 0) {
                            movement / elapsedSeconds
                        } else {
                            Double.MAX_VALUE
                        }

                        // Accept reasonable walking movement only
                        if (
                            movement >= 1.0 &&
                            speed <= 8.0
                        ) {
                            distance += movement

                            // Approximate stride length: 0.75 metres
                            estimatedSteps = (distance / 0.75).toInt()
                        }
                    }

                    previousLocation = location
                    gpsStatus = "GPS Tracking Active"
                }

            } catch (e: SecurityException) {
                gpsStatus = "Location permission required"
                locationPermissionGranted = false
            }

        } else {
            gpsStatus = "Location permission required"
        }

        onDispose {
            locationTracker.stopTracking()
        }
    }

    // USER INTERFACE
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBlue)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "← Back",
            color = NeonCyan,
            fontSize = 16.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBackClick() }
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Step Counter 👟",
            color = NeonCyan,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Track your movement using GPS and accelerometer.",
            color = GrayText,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(25.dp))

        // ACCELEROMETER CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(25.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "ACCELEROMETER STEPS",
                    color = GrayText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = "$steps",
                    color = NeonCyan,
                    fontSize = 60.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = if (sensorAvailable)
                        "Accelerometer Active"
                    else
                        "Accelerometer Not Available",
                    color = if (sensorAvailable) NeonCyan else GrayText,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        // GPS CARD
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = CardBackground
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {

                Text(
                    text = "GPS TRACKING",
                    color = NeonCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = "Distance: %.2f m".format(distance),
                    color = White,
                    fontSize = 18.sp
                )

                Text(
                    text = "Distance: %.4f km".format(distance / 1000.0),
                    color = GrayText,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Estimated Steps: $estimatedSteps",
                    color = White,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Latitude: ${
                        latitude?.let { "%.6f".format(it) } ?: "Waiting..."
                    }",
                    color = GrayText,
                    fontSize = 13.sp
                )

                Text(
                    text = "Longitude: ${
                        longitude?.let { "%.6f".format(it) } ?: "Waiting..."
                    }",
                    color = GrayText,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = gpsStatus,
                    color = if (locationPermissionGranted) NeonCyan else GrayText,
                    fontSize = 13.sp
                )

                if (!locationPermissionGranted) {

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan
                        )
                    ) {

                        Text(
                            "Grant Location Permission",
                            color = NavyBlue
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // RESET BUTTON
        Button(
            onClick = {
                steps = 0
                distance = 0.0
                estimatedSteps = 0

                latitude = null
                longitude = null

                previousLocation = null
                gpsStatus = "GPS reset. Waiting for next location..."
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan
            )
        ) {

            Text(
                text = "Reset Steps & Distance",
                color = NavyBlue,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // BACK TO DASHBOARD
        Button(
            onClick = onBackClick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = CardBackground
            )
        ) {

            Text(
                text = "Back to Dashboard",
                color = White
            )
        }

        Spacer(modifier = Modifier.height(15.dp))
    }
}