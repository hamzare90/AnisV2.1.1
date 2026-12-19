package com.anis.app.core

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.anis.app.R

/**
 * Which language the app is actually showing.
 *
 * Not the device locale: the app's default resources are Arabic, so a French or Spanish phone sees
 * Arabic screens while the device locale says "fr". Reading the loaded resources is the only way to
 * know what the user is looking at, and it is what keeps English branch strings off an Arabic screen.
 */
object Language {
    fun isArabic(context: Context): Boolean = context.resources.getBoolean(R.bool.is_arabic)

    /** Arabic is the language the user reads, wherever it came from. */
    fun isArabic(locale: java.util.Locale): Boolean = locale.language == "ar"
}

@Composable
fun rememberIsArabic(): Boolean = Language.isArabic(LocalContext.current)
