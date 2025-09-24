package com.example.testingbiometric

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.lifecycleScope
import com.example.testingbiometric.Location.LocationRepository
import com.example.testingbiometric.Location.LocationService
import com.example.testingbiometric.ui.theme.TestingBiometricTheme
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest

class MainActivity : FragmentActivity() {

    private val requestPermissionsLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val fineGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
            val coarseGranted = result[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
            if (fineGranted || coarseGranted) {
                startLocationService()
                startCollectingLocation()
            } else {
                Log.e("MainActivity", "Location permission denied")
            }
        }

    private var location by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TestingBiometricTheme {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(16.dp)
                ) {
                    Button(onClick = { checkPermissionsAndStart() }) {
                        Text("Start Location Service")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { stopLocationService() }) {
                        Text("Stop Location Service")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Current Location: $location")
                }
            }
        }
    }

    private fun checkPermissionsAndStart() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            startLocationService()
            startCollectingLocation()
        } else {
            requestPermissionsLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun startLocationService() {
        val intent = Intent(applicationContext, LocationService::class.java).apply {
            action = LocationService.ACTION_START
        }
        ContextCompat.startForegroundService(applicationContext, intent)
    }

    private fun stopLocationService() {
        val intent = Intent(applicationContext, LocationService::class.java).apply {
            action = LocationService.ACTION_STOP
        }
        startService(intent)
    }

    private fun startCollectingLocation() {
        // Collect location only after permission granted
        lifecycleScope.launchWhenStarted {
            LocationRepository.locationFlow
                .catch { e -> Log.e("MainActivity", "Flow error: ${e.message}") }
                .collectLatest { loc ->
                    loc?.let { (lat, long) ->
                        location = "Lat: $lat, Long: $long"
                    }
                }
        }
    }
}
