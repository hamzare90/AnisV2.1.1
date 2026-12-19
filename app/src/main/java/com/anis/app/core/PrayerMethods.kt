package com.anis.app.core

/** The calculation methods the adhan library supports, with a readable name in both languages. */
object PrayerMethods {

    private val labels = linkedMapOf(
        "MUSLIM_WORLD_LEAGUE" to ("رابطة العالم الإسلامي" to "Muslim World League"),
        "EGYPTIAN" to ("الهيئة المصرية العامة للمساحة" to "Egyptian General Authority"),
        "KARACHI" to ("جامعة العلوم الإسلامية بكراتشي" to "University of Karachi"),
        "UMM_AL_QURA" to ("أم القرى" to "Umm al-Qura"),
        "DUBAI" to ("دبي" to "Dubai"),
        "MOON_SIGHTING_COMMITTEE" to ("لجنة رؤية الهلال" to "Moonsighting Committee"),
        "NORTH_AMERICA" to ("الجمعية الإسلامية لأمريكا الشمالية" to "ISNA (North America)"),
        "KUWAIT" to ("الكويت" to "Kuwait"),
        "QATAR" to ("قطر" to "Qatar"),
        "SINGAPORE" to ("سنغافورة" to "Singapore"),
        "OTHER" to ("حسب الطلب" to "Custom")
    )

    val keys: List<String> = labels.keys.toList()

    fun label(key: String, arabic: Boolean): String {
        val pair = labels[key] ?: labels.getValue("MUSLIM_WORLD_LEAGUE")
        return if (arabic) pair.first else pair.second
    }
}
