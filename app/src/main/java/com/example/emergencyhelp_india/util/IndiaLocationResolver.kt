package com.example.emergencyhelp_india.util

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Handler
import android.os.Looper
import com.example.emergencyhelp_india.data.repository.IndiaStdCodeRepository
import java.util.Locale
import java.util.concurrent.Executors

data class ResolvedIndiaLocation(
    val state: String,
    val district: String,
    val city: String,
    val stdCode: String
)

object IndiaLocationResolver {

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun resolve(
        context: Context,
        latitude: Double,
        longitude: Double,
        onResolved: (ResolvedIndiaLocation?) -> Unit
    ) {
        val appContext = context.applicationContext
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && Geocoder.isPresent()) {
            try {
                val geocoder = Geocoder(appContext, Locale.ENGLISH)
                geocoder.getFromLocation(latitude, longitude, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        val resolved = buildFromAddress(addresses.firstOrNull(), latitude, longitude)
                        mainHandler.post { onResolved(resolved) }
                    }

                    override fun onError(errorMessage: String?) {
                        val fallback = buildOfflineFallback(latitude, longitude)
                        mainHandler.post { onResolved(fallback) }
                    }
                })
                return
            } catch (_: Exception) {
                // Fall through to executor/offline fallback
            }
        }

        executor.execute {
            var address: Address? = null
            if (Geocoder.isPresent()) {
                try {
                    val geocoder = Geocoder(appContext, Locale.ENGLISH)
                    @Suppress("DEPRECATION")
                    address = geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                } catch (_: Exception) {
                }
            }
            val resolved = buildFromAddress(address, latitude, longitude)
            mainHandler.post { onResolved(resolved) }
        }
    }

    private fun buildFromAddress(
        address: Address?,
        latitude: Double,
        longitude: Double
    ): ResolvedIndiaLocation? {
        if (address != null && (address.countryCode == null || address.countryCode.equals("IN", ignoreCase = true))) {
            val state = IndiaStdCodeRepository.normalizeStateName(address.adminArea)
            val rawDistrict = address.subAdminArea ?: address.locality ?: ""
            val district = IndiaStdCodeRepository.cleanDistrictName(rawDistrict)
            val city = address.locality?.trim().orEmpty()
            val std = IndiaStdCodeRepository.findStdCode(city, district, state)

            if (state.isNotEmpty() || district.isNotEmpty() || std != null) {
                val fallback = if (std == null || district.isEmpty() || state.isEmpty()) {
                    IndiaStdCodeRepository.findNearestEntry(latitude, longitude)
                } else null

                return ResolvedIndiaLocation(
                    state = state.ifEmpty { fallback?.state.orEmpty() },
                    district = district.ifEmpty { fallback?.name.orEmpty() },
                    city = city.ifEmpty { district },
                    stdCode = std ?: fallback?.stdCode.orEmpty()
                )
            }
        }
        return buildOfflineFallback(latitude, longitude)
    }

    private fun buildOfflineFallback(latitude: Double, longitude: Double): ResolvedIndiaLocation? {
        // Rough bounding box for India before falling back to nearest Indian city
        if (latitude !in 6.0..37.5 || longitude !in 68.0..97.5) return null
        val nearest = IndiaStdCodeRepository.findNearestEntry(latitude, longitude) ?: return null
        return ResolvedIndiaLocation(
            state = nearest.state,
            district = nearest.name,
            city = nearest.name,
            stdCode = nearest.stdCode
        )
    }
}
