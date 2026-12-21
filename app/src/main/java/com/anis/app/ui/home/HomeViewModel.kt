package com.anis.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.anis.app.AnisApp
import com.anis.app.data.prayer.PrayerRepository
import com.anis.app.data.prayer.PrayerTimes
import com.anis.app.data.prayer.prayerTimes
import com.anis.app.data.settings.SettingsRepository
import com.anis.app.ui.secondTicks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.ZonedDateTime

/** What the Home screen shows about prayer: the next prayer, how long is left, and today's times. */
data class HomeUiState(
    val loading: Boolean = true,
    val times: PrayerTimes = PrayerTimes.Empty
)

class HomeViewModel(
    settings: SettingsRepository,
    repo: PrayerRepository,
    clock: () -> ZonedDateTime = { ZonedDateTime.now() },
    ticks: Flow<ZonedDateTime> = secondTicks(clock)
) : ViewModel() {

    val state: StateFlow<HomeUiState> = combine(settings.settings, ticks) { s, now ->
        HomeUiState(loading = false, times = prayerTimes(s, now, repo))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    companion object {
        fun factory(app: AnisApp): ViewModelProvider.Factory = viewModelFactory {
            initializer { HomeViewModel(app.settings, app.prayerRepo) }
        }
    }
}
