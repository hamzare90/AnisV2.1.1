package com.anis.app.data.prayer

import com.anis.app.core.PrayerMethods
import com.anis.app.core.PrayerTimeEntry
import com.anis.app.data.settings.UserSettings
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

/**
 * What the Home and Prayer screens show about the times: the day's entries, the next prayer and how
 * long is left. One shape for both screens, so the hero on Home and the list on Prayer can never
 * disagree about which prayer is next.
 */
data class PrayerTimes(
    val hasLocation: Boolean = false,
    val city: String? = null,
    val date: LocalDate? = null,
    val entries: List<PrayerTimeEntry> = emptyList(),
    val next: PrayerTimeEntry? = null,
    val nextIsTomorrow: Boolean = false,
    val remaining: Duration = Duration.ZERO,
    val method: String = PrayerMethods.MOROCCO_ESTIMATE,
    val offsets: Map<String, Int> = emptyMap(),
    val hanafi: Boolean = false,
    /** The instant this state was derived for, so a row can tell "passed" without reading the clock. */
    val now: ZonedDateTime? = null
) {
    companion object {
        val Empty = PrayerTimes()
    }
}

/**
 * Derives the state from the saved settings and one instant. Pure on purpose: the same settings and
 * the same instant always give the same state, which is what lets the countdown and the rollover past
 * Isha be tested without a screen, a clock or a device.
 */
fun prayerTimes(
    settings: UserSettings,
    now: ZonedDateTime,
    repo: PrayerRepository
): PrayerTimes {
    val entries = repo.forSettings(settings, now.toLocalDate(), now.zone)
    // Today's list ends at Isha. After Isha the next prayer is tomorrow's Fajr, and the repository
    // already looks one day ahead for it, so no rollover arithmetic lives here.
    val next = entries.firstOrNull { it.time.isAfter(now) } ?: repo.next(settings, now)
    val left = next?.let { Duration.between(now, it.time) }?.let { if (it.isNegative) Duration.ZERO else it }
    return PrayerTimes(
        hasLocation = settings.latitude != null && settings.longitude != null,
        city = settings.city,
        date = now.toLocalDate(),
        entries = entries,
        next = next,
        nextIsTomorrow = next != null && next.time.toLocalDate() != now.toLocalDate(),
        remaining = left ?: Duration.ZERO,
        method = settings.method,
        offsets = settings.prayerOffsets,
        hanafi = settings.hanafi,
        now = now
    )
}
