package com.anis.app

import androidx.compose.ui.graphics.Color
import com.anis.app.ui.theme.AnisColors
import com.anis.app.ui.theme.AnisDark
import com.anis.app.ui.theme.AnisLight
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Contrast, computed rather than eyeballed: every text pair has to clear 4.5:1 and every icon or
 * non-text mark 3:1, in both themes. A palette change that breaks either one fails the build.
 */
class ContrastTest {

    private fun luminance(c: Color): Double {
        fun channel(v: Float): Double {
            val s = v.toDouble()
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }

    private fun ratio(a: Color, b: Color): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun assertText(name: String, fg: Color, bg: Color) {
        val r = ratio(fg, bg)
        assertTrue("$name is %.2f:1, below 4.5:1".format(r), r >= 4.5)
    }

    private fun assertMark(name: String, fg: Color, bg: Color) {
        val r = ratio(fg, bg)
        assertTrue("$name is %.2f:1, below 3:1".format(r), r >= 3.0)
    }

    private fun checkAll(theme: String, c: AnisColors) {
        assertText("$theme primary text on background", c.textPrimary, c.background)
        assertText("$theme primary text on surface", c.textPrimary, c.surface)
        assertText("$theme primary text on elevated surface", c.textPrimary, c.surfaceElevated)
        assertText("$theme secondary text on background", c.textSecondary, c.background)
        assertText("$theme secondary text on surface", c.textSecondary, c.surface)
        assertText("$theme gold on background", c.gold, c.background)
        assertText("$theme gold on surface", c.gold, c.surface)
        assertText("$theme gold on the selected pill", c.gold, c.purpleDeep)
        assertText("$theme text on the accent fill", c.onAccent, c.gold)
        assertMark("$theme icon on background", c.textSecondary, c.background)
        assertMark("$theme gold icon on the nav fill", c.gold, c.navFill)
        assertMark("$theme accent on the nav fill", c.purple, c.navFill)
    }

    @Test
    fun darkThemePasses() = checkAll("dark", AnisDark)

    @Test
    fun lightThemePasses() = checkAll("light", AnisLight)

    @Test
    fun theTwoThemesAreActuallyDifferent() {
        assertTrue(AnisDark.background != AnisLight.background)
        assertTrue(AnisDark.gold != AnisLight.gold)
    }
}
