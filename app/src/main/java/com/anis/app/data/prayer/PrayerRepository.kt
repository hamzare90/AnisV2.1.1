package com.anis.app.data.prayer

import com.anis.app.core.Prayer
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.data.settings.UserSettings
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Date
import java.util.concurrent.ConcurrentHashMap

/**
 * Prayer times computed on the device from the coordinates. Nothing here touches the network: the
 * same numbers come out in flight mode.
 */
class PrayerRepository {

    private val cache = ConcurrentHashMap<String, List<PrayerTimeEntry>>()

    fun timesFor(
        date: LocalDate,
        lat: Double,
        lon: Double,
        method: String,
        hanafi: Boolean,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<PrayerTimeEntry> {
        val key = "$date|$lat|$lon|$method|$hanafi|$zone"
        cache[key]?.let { return it }
        if (cache.size > 30) cache.clear()

        val params = runCatching { CalculationMethod.valueOf(method).parameters }
            .getOrDefault(CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters)
        params.madhab = if (hanafi) Madhab.HANAFI else Madhab.SHAFI
        val pt = PrayerTimes(
            Coordinates(lat, lon),
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            params
        )
        fun Date.atZone(): ZonedDateTime = ZonedDateTime.ofInstant(toInstant(), zone)
        val list = listOf(
            PrayerTimeEntry(Prayer.FAJR, pt.fajr.atZone()),
            PrayerTimeEntry(Prayer.SUNRISE, pt.sunrise.atZone()),
            PrayerTimeEntry(Prayer.DHUHR, pt.dhuhr.atZone()),
            PrayerTimeEntry(Prayer.ASR, pt.asr.atZone()),
            PrayerTimeEntry(Prayer.MAGHRIB, pt.maghrib.atZone()),
            PrayerTimeEntry(Prayer.ISHA, pt.isha.atZone())
        )
        cache[key] = list
        return list
    }

    /** Today's times for the saved location, or an empty list when no location is saved yet. */
    fun forSettings(
        s: UserSettings,
        date: LocalDate,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<PrayerTimeEntry> {
        val lat = s.latitude ?: return emptyList()
        val lon = s.longitude ?: return emptyList()
        return timesFor(date, lat, lon, s.method, s.hanafi, zone)
    }

    /** The next prayer, looking into tomorrow once today's Isha has passed. */
    fun next(s: UserSettings, now: ZonedDateTime): PrayerTimeEntry? {
        val today = now.toLocalDate()
        return (0L..1L)
            .flatMap { forSettings(s, today.plusDays(it), now.zone) }
            .firstOrNull { it.time.isAfter(now) }
    }
}
