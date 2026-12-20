package com.anis.app.core

import com.anis.app.data.settings.SettingsRepository

/**
 * Where playback should start.
 *
 * A saved position belongs to one recording: the same surah takes different time in different
 * recitations, and a seek into another recording would land somewhere arbitrary. So the position is
 * looked up by reciter and surah together, and switching reciter starts the surah from the beginning
 * rather than pretending the timestamp transfers.
 */
object Resume {

    fun startAt(positions: Map<String, Long>, reciterId: String, surah: Int): Long =
        positions[SettingsRepository.resumeKey(reciterId, surah)] ?: 0L

    /** True when the continue point belongs to this recording, so it can be offered as "resume". */
    fun continues(positions: Map<String, Long>, reciterId: String, surah: Int): Boolean =
        startAt(positions, reciterId, surah) > 0L
}
