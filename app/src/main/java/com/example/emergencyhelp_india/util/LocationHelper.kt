package com.example.emergencyhelp_india.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.content.ContextCompat

data class LocationInfo(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val mapsUrl: String
)

class LocationHelper(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownLocation(): LocationInfo? {
        if (!hasLocationPermission()) return null

        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
        var bestLocation: Location? = null

        for (provider in providers) {
            try {
                val loc = locationManager?.getLastKnownLocation(provider)
                if (loc != null) {
                    if (bestLocation == null || loc.accuracy < bestLocation.accuracy) {
                        bestLocation = loc
                    }
                }
            } catch (_: Exception) {}
        }

        return bestLocation?.let { toLocationInfo(it) }
    }

    @SuppressLint("MissingPermission")
    fun requestSingleUpdate(onResult: (LocationInfo?) -> Unit) {
        if (!hasLocationPermission()) {
            onResult(null)
            return
        }

        val last = getLastKnownLocation()
        if (last != null) {
            onResult(last)
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                locationManager?.removeUpdates(this)
                onResult(toLocationInfo(location))
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            @Suppress("DEPRECATION")
            if (locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true) {
                locationManager.requestSingleUpdate(LocationManager.GPS_PROVIDER, listener, null)
            } else if (locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true) {
                locationManager.requestSingleUpdate(LocationManager.NETWORK_PROVIDER, listener, null)
            }
        } catch (e: Exception) {
            onResult(last)
        }
    }

    private fun toLocationInfo(loc: Location): LocationInfo {
        val url = "https://maps.google.com/?q=${loc.latitude},${loc.longitude}"
        return LocationInfo(
            latitude = loc.latitude,
            longitude = loc.longitude,
            accuracyMeters = loc.accuracy,
            mapsUrl = url
        )
    }
}
