package com.anis.islamic.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** aladhan.com prayer times. Casablanca is the default city. */
class PrayerApi(private val client: OkHttpClient = Mp3QuranApi.defaultClient()) {

    suspend fun today(city: String = "Casablanca", country: String = "Morocco"): Result<PrayerTimes> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://api.aladhan.com/v1/timingsByCity?city=$city&country=$country&method=2"
                val body = client.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    if (!response.isSuccessful) error("aladhan ${response.code}")
                    response.body?.string() ?: error("empty body")
                }
                val timings = JSONObject(body).getJSONObject("data").getJSONObject("timings")
                fun at(key: String): String = timings.optString(key).substringBefore(' ')
                PrayerTimes(
                    city = city,
                    fajr = at("Fajr"),
                    sunrise = at("Sunrise"),
                    dhuhr = at("Dhuhr"),
                    asr = at("Asr"),
                    maghrib = at("Maghrib"),
                    isha = at("Isha")
                )
            }
        }
}
