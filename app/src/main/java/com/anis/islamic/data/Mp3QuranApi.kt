package com.anis.islamic.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * mp3quran's public API. v4 is the current endpoint; if it fails for any reason the older v3
 * endpoint returns the same shape and is used instead.
 */
class Mp3QuranApi(private val client: OkHttpClient = defaultClient()) {

    companion object {
        private const val V4 = "https://mp3quran.net/api/v4/reciters?language=ar"
        private const val V3 = "https://www.mp3quran.net/api/reciters?language=ar"

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    suspend fun reciters(): Result<List<Reciter>> = withContext(Dispatchers.IO) {
        runCatching {
            val body = fetch(V4) ?: fetch(V3) ?: error("both mp3quran endpoints failed")
            parse(body)
        }
    }

    private fun fetch(url: String): String? = runCatching {
        client.newCall(Request.Builder().url(url).header("Accept", "application/json").build())
            .execute().use { response ->
                if (!response.isSuccessful) return null
                response.body?.string()
            }
    }.getOrNull()

    private fun parse(body: String): List<Reciter> {
        val root = JSONObject(body)
        val array = root.optJSONArray("reciters") ?: return emptyList()
        val out = ArrayList<Reciter>(array.length())
        for (i in 0 until array.length()) {
            val r = array.optJSONObject(i) ?: continue
            val moshafArray = r.optJSONArray("moshaf") ?: continue
            val moshafs = ArrayList<Moshaf>(moshafArray.length())
            for (m in 0 until moshafArray.length()) {
                val mo = moshafArray.optJSONObject(m) ?: continue
                val server = mo.optString("server")
                if (server.isBlank()) continue
                val list = mo.optString("surah_list")
                    .split(',')
                    .mapNotNull { it.trim().toIntOrNull() }
                moshafs += Moshaf(
                    id = mo.optInt("id"),
                    name = mo.optString("name"),
                    server = server,
                    surahTotal = mo.optInt("surah_total", list.size),
                    surahList = list
                )
            }
            if (moshafs.isEmpty()) continue
            out += Reciter(
                id = r.optInt("id"),
                name = r.optString("name"),
                letter = r.optString("letter"),
                moshafs = moshafs
            )
        }
        return out.sortedBy { it.name }
    }
}
