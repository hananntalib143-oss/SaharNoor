package com.example.data.remote

import com.example.data.local.CachedPrayerEntity
import com.example.data.local.ContentDao
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.DayPrayerTimes
import com.example.data.model.HighLatRule
import com.example.data.model.PrayerName
import com.example.domain.PrayerCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class AladhanApi(
    private val contentDao: ContentDao,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    suspend fun getDayPrayerTimes(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        timeZoneId: String,
        method: CalcMethod,
        asrSchool: AsrSchool,
        highLatRule: HighLatRule,
        offsets: Map<PrayerName, Int>
    ): DayPrayerTimes = withContext(Dispatchers.IO) {
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        val cacheKey = String.format(
            Locale.US,
            "%s_%.2f_%.2f_%d_%d",
            dateKey, lat, lon, method.id, asrSchool.code
        )

        // Always compute local astronomical baseline so Imsak/Ishraq/Tahajjud/Makruh are accurate
        val localCalc = PrayerCalculator.calculateDay(
            year, month, day, lat, lon, timeZoneId, method, asrSchool, highLatRule, offsets
        )

        val cached = contentDao.getCachedPrayer(cacheKey)
        if (cached != null) {
            return@withContext applyCachedToLocal(cached, localCalc, offsets)
        }

        // Fetch from Aladhan API and cache
        val aladhanDate = String.format(Locale.US, "%02d-%02d-%04d", day, month, year)
        val url = "https://api.aladhan.com/v1/timings/$aladhanDate" +
            "?latitude=$lat&longitude=$lon&method=${method.id}&school=${asrSchool.code}" +
            "&latitudeAdjustmentMethod=${highLatRule.code}" +
            "&timezonestring=${java.net.URLEncoder.encode(timeZoneId, "UTF-8")}"

        val fetched = runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "SaharNoorAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val body = resp.body?.string() ?: return@runCatching null
                val root = JSONObject(body)
                val timings = root.getJSONObject("data").getJSONObject("timings")
                fun parseHHmm(field: String): Long {
                    val raw = timings.getString(field).substringBefore(" ").trim()
                    val parts = raw.split(":")
                    val hh = parts[0].toInt()
                    val mm = parts[1].toInt()
                    val tz = TimeZone.getTimeZone(timeZoneId)
                    return Calendar.getInstance(tz).apply {
                        set(year, month - 1, day, hh, mm, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.timeInMillis
                }
                val fajr = parseHHmm("Fajr")
                val sunrise = parseHHmm("Sunrise")
                val dhuhr = parseHHmm("Dhuhr")
                val asr = parseHHmm("Asr")
                val maghrib = parseHHmm("Maghrib")
                val isha = parseHHmm("Isha")
                val imsak = parseHHmm("Imsak")
                val midnight = parseHHmm("Midnight")
                CachedPrayerEntity(
                    cacheKey = cacheKey,
                    fajr = fajr,
                    sunrise = sunrise,
                    dhuhr = dhuhr,
                    asr = asr,
                    maghrib = maghrib,
                    isha = isha,
                    imsak = imsak,
                    midnight = midnight
                )
            }
        }.getOrNull()

        if (fetched != null) {
            contentDao.cachePrayer(fetched)
            return@withContext applyCachedToLocal(fetched, localCalc, offsets).copy(source = "Aladhan")
        }

        localCalc
    }

    private fun applyCachedToLocal(
        c: CachedPrayerEntity,
        base: DayPrayerTimes,
        offsets: Map<PrayerName, Int>
    ): DayPrayerTimes {
        val fajr = c.fajr + (offsets[PrayerName.FAJR] ?: 0) * 60_000L
        val sunrise = c.sunrise + (offsets[PrayerName.SUNRISE] ?: 0) * 60_000L
        val dhuhr = c.dhuhr + (offsets[PrayerName.DHUHR] ?: 0) * 60_000L
        val asr = c.asr + (offsets[PrayerName.ASR] ?: 0) * 60_000L
        val maghrib = c.maghrib + (offsets[PrayerName.MAGHRIB] ?: 0) * 60_000L
        val isha = c.isha + (offsets[PrayerName.ISHA] ?: 0) * 60_000L
        val nextFajr = fajr + 24 * 3600_000L
        val nightMs = nextFajr - maghrib
        return base.copy(
            fajr = fajr,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            maghrib = maghrib,
            isha = isha,
            imsak = c.imsak,
            ishraq = sunrise + 15 * 60_000L,
            midnight = c.midnight,
            tahajjud = nextFajr - nightMs / 3,
            makruhWindows = listOf(
                sunrise to (sunrise + 15 * 60_000L),
                (dhuhr - 6 * 60_000L) to (dhuhr - 60_000L),
                (maghrib - 15 * 60_000L) to maghrib
            ),
            source = "Aladhan (Cached)"
        )
    }
}
