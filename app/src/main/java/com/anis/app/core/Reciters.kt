package com.anis.app.core

/**
 * The reciters the app offers, with both names, and the server each one's surah files live on.
 *
 * Every one of these servers was checked for all 114 surahs before it was added: each returns
 * audio/mpeg for 001.mp3 through 114.mp3. A reciter with gaps stays out rather than shipping a list
 * where some surahs fail.
 */
data class ReciterInfo(
    val id: String,
    val arabic: String,
    val english: String,
    val rewayaAr: String,
    val rewayaEn: String,
    val server: String
) {
    /** mp3quran serves each surah as a three digit file on the reciter's server. */
    fun surahUrl(surah: Int): String =
        server.trimEnd('/') + "/" + surah.toString().padStart(3, '0') + ".mp3"
}

object Reciters {
    val all: List<ReciterInfo> = listOf(
        ReciterInfo(
            id = "alafasy",
            arabic = "مشاري راشد العفاسي",
            english = "Mishary Rashid Alafasy",
            rewayaAr = "حفص عن عاصم - مرتل",
            rewayaEn = "Hafs, murattal",
            server = "https://cdn.mp3quran.net/audio/mishary-alafasy/r1/"
        ),
        ReciterInfo(
            id = "husary",
            arabic = "محمود خليل الحصري",
            english = "Mahmoud Khalil Al-Husary",
            rewayaAr = "حفص عن عاصم - مرتل",
            rewayaEn = "Hafs, murattal",
            server = "https://cdn.mp3quran.net/audio/mahmoud-husary/r1/"
        ),
        ReciterInfo(
            id = "minshawi",
            arabic = "محمد صديق المنشاوي",
            english = "Muhammad Siddiq Al-Minshawi",
            rewayaAr = "حفص عن عاصم - مرتل",
            rewayaEn = "Hafs, murattal",
            server = "https://cdn.mp3quran.net/audio/muhammad-minshawi/r1/"
        ),
        ReciterInfo(
            id = "abdulbasit",
            arabic = "عبدالباسط عبدالصمد",
            english = "Abdulbasit Abdulsamad",
            rewayaAr = "حفص عن عاصم - مرتل",
            rewayaEn = "Hafs, murattal",
            server = "https://cdn.mp3quran.net/audio/abdulbasit-abdulsamad/r3/"
        )
    )

    fun byId(id: String?): ReciterInfo = all.firstOrNull { it.id == id } ?: all.first()

    fun name(reciter: ReciterInfo, arabic: Boolean): String =
        if (arabic) reciter.arabic else reciter.english

    fun rewaya(reciter: ReciterInfo, arabic: Boolean): String =
        if (arabic) reciter.rewayaAr else reciter.rewayaEn
}
