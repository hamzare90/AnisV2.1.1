package com.anis.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * The service references R.raw.adhan and R.raw.adhan_fajr directly, so a missing file fails the
 * build; this also fails if either is a stub, which a placeholder or a bad copy would be.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class AdhanAudioTest {

    @Test
    fun bothRecordingsArePresentAndAreRealMp3s() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val files = listOf(R.raw.adhan to "adhan.mp3", R.raw.adhan_fajr to "adhan_fajr.mp3")
        files.forEach { (id, name) ->
            val descriptor = ctx.resources.openRawResourceFd(id)
            val length = descriptor.use { it.length }
            assertTrue("$name is only $length bytes, expected a full recording", length > 500_000)

            ctx.resources.openRawResource(id).use { input ->
                val head = ByteArray(3)
                assertTrue("$name is empty", input.read(head) == 3)
                val isId3 = head[0] == 'I'.code.toByte() && head[1] == 'D'.code.toByte() && head[2] == '3'.code.toByte()
                val isFrameSync = (head[0].toInt() and 0xFF) == 0xFF && (head[1].toInt() and 0xE0) == 0xE0
                assertTrue("$name does not look like an MP3 (first bytes ${head.joinToString()})", isId3 || isFrameSync)
            }
        }
    }
}
