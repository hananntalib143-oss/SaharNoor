/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example

import com.example.data.Brand
import com.example.data.local.HifzCardEntity
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.HighLatRule
import com.example.data.remote.AiRepository
import com.example.data.remote.QuranApi
import com.example.domain.HijriCalendarUtil
import com.example.domain.MoonPhaseUtil
import com.example.domain.PrayerCalculator
import com.example.viewmodel.QuranViewModel
import org.json.JSONException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class ExampleUnitTest {

    @Test
    fun karachiPrayerTimesAreOrdered() {
        val day = PrayerCalculator.calculateDay(
            year = 2026,
            month = 11,
            day = 28,
            lat = 24.8607,
            lon = 67.0011,
            timeZoneId = "Asia/Karachi",
            method = CalcMethod.KARACHI,
            asrSchool = AsrSchool.HANAFI,
            highLatRule = HighLatRule.ANGLE_BASED
        )
        assertTrue(day.fajr < day.sunrise)
        assertTrue(day.sunrise < day.dhuhr)
        assertTrue(day.dhuhr < day.asr)
        assertTrue(day.asr < day.maghrib)
        assertTrue(day.maghrib < day.isha)
    }

    @Test
    fun qiblaBearingFromKarachiIsWestNorthwest() {
        val bearing = PrayerCalculator.qiblaBearing(24.8607, 67.0011)
        assertTrue("Expected Qibla bearing around 267 deg, was $bearing", bearing in 260.0..275.0)
    }

    @Test
    fun hijriConversionProducesValidMonthAndDay() {
        val h = HijriCalendarUtil.gregorianToHijri(2026, 11, 28, adjustmentDays = 0)
        assertTrue(h.month in 1..12)
        assertTrue(h.day in 1..30)
        assertEquals(1448, h.year)
    }

    @Test
    fun moonPhaseComputeIsWithinPhysicalBounds() {
        val info = MoonPhaseUtil.compute(1796200000000L)
        assertTrue(info.illuminationPercent in 0..100)
        assertTrue(info.ageDays in 0.0..29.6)
        assertTrue(info.phaseFraction in 0.0..1.0)
        assertTrue(info.phaseNameEn.isNotBlank())
        assertTrue(info.phaseNameUr.isNotBlank())
    }

    @Test
    fun stripArabicHarakatNormalizesScript() {
        val raw = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ أَحَدٌ"
        val stripped = QuranApi.stripArabicHarakat(raw)
        assertEquals("بسم الله الرحمن احد", stripped)
    }

    @Test
    fun sm2ProgressesAndResetsCorrectly() {
        val now = 1_700_000_000_000L
        val initial = HifzCardEntity(id = "1:1", surahNumber = 1, ayahNumber = 1)

        val rep1 = QuranViewModel.applySm2(initial, quality = 5, nowMs = now)
        assertEquals(1, rep1.repetitions)
        assertEquals(1, rep1.intervalDays)
        assertEquals("SABQI", rep1.stage)

        val rep2 = QuranViewModel.applySm2(rep1, quality = 5, nowMs = now)
        assertEquals(2, rep2.repetitions)
        assertEquals(6, rep2.intervalDays)

        val rep3 = QuranViewModel.applySm2(rep2, quality = 4, nowMs = now)
        val rep4 = QuranViewModel.applySm2(rep3, quality = 5, nowMs = now)
        assertEquals(4, rep4.repetitions)
        assertEquals("MANZIL", rep4.stage)

        val lapsed = QuranViewModel.applySm2(rep4, quality = 1, nowMs = now)
        assertEquals(0, lapsed.repetitions)
        assertEquals(1, lapsed.intervalDays)
        assertEquals("SABAQ", lapsed.stage)
    }

    @Test
    fun brandOwnerCreditMatchesExactSpec() {
        assertEquals("Creator & Developer: Hanan", Brand.CREATOR_EN)
        assertEquals("© 2026 Hanan Talib. All rights reserved.", Brand.COPYRIGHT_EN)
        assertEquals("تخلیق کار و ڈیولپر: حنان", Brand.CREATOR_UR)
        assertEquals("© 2026 حنان طالب۔ جملہ حقوق محفوظ ہیں۔", Brand.COPYRIGHT_UR)
    }

    @Test
    fun aiRepositoryUsesSupportedPrimaryAndFallbackModels() {
        assertEquals("gemini-4-hydrogen", AiRepository.PRIMARY_MODEL_NAME)
        assertEquals("gemini-3.5-flash-lite", AiRepository.FALLBACK_MODEL_NAME)
    }

    @Test
    fun aiTransientAndNonTransientErrorsAreClassifiedAccurately() {
        assertTrue(
            AiRepository.isTransientErrorMessage(
                "This model is currently experiencing high demand. Spikes in demand are usually temporary. Please try again later."
            )
        )
        assertTrue(AiRepository.isTransientErrorMessage("HTTP 429 Too Many Requests"))
        assertTrue(AiRepository.isTransientFailure(SocketTimeoutException("timeout")))
        assertFalse(AiRepository.isTransientErrorMessage("HTTP 403 App Check token rejected"))
        assertFalse(AiRepository.isTransientErrorMessage("HTTP 400 Invalid thinking level"))
        assertFalse(AiRepository.isTransientFailure(UnknownHostException("offline")))
        assertFalse(AiRepository.isTransientFailure(JSONException("Malformed JSON")))
    }

    @Test
    fun aiDiagnosticMessagesDoNotMaskRealErrors() {
        val appCheckMsg = AiRepository.formatUserErrorMessage(
            IllegalStateException("HTTP 403 App Check attestation failed"),
            operation = "AskSaharNoor(simple)",
            modelName = AiRepository.PRIMARY_MODEL_NAME,
            isDebug = true
        )
        assertTrue(appCheckMsg.contains("App Check"))
        assertTrue(appCheckMsg.contains("HTTP 403"))
        assertFalse(appCheckMsg.contains("high demand", ignoreCase = true))

        val rateLimitMsg = AiRepository.formatUserErrorMessage(
            IllegalStateException("429 Resource Exhausted"),
            operation = "SmartDuaFinder",
            modelName = AiRepository.FALLBACK_MODEL_NAME,
            isDebug = true
        )
        assertTrue(rateLimitMsg.contains("429"))
        assertTrue(rateLimitMsg.contains("SmartDuaFinder"))

        val offlineMsg = AiRepository.formatUserErrorMessage(
            UnknownHostException("Unable to resolve host"),
            operation = "StudyPlan",
            modelName = AiRepository.PRIMARY_MODEL_NAME,
            isDebug = false
        )
        assertTrue(offlineMsg.contains("No internet connection"))
    }
}
