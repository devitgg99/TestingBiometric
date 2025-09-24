package com.example.testingbiometric.Location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

// Implementation of LocationClient using FusedLocationProviderClient
class DefualtLocationClient(
    private val context: Context,
    private val client: FusedLocationProviderClient
) : LocationClient {

    @SuppressLint("MissingPermission")
    override fun getLocationUpdate(interval: Long): Flow<Location> {
        return callbackFlow {
            // 1. Check location permission
//            if (!context.hasLocationPermission()) {
//                // Instead of throwing → close flow with error
//                close(LocationClient.LocationException("Missing location permission"))
//                return@callbackFlow
//            }

            // 2. Check GPS/Network availability
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
            val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

//            if (!isGpsEnabled && !isNetworkEnabled) {
//                close(LocationClient.LocationException("GPS or Network provider disabled"))
//                return@callbackFlow
//            }

            // 3. Configure location request
            val request = LocationRequest.create()
                .setInterval(interval)
                .setFastestInterval(interval)
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)

            // 4. Callback for location updates
            val locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    result.locations.lastOrNull()?.let { location ->
                        trySend(location) // safe send
                    }
                }
            }

            // 5. Start updates
            client.requestLocationUpdates(
                request,
                locationCallback,
                Looper.getMainLooper()
            )

            // 6. Stop updates when flow is closed
            awaitClose { client.removeLocationUpdates(locationCallback) }
        }
    }
}
