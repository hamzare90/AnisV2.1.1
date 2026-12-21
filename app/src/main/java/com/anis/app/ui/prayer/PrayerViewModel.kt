package com.anis.app.ui.prayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.anis.app.AnisApp
import com.anis.app.alarm.ExactAlarm
import com.anis.app.core.Prayer
import com.anis.app.data.prayer.LocationUseCase
import com.anis.app.data.prayer.PlaceResult
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.prayer.PrayerTimes
import com.anis.app.data.prayer.prayerTimes
import com.anis.app.data.settings.SettingsRepository
import com.anis.app.ui.secondTicks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime

/**
 * Everything the Prayer screen draws. One state flow, one class: the times, the countdown, the method
 * and its offsets, the alarm permission, and the transient state of a city search.
 */
data class PrayerUiState(
    val loading: Boolean = true,
    val times: PrayerTimes = PrayerTimes.Empty,
    /** False when Android would fire the adhan inexactly, which is the one thing to offer to fix. */
    val exactAlarmAllowed: Boolean = true,
    val query: String = "",
    val results: List<PlaceResult> = emptyList(),
    val searching: Boolean = false,
    val locating: Boolean = false,
    val locationFailed: Boolean = false
)

class PrayerViewModel(
    private val settings: SettingsRepository,
    private val repo: PrayerRepository,
    private val location: LocationUseCase,
    private val exactAlarmAllowed: () -> Boolean,
    /** Re-books the alarms: a changed method or offset moves every prayer time. */
    private val onTimesChanged: suspend () -> Unit,
    clock: () -> ZonedDateTime = { ZonedDateTime.now() },
    ticks: Flow<ZonedDateTime> = secondTicks(clock)
) : ViewModel() {

    /** The part of the state the user changes directly, kept apart from what the clock derives. */
    private data class Interactive(
        val query: String = "",
        val results: List<PlaceResult> = emptyList(),
        val searching: Boolean = false,
        val locating: Boolean = false,
        val locationFailed: Boolean = false
    )

    private val interactive = MutableStateFlow(Interactive())
    private val alarm = MutableStateFlow(exactAlarmAllowed())

    val state: StateFlow<PrayerUiState> =
        combine(settings.settings, ticks, interactive, alarm) { s, now, ui, alarmOk ->
            PrayerUiState(
                loading = false,
                times = prayerTimes(s, now, repo),
                exactAlarmAllowed = alarmOk,
                query = ui.query,
                results = ui.results,
                searching = ui.searching,
                locating = ui.locating,
                locationFailed = ui.locationFailed
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PrayerUiState()
        )

    /** The screen asks for this after the permission dialog closes, and whenever it resumes. */
    fun refreshExactAlarm() {
        alarm.value = exactAlarmAllowed()
    }

    fun setMethod(key: String) {
        viewModelScope.launch {
            settings.setMethod(key)
            onTimesChanged()
        }
    }

    fun setHanafi(hanafi: Boolean) {
        viewModelScope.launch {
            settings.setHanafi(hanafi)
            onTimesChanged()
        }
    }

    /** Minutes to add to one prayer. Zero removes the entry, which is how "reset" works. */
    fun shiftOffset(prayer: Prayer, by: Int) {
        val current = state.value.times.offsets[prayer.key] ?: 0
        setOffset(prayer, current + by)
    }

    fun setOffset(prayer: Prayer, minutes: Int) {
        val clamped = minutes.coerceIn(-MINUTES_LIMIT, MINUTES_LIMIT)
        viewModelScope.launch {
            settings.setPrayerOffset(prayer.key, clamped)
            onTimesChanged()
        }
    }

    fun onQueryChange(value: String) {
        interactive.update { it.copy(query = value) }
    }

    fun search() {
        val q = interactive.value.query.trim()
        if (q.isEmpty()) return
        interactive.update { it.copy(searching = true, results = emptyList()) }
        viewModelScope.launch {
            val found = runCatching { location.searchPlaces(q) }.getOrDefault(emptyList())
            interactive.update { it.copy(searching = false, results = found) }
        }
    }

    fun savePlace(place: PlaceResult) {
        viewModelScope.launch {
            runCatching { location.saveManual(place) }
            interactive.update { it.copy(query = "", results = emptyList(), locationFailed = false) }
            refreshExactAlarm()
        }
    }

    /** The screen has already obtained the location permission by the time this is called. */
    fun detectLocation() {
        if (interactive.value.locating) return
        interactive.update { it.copy(locating = true, locationFailed = false) }
        viewModelScope.launch {
            val ok = runCatching { location.detectAndSave() }.getOrDefault(false)
            interactive.update { it.copy(locating = false, locationFailed = !ok) }
            if (ok) refreshExactAlarm()
        }
    }

    companion object {
        /** Ten hours either way: far more than any city needs, small enough to catch a stray tap. */
        const val MINUTES_LIMIT = 600

        fun factory(app: AnisApp): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PrayerViewModel(
                    settings = app.settings,
                    repo = app.prayerRepo,
                    location = app.locationUseCase,
                    exactAlarmAllowed = { ExactAlarm.allowed(app) },
                    onTimesChanged = { runCatching { app.adhanScheduler.rescheduleAll() } }
                )
            }
        }
    }
}
