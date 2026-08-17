package com.example.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

data class LocationResultData(
    val latitude: Double,
    val longitude: Double,
    val address: String,
    val accuracy: Float,
    val timestamp: Long = System.currentTimeMillis()
)

object LocationHelper {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(context: Context): LocationResultData? {
        if (!SystemPermissionHelper.hasLocationPermission(context)) {
            return null
        }

        return try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            val location: Location? = suspendCancellableCoroutine { cont ->
                fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }

            if (location != null) {
                val address = resolveAddress(context, location.latitude, location.longitude)
                LocationResultData(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    address = address,
                    accuracy = location.accuracy,
                    timestamp = location.time
                )
            } else {
                // Fallback to LocationManager
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val lastKnown = lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

                if (lastKnown != null) {
                    val address = resolveAddress(context, lastKnown.latitude, lastKnown.longitude)
                    LocationResultData(
                        latitude = lastKnown.latitude,
                        longitude = lastKnown.longitude,
                        address = address,
                        accuracy = lastKnown.accuracy,
                        timestamp = lastKnown.time
                    )
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun resolveAddress(context: Context, lat: Double, lng: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val list = geocoder.getFromLocation(lat, lng, 1)
            if (!list.isNullOrEmpty()) {
                val item = list[0]
                val street = item.thoroughfare ?: item.subLocality ?: ""
                val city = item.locality ?: item.subAdminArea ?: ""
                val state = item.adminArea ?: ""
                listOf(street, city, state).filter { it.isNotBlank() }.joinToString(", ")
            } else {
                "Lat: ${"%.4f".format(lat)}, Lng: ${"%.4f".format(lng)}"
            }
        } catch (e: Exception) {
            "Lat: ${"%.4f".format(lat)}, Lng: ${"%.4f".format(lng)}"
        }
    }
}
