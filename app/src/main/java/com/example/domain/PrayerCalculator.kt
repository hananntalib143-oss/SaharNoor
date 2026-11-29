package com.example.domain

import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.DayPrayerTimes
import com.example.data.model.HighLatRule
import com.example.data.model.PrayerName
import com.example.data.model.PrayerPeriod
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object PrayerCalculator {
    private const val KAABA_LAT = 21.4225
    private const val KAABA_LON = 39.8262

    private fun deg2rad(d: Double) = d * PI / 180.0
    private fun rad2deg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        var r = a - 360.0 * floor(a / 360.0)
        if (r < 0) r += 360.0
        return r
    }

    private fun fixHour(a: Double): Double {
        var r = a - 24.0 * floor(a / 24.0)
        if (r < 0) r += 24.0
        return r
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(deg2rad(g)) + 0.020 * sin(deg2rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = rad2deg(atan2(cos(deg2rad(e)) * sin(deg2rad(l)), cos(deg2rad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = rad2deg(asin(sin(deg2rad(e)) * sin(deg2rad(l))))
        return decl to eqt
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, ccw: Boolean): Double {
        val (decl, _) = sunPosition(jd)
        val noon = midDay(jd)
        val num = -sin(deg2rad(angle)) - sin(deg2rad(decl)) * sin(deg2rad(lat))
        val den = cos(deg2rad(decl)) * cos(deg2rad(lat))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = rad2deg(acos(ratio)) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun midDay(jd: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt)
    }

    private fun asrTime(jd: Double, lat: Double, factor: Double): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -rad2deg(atan(1.0 / (factor + tan(deg2rad(abs(lat - decl))))))
        return sunAngleTime(jd, lat, angle, ccw = false)
    }

    fun calculateDay(
        year: Int,
        month: Int, // 1..12
        day: Int,
        lat: Double,
        lon: Double,
        timeZoneId: String,
        method: CalcMethod,
        asrSchool: AsrSchool,
        highLatRule: HighLatRule,
        offsets: Map<PrayerName, Int> = emptyMap()
    ): DayPrayerTimes {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3600000.0
        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)

        var fajrH = sunAngleTime(jd + 5.0 / 24.0, lat, method.fajrAngle, ccw = true)
        val sunriseH = sunAngleTime(jd + 6.0 / 24.0, lat, 0.833, ccw = true)
        val dhuhrH = midDay(jd + 12.0 / 24.0)
        val asrFactor = if (asrSchool == AsrSchool.HANAFI) 2.0 else 1.0
        val asrH = asrTime(jd + 13.0 / 24.0, lat, asrFactor)
        val maghribH = sunAngleTime(jd + 18.0 / 24.0, lat, 0.833, ccw = false)
        var ishaH = if (method.ishaMinutesAfterMaghrib != null) {
            maghribH + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            sunAngleTime(jd + 18.0 / 24.0, lat, method.ishaAngle, ccw = false)
        }

        // Shift to local time
        fun toLocalHour(utcHour: Double): Double = utcHour + tzOffsetHours - lon / 15.0

        var fajrLocal = toLocalHour(fajrH)
        val sunriseLocal = toLocalHour(sunriseH)
        val dhuhrLocal = toLocalHour(dhuhrH) + 1.0 / 60.0 // +1 min zenith safety
        val asrLocal = toLocalHour(asrH)
        val maghribLocal = toLocalHour(maghribH)
        var ishaLocal = toLocalHour(ishaH)

        // High latitude fallback
        val nightDuration = fixHour(sunriseLocal - maghribLocal)
        if (fajrLocal.isNaN() || sunriseLocal - fajrLocal > nightDuration * 0.6) {
            val portion = when (highLatRule) {
                HighLatRule.MIDDLE_OF_NIGHT -> 0.5
                HighLatRule.ONE_SEVENTH -> 1.0 / 7.0
                HighLatRule.ANGLE_BASED -> method.fajrAngle / 60.0
            }
            fajrLocal = sunriseLocal - nightDuration * portion
        }
        if (ishaLocal.isNaN() || ishaLocal - maghribLocal > nightDuration * 0.6) {
            val portion = when (highLatRule) {
                HighLatRule.MIDDLE_OF_NIGHT -> 0.5
                HighLatRule.ONE_SEVENTH -> 1.0 / 7.0
                HighLatRule.ANGLE_BASED -> method.ishaAngle / 60.0
            }
            ishaLocal = maghribLocal + nightDuration * portion
        }

        fun hourToMillis(h: Double, offsetMin: Int = 0): Long {
            val totalMinutes = Math.round(h * 60.0).toInt() + offsetMin
            return cal.timeInMillis + totalMinutes * 60_000L
        }

        val fajrMs = hourToMillis(fajrLocal, offsets[PrayerName.FAJR] ?: 0)
        val sunriseMs = hourToMillis(sunriseLocal, offsets[PrayerName.SUNRISE] ?: 0)
        val dhuhrMs = hourToMillis(dhuhrLocal, offsets[PrayerName.DHUHR] ?: 0)
        val asrMs = hourToMillis(asrLocal, offsets[PrayerName.ASR] ?: 0)
        val maghribMs = hourToMillis(maghribLocal, offsets[PrayerName.MAGHRIB] ?: 0)
        val ishaMs = hourToMillis(ishaLocal, offsets[PrayerName.ISHA] ?: 0)

        val imsakMs = fajrMs - 10 * 60_000L
        val ishraqMs = sunriseMs + 15 * 60_000L
        val nextFajrMs = fajrMs + 24 * 3600_000L
        val nightMs = nextFajrMs - maghribMs
        val midnightMs = maghribMs + nightMs / 2
        val tahajjudMs = nextFajrMs - nightMs / 3
        val solarNoonMs = hourToMillis(toLocalHour(dhuhrH), 0)

        val makruh = listOf(
            sunriseMs to (sunriseMs + 15 * 60_000L),
            (solarNoonMs - 5 * 60_000L) to solarNoonMs,
            (maghribMs - 15 * 60_000L) to maghribMs
        )

        val key = String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
        return DayPrayerTimes(
            dateKey = key,
            fajr = fajrMs,
            sunrise = sunriseMs,
            dhuhr = dhuhrMs,
            asr = asrMs,
            maghrib = maghribMs,
            isha = ishaMs,
            imsak = imsakMs,
            ishraq = ishraqMs,
            midnight = midnightMs,
            tahajjud = tahajjudMs,
            makruhWindows = makruh,
            source = "Astronomical"
        )
    }

    fun currentPeriod(nowMs: Long, day: DayPrayerTimes): PrayerPeriod {
        return when {
            nowMs < day.fajr -> PrayerPeriod.ISHA
            nowMs < day.sunrise -> PrayerPeriod.FAJR
            nowMs < day.dhuhr -> PrayerPeriod.SUNRISE
            nowMs < day.asr -> PrayerPeriod.DHUHR
            nowMs < day.maghrib -> PrayerPeriod.ASR
            nowMs < day.isha -> PrayerPeriod.MAGHRIB
            else -> PrayerPeriod.ISHA
        }
    }

    /**
     * Returns Pair(nextPrayerName, nextPrayerTimeMillis, prevBoundaryMillis)
     */
    fun nextPrayerInfo(nowMs: Long, today: DayPrayerTimes, tomorrow: DayPrayerTimes): Triple<PrayerName, Long, Long> {
        return when {
            nowMs < today.fajr -> Triple(PrayerName.FAJR, today.fajr, today.fajr - 8 * 3600_000L)
            nowMs < today.sunrise -> Triple(PrayerName.SUNRISE, today.sunrise, today.fajr)
            nowMs < today.dhuhr -> Triple(PrayerName.DHUHR, today.dhuhr, today.sunrise)
            nowMs < today.asr -> Triple(PrayerName.ASR, today.asr, today.dhuhr)
            nowMs < today.maghrib -> Triple(PrayerName.MAGHRIB, today.maghrib, today.asr)
            nowMs < today.isha -> Triple(PrayerName.ISHA, today.isha, today.maghrib)
            else -> Triple(PrayerName.FAJR, tomorrow.fajr, today.isha)
        }
    }

    fun formatTime(millis: Long, timeZoneId: String, use24h: Boolean): String {
        val pattern = if (use24h) "HH:mm" else "h:mm a"
        val sdf = SimpleDateFormat(pattern, Locale.US)
        sdf.timeZone = TimeZone.getTimeZone(timeZoneId)
        return sdf.format(Date(millis))
    }

    fun formatCountdown(diffMillis: Long): String {
        val totalSec = (diffMillis / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    /**
     * Great-circle Qibla bearing in degrees clockwise from true North [0..360)
     */
    fun qiblaBearing(lat: Double, lon: Double): Double {
        val lat1 = deg2rad(lat)
        val lat2 = deg2rad(KAABA_LAT)
        val dLon = deg2rad(KAABA_LON - lon)
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return (rad2deg(atan2(y, x)) + 360.0) % 360.0
    }

    /**
     * Haversine distance to the Kaaba in kilometers
     */
    fun distanceToKaabaKm(lat: Double, lon: Double): Double {
        val r = 6371.0
        val dLat = deg2rad(KAABA_LAT - lat)
        val dLon = deg2rad(KAABA_LON - lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(deg2rad(lat)) * cos(deg2rad(KAABA_LAT)) * sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
