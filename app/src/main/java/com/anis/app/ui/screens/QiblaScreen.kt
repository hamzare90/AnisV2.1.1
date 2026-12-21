package com.anis.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anis.app.AnisApp
import com.anis.app.R
import com.anis.app.ui.components.BottomContentPadding
import com.anis.app.core.Qibla
import com.anis.app.data.settings.UserSettings
import com.anis.app.ui.theme.AnisTheme
import kotlin.math.roundToInt
import androidx.compose.ui.res.painterResource
import com.anis.app.ui.icons.AnisIcons
import com.anis.app.ui.icons.anisPainter

/**
 * The qibla compass. The ring turns with the phone so north stays north, and the gold marker sits at
 * the bearing to the Kaaba from the saved coordinates. Without a magnetometer it still shows the
 * bearing in degrees and the direction relative to north, so the screen is useful on its own.
 */
@Composable
fun QiblaScreen(app: AnisApp, onBack: () -> Unit) {
    val c = AnisTheme.colors
    val arabic = com.anis.app.core.rememberIsArabic()
    val ctx = LocalContext.current
    val settings by app.settings.settings.collectAsState(initial = UserSettings())
    var heading by remember { mutableStateOf<Float?>(null) }

    DisposableEffect(Unit) {
        val manager = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val listener = object : SensorEventListener {
            private val rotation = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotation, event.values)
                SensorManager.getOrientation(rotation, orientation)
                heading = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { manager.unregisterListener(listener) }
    }

    val lat = settings.latitude
    val lon = settings.longitude
    val bearing = if (lat != null && lon != null) Qibla.bearing(lat, lon) else null
    val facing = bearing != null && heading != null && Qibla.isFacing(heading!!.toDouble(), lat!!, lon!!)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("qibla_root")
    ) {
        Spacer(Modifier.height(40.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = anisPainter(AnisIcons.Back),
                contentDescription = stringResource(R.string.quran_back),
                modifier = Modifier.size(24.dp).clickable(onClick = onBack).testTag("qibla_back")
            )
            Spacer(Modifier.size(12.dp))
            Text(stringResource(R.string.qibla_title), style = MaterialTheme.typography.headlineMedium, color = c.gold)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = settings.city ?: stringResource(R.string.prayer_no_city),
            fontSize = 12.sp,
            color = c.textSecondary
        )
        Spacer(Modifier.height(BottomContentPadding))

        if (bearing == null) {
            Text(stringResource(R.string.qibla_needs_location), color = c.textSecondary)
            return@Column
        }

        Box(
            modifier = Modifier.fillMaxWidth().height(360.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(320.dp).testTag("qibla_dial")) {
                val radius = size.minDimension / 2f
                val centre = Offset(size.width / 2f, size.height / 2f)
                val ring = c.hairline
                drawCircle(color = ring, radius = radius, center = centre, style = Stroke(width = 4f))
                drawCircle(
                    color = c.surfaceElevated,
                    radius = radius - 26f,
                    center = centre,
                    style = Stroke(width = 2f)
                )
                rotate(degrees = -(heading ?: 0f), pivot = centre) {
                    // Cardinal labels turn with the ring, so north is where north is.
                    val paint = android.graphics.Paint().apply {
                        color = c.textSecondary.toArgb()
                        textSize = 34f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isAntiAlias = true
                    }
                    // Arabic interface, Arabic dial: ش/ق/ج/غ are the compass letters in Arabic.
                    val cardinals = if (arabic) {
                        listOf("ش" to 0f, "ق" to 90f, "ج" to 180f, "غ" to 270f)
                    } else {
                        listOf("N" to 0f, "E" to 90f, "S" to 180f, "W" to 270f)
                    }
                    cardinals.forEach { (label, deg) ->
                        val rad = Math.toRadians(deg.toDouble() - 90.0)
                        val x = centre.x + ((radius - 54f) * kotlin.math.cos(rad)).toFloat()
                        val y = centre.y + ((radius - 54f) * kotlin.math.sin(rad)).toFloat() + 12f
                        drawContext.canvas.nativeCanvas.drawText(label, x, y, paint)
                    }
                    // The Kaaba marker.
                    val rad = Math.toRadians(bearing - 90.0)
                    val marker = Offset(
                        centre.x + ((radius - 26f) * kotlin.math.cos(rad)).toFloat(),
                        centre.y + ((radius - 26f) * kotlin.math.sin(rad)).toFloat()
                    )
                    drawCircle(color = Color(0xFFD9B45B), radius = 8f, center = marker)
                    drawLine(
                        color = Color(0xFFD9B45B),
                        start = centre,
                        end = marker,
                        strokeWidth = 7f
                    )
                    // A solid head: the needle is the one thing on this screen that carries meaning.
                    val dx = marker.x - centre.x
                    val dy = marker.y - centre.y
                    val len = kotlin.math.hypot(dx, dy).coerceAtLeast(0.001f)
                    val ux = dx / len
                    val uy = dy / len
                    val tip = Offset(marker.x + ux * 20f, marker.y + uy * 20f)
                    val left = Offset(marker.x - uy * 13f, marker.y + ux * 13f)
                    val right = Offset(marker.x + uy * 13f, marker.y - ux * 13f)
                    drawPath(
                        path = Path().apply {
                            moveTo(tip.x, tip.y)
                            lineTo(left.x, left.y)
                            lineTo(right.x, right.y)
                            close()
                        },
                        color = Color(0xFFD9B45B)
                    )
                }
                // The pivot belongs to the needle, not a violet dot of its own.
                drawCircle(color = Color(0xFFD9B45B), radius = 10f, center = centre)
            }
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(R.string.qibla_bearing, String.format(java.util.Locale.ROOT, "%d", bearing.roundToInt())),
                fontSize = 15.sp,
                color = c.gold,
                modifier = Modifier.testTag("qibla_bearing")
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = when {
                    facing -> stringResource(R.string.qibla_facing)
                    heading == null -> stringResource(R.string.qibla_no_sensor)
                    else -> stringResource(R.string.qibla_turn, String.format(java.util.Locale.ROOT, "%d", Qibla.delta(heading!!.toDouble(), bearing).roundToInt()))
                },
                fontSize = 12.sp,
                color = if (facing) c.gold else c.textSecondary,
                modifier = Modifier.testTag("qibla_hint")
            )
        }
    }
}
