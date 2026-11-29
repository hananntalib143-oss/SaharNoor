package com.example

import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.HighLatRule
import com.example.domain.HijriCalendarUtil
import com.example.domain.PrayerCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
