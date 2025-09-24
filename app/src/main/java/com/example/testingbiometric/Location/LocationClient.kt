package com.example.testingbiometric.Location

import android.location.Location
import kotlinx.coroutines.flow.Flow

// Interface to abstract location provider
interface LocationClient {
    fun getLocationUpdate(interval: Long): Flow<Location>

    // Custom exception for location errors
    class LocationException(message: String) : Exception()
}
