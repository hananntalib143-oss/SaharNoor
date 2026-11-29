package com.example.domain

import com.example.data.model.AppLang
import com.example.data.model.HijriDateInfo
import com.example.i18n.S
import java.util.Calendar
import kotlin.math.floor

object HijriCalendarUtil {

    fun gregorianToHijri(
        year: Int,
        month: Int, // 1..12
        day: Int,
        adjustmentDays: Int = 0
    ): HijriDateInfo {
        val cal = Calendar.getInstance().apply {
            set(year, month - 1, day, 12, 0, 0)
            add(Calendar.DAY_OF_MONTH, adjustmentDays)
        }
        val gYear = cal.get(Calendar.YEAR)
        val gMonth = cal.get(Calendar.MONTH) + 1
        val gDay = cal.get(Calendar.DAY_OF_MONTH)

        var jd = if (gYear > 1582 || (gYear == 1582 && gMonth > 10) || (gYear == 1582 && gMonth == 10 && gDay > 14)) {
            ((1461 * (gYear + 4800 + (gMonth - 14) / 12)) / 4) +
                ((367 * (gMonth - 2 - 12 * ((gMonth - 14) / 12))) / 12) -
                ((3 * ((gYear + 4900 + (gMonth - 14) / 12) / 100)) / 4) +
                gDay - 32075
        } else {
            367 * gYear - ((7 * (gYear + 5001 + (gMonth - 9) / 7)) / 4) +
                ((275 * gMonth) / 9) + gDay + 1729777
        }

        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = (24 * l3) / 709
        val hDay = l3 - (709 * hMonth) / 24
        val hYear = 30 * n + j - 30

        val daysUntilRamadan = computeDaysUntilRamadan(hYear, hMonth, hDay)
        return HijriDateInfo(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameEn = S.hijriMonthName(hMonth, AppLang.EN),
            monthNameUr = S.hijriMonthName(hMonth, AppLang.UR),
            isRamadan = hMonth == 9,
            daysUntilRamadan = daysUntilRamadan
        )
    }

    private fun computeDaysUntilRamadan(hYear: Int, hMonth: Int, hDay: Int): Int {
        if (hMonth == 9) return 0
        var days = 0
        var m = hMonth
        var y = hYear
        var d = hDay
        while (m != 9) {
            val len = hijriMonthLength(y, m)
            days += (len - d + 1)
            d = 1
            m++
            if (m > 12) {
                m = 1
                y++
            }
        }
        return days
    }

    fun hijriMonthLength(hYear: Int, hMonth: Int): Int {
        if (hMonth % 2 == 1) return 30
        if (hMonth == 12 && isHijriLeapYear(hYear)) return 30
        return 29
    }

    private fun isHijriLeapYear(hYear: Int): Boolean {
        return ((11 * hYear + 14) % 30) < 11
    }
}
