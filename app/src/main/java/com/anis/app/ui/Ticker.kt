package com.anis.app.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.time.ZonedDateTime

/**
 * One emission per second, starting immediately.
 *
 * A ViewModel owns its own ticker and collects it only while its screen is subscribed, so the clock
 * that drives a countdown stops when nobody is looking at it. The clock is a parameter so a test can
 * step time instead of waiting for it.
 *
 * The wait runs on a background dispatcher on purpose. A repeating delay on the main looper never lets
 * the looper go quiet, so anything that waits for the app to be idle (Compose's own test harness, an
 * Espresso check, the system's ANR heuristics on a busy device) would wait forever. Here the state
 * still reaches the screen on the main thread; only the waiting happens off it.
 */
fun secondTicks(clock: () -> ZonedDateTime = { ZonedDateTime.now() }): Flow<ZonedDateTime> = flow {
    while (true) {
        emit(clock())
        delay(1_000)
    }
}.flowOn(Dispatchers.Default)
