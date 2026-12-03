/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.i18n

import com.example.data.model.AppLang
import com.example.data.model.PrayerName

/**
 * Multi-language localization helper supporting:
 * English (EN), Urdu (UR - RTL), Roman Urdu (ROMAN_UR), and Arabic (AR - RTL).
 */
object S {
    fun t(en: String, ur: String, lang: AppLang): String =
        when (lang) {
            AppLang.UR, AppLang.AR -> ur
            AppLang.EN, AppLang.ROMAN_UR -> en
        }

    fun t4(en: String, ur: String, romanUr: String, ar: String, lang: AppLang): String =
        when (lang) {
            AppLang.EN -> en
            AppLang.UR -> ur
            AppLang.ROMAN_UR -> romanUr
            AppLang.AR -> ar
        }

    fun prayerLabel(name: PrayerName, lang: AppLang, isFriday: Boolean = false): String {
        return when (name) {
            PrayerName.FAJR -> t4("Fajr", "فجر", "Fajr", "الفجر", lang)
            PrayerName.SUNRISE -> t4("Sunrise", "طلوعِ آفتاب", "Tulu-e-Aftab", "الشروق", lang)
            PrayerName.DHUHR -> if (isFriday) {
                t4("Jumu'ah", "جمعہ", "Jumu'ah", "الجمعة", lang)
            } else {
                t4("Dhuhr", "ظہر", "Zohar", "الظهر", lang)
            }
            PrayerName.ASR -> t4("Asr", "عصر", "Asr", "العصر", lang)
            PrayerName.MAGHRIB -> t4("Maghrib", "مغرب", "Maghrib", "المغرب", lang)
            PrayerName.ISHA -> t4("Isha", "عشاء", "Isha", "العشاء", lang)
        }
    }

    fun hijriMonthName(month: Int, lang: AppLang): String {
        val enList = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhul Qi'dah", "Dhul Hijjah"
        )
        val urList = listOf(
            "محرم", "صفر", "ربیع الاول", "ربیع الثانی",
            "جمادی الاول", "جمادی الثانی", "رجب", "شعبان",
            "رمضان", "شوال", "ذوالقعدہ", "ذوالحجہ"
        )
        val idx = (month - 1).coerceIn(0, 11)
        return when (lang) {
            AppLang.UR, AppLang.AR -> urList[idx]
            AppLang.EN, AppLang.ROMAN_UR -> enList[idx]
        }
    }

    // Navigation Tabs
    fun navHome(l: AppLang) = t4("Home", "ہوم", "Home", "الرئيسية", l)
    fun navQuran(l: AppLang) = t4("Quran", "قرآن", "Quran", "القرآن", l)
    fun navTasbih(l: AppLang) = t4("Tasbih", "تسبیح", "Tasbih", "التسبيح", l)
    fun navPrayer(l: AppLang) = t4("Prayer", "نماز", "Namaz", "الصلاة", l)
    fun navMore(l: AppLang) = t4("More", "مزید", "Mazeed", "المزيد", l)

    // Greetings & Common
    fun appTagline(l: AppLang) = t4(
        "Har Sahar, Ek Noor",
        "ہر سحر، ایک نور",
        "Har Sahar, Ek Noor",
        "كل سحر، نور",
        l
    )

    fun assalamuAlaikum(name: String, l: AppLang): String {
        val clean = name.trim().ifEmpty { t4("Believer", "مومن", "Dost", "مؤمن", l) }
        return when (l) {
            AppLang.UR -> "السلام علیکم، $clean"
            AppLang.AR -> "السلام عليكم، $clean"
            AppLang.ROMAN_UR -> "Assalamu Alaikum, $clean"
            AppLang.EN -> "Assalamu Alaikum, $clean"
        }
    }

    fun save(l: AppLang) = t4("Save", "محفوظ کریں", "Mahfooz Karein", "حفظ", l)
    fun cancel(l: AppLang) = t4("Cancel", "منسوخ", "Mansookh", "إلغاء", l)
    fun reset(l: AppLang) = t4("Reset", "ری سیٹ", "Reset", "إعادة ضبط", l)
    fun copy(l: AppLang) = t4("Copy", "کاپی", "Copy", "نسخ", l)
    fun share(l: AppLang) = t4("Share", "شیئر", "Share", "مشاركة", l)
    fun search(l: AppLang) = t4("Search", "تلاش کریں", "Talash Karein", "بحث", l)
    fun close(l: AppLang) = t4("Close", "بند کریں", "Band Karein", "إغلاق", l)
    fun retry(l: AppLang) = t4("Retry", "دوبارہ کوشش", "Dobara Koshish", "إعادة المحاولة", l)
    fun today(l: AppLang) = t4("Today", "آج", "Aaj", "اليوم", l)
    fun allTime(l: AppLang) = t4("All Time", "کل", "Kul", "الإجمالي", l)
    fun streak(l: AppLang) = t4("Streak", "تسلسل", "Tasalsul", "التتابع", l)
    fun days(l: AppLang) = t4("days", "دن", "din", "أيام", l)
    fun completed(l: AppLang) = t4("Completed", "مکمل", "Mukammal", "مكتمل", l)
}
