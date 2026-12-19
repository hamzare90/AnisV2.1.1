package com.anis.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.anis.app.data.adhkar.AdhkarCategories
import com.anis.app.data.adhkar.AdhkarRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/** Reads the bundled asset the way the app does. */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AdhkarRepositoryTest {

    private val ctx = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun everyCategoryHasDhikrWithATextAndACount() {
        val all = AdhkarRepository.parse(
            ctx.assets.open(AdhkarRepository.ASSET).bufferedReader().use { it.readText() }
        )
        assertEquals(26, all.size)
        assertEquals("ids are unique", all.size, all.map { it.id }.toSet().size)
        assertTrue("every dhikr has text", all.all { it.text.isNotBlank() })
        assertTrue("every dhikr has a count", all.all { it.count >= 1 })
        AdhkarCategories.all.forEach { (key, _, _) ->
            assertTrue("category $key is empty", all.any { it.category == key })
        }
        // The well-known 33/33/33 after the prayer is there.
        assertTrue(all.any { it.category == "after_prayer" && it.count == 33 })
        // The morning and evening sets both carry the 100x tasbih.
        assertTrue(all.any { it.category == "morning" && it.count == 100 })
        assertTrue(all.any { it.category == "evening" && it.count == 100 })
    }

    @Test
    fun aBrokenEntryIsSkippedRatherThanCrashing() {
        val parsed = AdhkarRepository.parse(
            """[{"id":1,"category":"morning","text":"a","count":2},{"id":2,"category":"morning","text":"  ","count":1}]"""
        )
        assertEquals(1, parsed.size)
        assertEquals(2, parsed.first().count)
    }
}
