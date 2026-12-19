package com.anis.app.data.prayer

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

data class PlaceResult(val name: String, val lat: Double, val lon: Double)

/** Device location and the city search behind it. */
class LocationProvider(private val ctx: Context) {

    private val client = LocationServices.getFusedLocationProviderClient(ctx)

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Last known fix first, then a fresh balanced-power fix. Null when location is off or denied. */
    @SuppressLint("MissingPermission")
    suspend fun current(): Location? {
        if (!hasPermission()) return null
        return runCatching {
            client.lastLocation.await()
                ?: client.getCurrentLocation(
                    Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                    CancellationTokenSource().token
                ).await()
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    suspend fun cityName(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        runCatching {
            Geocoder(ctx, Locale("ar")).getFromLocation(lat, lon, 1)
                ?.firstOrNull()?.let { it.locality ?: it.subAdminArea ?: it.adminArea }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    suspend fun search(query: String): List<PlaceResult> = withContext(Dispatchers.IO) {
        runCatching {
            Geocoder(ctx, Locale("ar")).getFromLocationName(query, 5).orEmpty().map {
                PlaceResult(
                    listOfNotNull(it.locality ?: it.featureName, it.countryName).joinToString("، "),
                    it.latitude,
                    it.longitude
                )
            }
        }.getOrDefault(emptyList())
    }
}
