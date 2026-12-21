package com.anis.app.core

/**
 * Every source the app ships or depends on, with its licence and a link.
 *
 * No personal names: the app credits projects and licences, not people. Where a licence requires a
 * copyright notice, that notice travels with the material in assets/licenses and in docs/, which is
 * where the law wants it, rather than in this list.
 */
data class LicenceEntry(
    val nameAr: String,
    val nameEn: String,
    val licence: String,
    val url: String,
    val noteAr: String? = null,
    val noteEn: String? = null
) {
    fun name(arabic: Boolean) = if (arabic) nameAr else nameEn
    fun note(arabic: Boolean) = if (arabic) noteAr else noteEn
}

object Licences {

    val all: List<LicenceEntry> = listOf(
        LicenceEntry(
            nameAr = "نص المصحف العثماني",
            nameEn = "Uthmani Quran text",
            licence = "Tanzil terms",
            url = "https://tanzil.net",
            noteAr = "يُستخدم دون تعديل",
            noteEn = "Used unmodified"
        ),
        LicenceEntry(
            nameAr = "التلاوات",
            nameEn = "Recitations",
            licence = "mp3quran.net public API",
            url = "https://mp3quran.net",
            noteAr = "تُبث وتُنزَّل من خوادمهم مباشرة",
            noteEn = "Streamed and downloaded from their own servers"
        ),
        LicenceEntry(
            nameAr = "تسجيل الأذان",
            nameEn = "Adhan recording",
            licence = "CC0 1.0",
            url = "https://commons.wikimedia.org",
            noteAr = "لا يلزم ذكر أحد",
            noteEn = "No attribution required"
        ),
        LicenceEntry(
            nameAr = "خطوط التطبيق",
            nameEn = "App fonts",
            licence = "SIL OFL 1.1",
            url = "https://openfontlicense.org",
            // The family names stay Latin and separated, so an Arabic row cannot mangle them with bidi.
            noteAr = "Cairo · Amiri · Amiri Quran — نص الرخصة داخل التطبيق",
            noteEn = "Cairo · Amiri · Amiri Quran — licence text shipped in the app"
        ),
        LicenceEntry(
            // A middle dot, not the Arabic "و": a waw between two Latin runs renders as one word
            // ("AndroidXg Jetpack Compose" on screen).
            nameAr = "Jetpack Compose · AndroidX",
            nameEn = "Jetpack Compose and AndroidX",
            licence = "Apache 2.0",
            url = "https://developer.android.com/jetpack/androidx"
        ),
        LicenceEntry(
            nameAr = "AndroidX Media3",
            nameEn = "AndroidX Media3",
            licence = "Apache 2.0",
            url = "https://developer.android.com/media/media3"
        ),
        LicenceEntry(
            nameAr = "Kotlin",
            nameEn = "Kotlin",
            licence = "Apache 2.0",
            url = "https://kotlinlang.org"
        ),
        LicenceEntry(
            nameAr = "مكتبة حساب المواقيت",
            nameEn = "Prayer times library",
            licence = "MIT",
            url = "https://github.com/batoulapps/adhan-java"
        ),
        LicenceEntry(
            nameAr = "Glance (ويدجت)",
            nameEn = "Glance (widget)",
            licence = "Apache 2.0",
            url = "https://developer.android.com/jetpack/androidx/releases/glance"
        ),
        LicenceEntry(
            nameAr = "DataStore",
            nameEn = "DataStore",
            licence = "Apache 2.0",
            url = "https://developer.android.com/topic/libraries/architecture/datastore"
        )
    )

    fun rows(arabic: Boolean): List<Pair<LicenceEntry, String>> = all.map { it to it.name(arabic) }
}
