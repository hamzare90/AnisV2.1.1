package com.anis.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anis.app.ui.theme.AnisTheme
import kotlin.math.cos
import kotlin.math.sin

/**
 * The ground the app sits on: one gradient per theme, with a restrained khatam motif worked into it.
 *
 * The motif is eight-pointed stars on a half-offset grid, drawn as two overlapping squares each, at a
 * low alpha. It is drawn, not an asset, so it stays crisp at every density and can be repeated at any
 * size; it is also what the glass has to show through, which is why it is a real layer and not a
 * wallpaper baked into the cards.
 */
@Composable
fun AnisBackground(modifier: Modifier = Modifier) {
    val c = AnisTheme.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(c.background, c.backgroundBottom)))
    ) {
        AnisMotif(
            modifier = Modifier.fillMaxSize(),
            color = if (c.isDark) c.gold else c.gold,
            alpha = if (c.isDark) 0.10f else 0.13f
        )
        // A single soft lift at the top of the screen, so the ground is not one flat wash.
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (c.isDark) c.purple else c.gold).copy(alpha = if (c.isDark) 0.10f else 0.07f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.06f),
                    radius = size.width * 0.9f
                ),
                radius = size.width * 0.9f,
                center = Offset(size.width * 0.82f, size.height * 0.06f)
            )
        }
    }
}

/** The khatam grid on its own, so a card can carry the same texture where a real blur is unavailable. */
@Composable
fun AnisMotif(
    modifier: Modifier = Modifier,
    color: Color,
    alpha: Float,
    cell: Dp = 76.dp,
    strokeWidth: Dp = 1.dp
) {
    Canvas(modifier) {
        val step = cell.toPx()
        val radius = step * 0.30f
        val rows = (size.height / (step * 0.86f)).toInt() + 2
        val cols = (size.width / step).toInt() + 2
        val path = Path()
        val stroke = Stroke(width = strokeWidth.toPx())
        val paint = color.copy(alpha = alpha)
        for (r in -1..rows) {
            for (col in -1..cols) {
                val cx = col * step + if (r % 2 == 0) 0f else step / 2f
                val cy = r * step * 0.86f
                // Two squares, the second turned 45 degrees: the eight-pointed star.
                for (turn in intArrayOf(45, 90)) {
                    path.reset()
                    for (i in 0 until 4) {
                        val a = Math.toRadians((turn + i * 90).toDouble())
                        val x = cx + radius * cos(a).toFloat()
                        val y = cy + radius * sin(a).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path, paint, style = stroke)
                }
            }
        }
    }
}

/**
 * The glass itself. Above API 31 the motif behind the surface is really blurred, so the surface reads as
 * frosted; below it, where the platform has no backdrop blur, the same motif is drawn crisply inside the
 * surface at a lower alpha and a sheen is added. Both paths are deliberate: neither is a broken version
 * of the other.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(22.dp),
    glow: Boolean = true,
    content: @Composable () -> Unit
) {
    val c = AnisTheme.colors
    val blurAvailable = android.os.Build.VERSION.SDK_INT >= 31
    Box(
        modifier = modifier
            .then(if (glow) Modifier.shadow(16.dp, shape, clip = false, ambientColor = c.gold.copy(alpha = 0.5f), spotColor = c.gold.copy(alpha = 0.35f)) else Modifier)
            .clip(shape)
    ) {
        // The backdrop, seen through the glass.
        // A magnified, faint motif inside the pane: this is what makes a still read as glass, and it
        // is also the whole story on API 24-30 where there is no backdrop blur.
        AnisMotif(
            modifier = Modifier.matchParentSize(),
            color = c.gold,
            alpha = if (c.isDark) 0.07f else 0.10f,
            cell = 46.dp,
            strokeWidth = 1.dp
        )
        if (blurAvailable) {
            AnisMotif(
                modifier = Modifier.matchParentSize().blur(20.dp),
                color = c.gold,
                alpha = if (c.isDark) 0.14f else 0.18f,
                cell = 58.dp,
                strokeWidth = 3.dp
            )
        }
        // The tint, thin enough that the ground still shows through it, plus a lift: a pane catches
        // light, so it sits a step brighter than the ground behind it.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(c.glassFill.copy(alpha = if (c.isDark) 0.74f else 0.90f))
                .background(Color.White.copy(alpha = if (c.isDark) 0.055f else 0.22f))
        )
        // Sheen: light gathers at the top edge of a glass pane.
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (c.isDark) 0.10f else 0.42f),
                            Color.Transparent,
                            Color.Transparent
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(1.dp, if (c.isDark) c.glassBorder else c.hairline, shape)
        )
        content()
    }
}
