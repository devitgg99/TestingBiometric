package com.example.testingbiometric.Location

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object LocationRepository {
    private val _locationFlow = MutableStateFlow<Pair<Double, Double>?>(null)
    val locationFlow = _locationFlow.asStateFlow()

    fun updateLocation(latitude: Double, longitude: Double) {
        _locationFlow.value = latitude to longitude
    }
}