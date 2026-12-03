/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.domain

import com.example.data.model.AppLang
import com.example.i18n.S
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor

data class MoonPhaseInfo(
    val ageDays: Double,
    val illuminationPercent: Int,
    val phaseFraction: Double, // 0..1 (0=New, 0.5=Full)
    val phaseNameEn: String,
    val phaseNameUr: String
)

/**
 * Pure local astronomical estimation for lunar phase & illumination.
 * Explicitly labeled as an astronomical estimate, not an official crescent sighting.
 */
object MoonPhaseUtil {
    private const val SYNODIC_MONTH = 29.53058867
    // Known New Moon reference epoch: 2000-01-06 18:14 UTC
    private const val REF_NEW_MOON_MS = 947182440000L

    fun compute(nowMillis: Long): MoonPhaseInfo {
        val daysSince = (nowMillis - REF_NEW_MOON_MS) / 86_400_000.0
        val cycles = daysSince / SYNODIC_MONTH
        val frac = (cycles - floor(cycles)).let { if (it < 0) it + 1.0 else it }
        val age = frac * SYNODIC_MONTH
        val illum = ((1.0 - cos(2.0 * PI * frac)) / 2.0 * 100.0).toInt().coerceIn(0, 100)

        val (en, ur) = when {
            frac < 0.04 || frac >= 0.96 -> "New Moon" to "نیا چاند"
            frac < 0.22 -> "Waxing Crescent" to "ہلال (بڑھتا چاند)"
            frac < 0.28 -> "First Quarter" to "پہلی چوتھائی"
            frac < 0.46 -> "Waxing Gibbous" to "بڑھتا بدر"
            frac < 0.54 -> "Full Moon" to "پورا چاند (بدر)"
            frac < 0.72 -> "Waning Gibbous" to "گھٹتا بدر"
            frac < 0.78 -> "Last Quarter" to "آخری چوتھائی"
            else -> "Waning Crescent" to "گھٹتا ہلال"
        }

        return MoonPhaseInfo(
            ageDays = age,
            illuminationPercent = illum,
            phaseFraction = frac,
            phaseNameEn = en,
            phaseNameUr = ur
        )
    }

    fun disclaimer(lang: AppLang): String = S.t(
        "Astronomical estimate, not an official moon sighting",
        "فلکیاتی اندازہ — باضابطہ رویتِ ہلال نہیں",
        lang
    )
}
