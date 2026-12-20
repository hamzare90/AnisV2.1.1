package com.anis.app.core

/** The calculation methods the adhan library supports, with a readable name in both languages. */
object PrayerMethods {

    /**
     * The estimate the app ships for Morocco: the angles the Habous ministry's tables are built on
     * (Fajr 19°, Isha 17°), computed here rather than copied from their published timetable.
     *
     * It is labelled as an estimate on purpose. The ministry publishes city tables, and a bare angle
     * pair differs from those tables by margins, rounding and each city's horizon; until this app is
     * checked against a real table for each city it serves, the honest name is "estimate", with the
     * per-prayer offsets below to tune it.
     */
    const val MOROCCO_ESTIMATE = "MOROCCO_ESTIMATE"

    private val labels = linkedMapOf(
        MOROCCO_ESTIMATE to ("تقدير المغرب: زوايا 19°/17°" to "Morocco estimate: 19°/17° angles"),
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
