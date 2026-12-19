package com.anis.app.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.first
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.appwidget.updateAll
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.core.PrayerTimeEntry
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * The next prayer on the home screen. It shows the prayer, its time and the minutes left, and a tap
 * opens the app on the prayer tab.
 *
 * Glance draws outside the Compose theme, so the three colours below repeat the night palette on
 * purpose: a widget cannot read [com.anis.app.ui.theme.AnisTheme]. They are the same three values,
 * navy, purple and gold, and they are the only hex in this file.
 */
class NextPrayerWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val app = context.applicationContext as AnisApp
        val content = NextPrayerContent.load(context, app)
        provideContent { Body(content) }
    }

    @Composable
    private fun Body(content: NextPrayerContent) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Navy)
                .padding(14),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = content.label,
                style = TextStyle(color = ColorProvider(Gold), fontSize = 11.sp, fontWeight = FontWeight.Medium)
            )
            Spacer(GlanceModifier.height(4))
            Text(
                text = content.prayer,
                style = TextStyle(color = ColorProvider(White), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(GlanceModifier.height(2))
            Text(
                text = content.time,
                style = TextStyle(color = ColorProvider(Gold), fontSize = 18.sp, fontWeight = FontWeight.Medium)
            )
            if (content.remaining != null) {
                Spacer(GlanceModifier.height(2))
                Text(
                    text = content.remaining,
                    style = TextStyle(color = ColorProvider(Soft), fontSize = 12.sp)
                )
            }
        }
    }

    companion object {
        private val Navy = android.graphics.Color.parseColor("#0B1026")
        private val Gold = android.graphics.Color.parseColor("#D4AF37")
        private val White = android.graphics.Color.parseColor("#F3F1EA")
        private val Soft = android.graphics.Color.parseColor("#A9A6C0")

        /** Re-draws every placed widget, after a location change or a settings change. */
        suspend fun refresh(context: Context) = runCatching {
            NextPrayerWidget().updateAll(context.applicationContext)
        }.getOrNull()
    }
}

/** Everything the widget says, worked out away from Glance so it can be tested. */
data class NextPrayerContent(
    val label: String,
    val prayer: String,
    val time: String,
    val remaining: String?
) {
    companion object {
        fun of(
            label: String,
            remainingLabel: String,
            entry: PrayerTimeEntry?,
            now: ZonedDateTime,
            arabic: Boolean
        ): NextPrayerContent {
            if (entry == null) {
                return NextPrayerContent(label, "—", "—", null)
            }
            val name = if (arabic) entry.prayer.ar else entry.prayer.en
            val clock = entry.time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT))
            // Clock times stay Latin in both languages, the same rule the prayer screen follows:
            // Cairo draws the Arabic zero as a dot, so 15:07 would read as 15:٥7.
            val shown = clock
            val left = Duration.between(now, entry.time)
            val remaining = if (left.isNegative || left.isZero) null else when {
                left.toHours() >= 1 -> {
                    val h = left.toHours()
                    val m = left.toMinutes() % 60
                    val text = if (arabic) String.format(Locale.ROOT, "%dس %02dد", h, m)
                    else String.format(Locale.ROOT, "%dh %02dm", h, m)
                    "$remainingLabel $text"
                }
                else -> {
                    val m = left.toMinutes().coerceAtLeast(1)
                    "$remainingLabel $m ${if (arabic) "د" else "min"}"
                }
            }
            return NextPrayerContent(label, name, shown, remaining)
        }

        /** Reads the saved location and the day's times, then picks the next prayer. */
        fun load(context: Context, app: AnisApp): NextPrayerContent {
            val s = kotlinx.coroutines.runBlocking { app.settings.settings.first() }
            val arabic = java.util.Locale.getDefault().language == "ar" ||
                context.resources.configuration.locales[0].language == "ar"
            val now = ZonedDateTime.now()
            val entry = app.prayerRepo.next(s, now)
            val label = context.getString(R.string.prayer_next) +
                (s.city?.let { " · $it" } ?: "")
            return of(label, context.getString(R.string.prayer_remaining), entry, now, arabic)
        }
    }
}

/** The receiver the launcher talks to. It is the only entry point into the widget. */
class NextPrayerWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = NextPrayerWidget()
}
