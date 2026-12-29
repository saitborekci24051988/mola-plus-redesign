package com.molaplus.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import kotlin.math.roundToInt

class MolaSpeedTracker(
    context: Context,
    private val onSpeedUpdate: (speedKmh: Int) -> Unit
) : LocationListener {

    private val locationManager =
        context.applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var isTracking = false

    @SuppressLint("MissingPermission")
    fun start() {
        if (isTracking) return
        try {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 1f, this)
                isTracking = true
            } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1500L, 2f, this)
                isTracking = true
            }
        } catch (_: SecurityException) {
            isTracking = false
        }
    }

    fun stop() {
        if (!isTracking) return
        try {
            locationManager.removeUpdates(this)
        } catch (_: SecurityException) {
        }
        isTracking = false
    }

    override fun onLocationChanged(location: Location) {
        val speedKmh = if (location.hasSpeed()) (location.speed * 3.6f).roundToInt().coerceAtLeast(0) else 0
        onSpeedUpdate(speedKmh)
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
}
