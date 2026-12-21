package com.anis.app.data.prayer

import com.anis.app.core.Prayer
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.data.settings.UserSettings
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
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
        zone: ZoneId = ZoneId.systemDefault(),
        offsets: Map<String, Int> = emptyMap()
    ): List<PrayerTimeEntry> {
        val key = "$date|$lat|$lon|$method|$hanafi|$zone|$offsets"
        cache[key]?.let { return it }
        if (cache.size > 30) cache.clear()

        // The Moroccan estimate is an angle pair, not a library preset: 19 and 17 degrees, the angles
        // the ministry's tables are built on. Everything else comes from the library's own presets.
        val params = if (method == com.anis.app.core.PrayerMethods.MOROCCO_ESTIMATE) {
            CalculationParameters(19.0, 17.0)
        } else {
            runCatching { CalculationMethod.valueOf(method).parameters }
                .getOrDefault(CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters)
        }
        params.madhab = if (hanafi) Madhab.HANAFI else Madhab.SHAFI
        val pt = PrayerTimes(
            Coordinates(lat, lon),
            DateComponents(date.year, date.monthValue, date.dayOfMonth),
            params
        )
        fun Date.atZone(): ZonedDateTime = ZonedDateTime.ofInstant(toInstant(), zone)
        // One place applies the user's per-prayer offsets, so the screen and the alarm always agree:
        // both read these entries.
        // Truncated to the second: the library's conversion to a Date leaves a millisecond or two of
        // noise on the same input, and two independently computed lists then disagree on equality,
        // which is how a row decides whether it is the next prayer. A prayer time has no use for
        // milliseconds, so they are dropped here and every caller sees the same instant.
        fun entry(prayer: Prayer, at: ZonedDateTime) =
            PrayerTimeEntry(
                prayer,
                at.plusMinutes((offsets[prayer.key] ?: 0).toLong()).truncatedTo(ChronoUnit.SECONDS)
            )
        val list = listOf(
            entry(Prayer.FAJR, pt.fajr.atZone()),
            entry(Prayer.SUNRISE, pt.sunrise.atZone()),
            entry(Prayer.DHUHR, pt.dhuhr.atZone()),
            entry(Prayer.ASR, pt.asr.atZone()),
            entry(Prayer.MAGHRIB, pt.maghrib.atZone()),
            entry(Prayer.ISHA, pt.isha.atZone())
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
        return timesFor(date, lat, lon, s.method, s.hanafi, zone, s.prayerOffsets)
    }

    /** The next prayer, looking into tomorrow once today's Isha has passed. */
    fun next(s: UserSettings, now: ZonedDateTime): PrayerTimeEntry? {
        val today = now.toLocalDate()
        return (0L..1L)
            .flatMap { forSettings(s, today.plusDays(it), now.zone) }
            .firstOrNull { it.time.isAfter(now) }
    }
}
