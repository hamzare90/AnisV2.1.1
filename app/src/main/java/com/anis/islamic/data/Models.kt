package com.anis.islamic.data

/** One reciter as mp3quran returns it, with the editions (moshafs) they recite. */
data class Reciter(
    val id: Int,
    val name: String,
    val letter: String,
    val moshafs: List<Moshaf>
)

data class Moshaf(
    val id: Int,
    val name: String,
    val server: String,
    val surahTotal: Int,
    val surahList: List<Int>
) {
    /** mp3quran serves every surah as a three digit file on the moshaf server. */
    fun surahUrl(surahNumber: Int): String =
        server.trimEnd('/') + "/" + surahNumber.toString().padStart(3, '0') + ".mp3"
}

data class Track(
    val surahNumber: Int,
    val surahName: String,
    val reciterName: String,
    val url: String
)

data class PrayerTimes(
    val city: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
) {
    fun asList(): List<Pair<String, String>> = listOf(
        "fajr" to fajr,
        "sunrise" to sunrise,
        "dhuhr" to dhuhr,
        "asr" to asr,
        "maghrib" to maghrib,
        "isha" to isha
    )
}
