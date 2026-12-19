package com.anis.app.data.prayer

import com.anis.app.data.settings.SettingsRepository

/**
 * One place that changes the saved location, so every caller reschedules the alarms the same way.
 * The reschedule hook is filled in by the app once the alarm scheduler exists (phase 5).
 */
class LocationUseCase(
    private val provider: LocationProvider,
    private val settings: SettingsRepository
) {
    /** Called after the location changes. */
    var onLocationChanged: (suspend () -> Unit)? = null

    suspend fun detectAndSave(): Boolean {
        val loc = provider.current() ?: return false
        val city = provider.cityName(loc.latitude, loc.longitude)
        settings.setLocation(loc.latitude, loc.longitude, city)
        onLocationChanged?.invoke()
        return true
    }

    suspend fun saveManual(place: PlaceResult) {
        settings.setLocation(place.lat, place.lon, place.name)
        onLocationChanged?.invoke()
    }

    suspend fun searchPlaces(query: String): List<PlaceResult> = provider.search(query)
}
