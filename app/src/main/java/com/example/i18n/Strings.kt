package com.example.i18n

import com.example.data.model.AppLang
import com.example.data.model.PrayerName

/**
 * Bilingual English & Urdu localization helper.
 * Urdu strings use authentic, respectful Islamic terminology.
 */
object S {
    fun t(en: String, ur: String, lang: AppLang): String =
        if (lang == AppLang.UR) ur else en

    fun prayerLabel(name: PrayerName, lang: AppLang, isFriday: Boolean = false): String {
        return when (name) {
            PrayerName.FAJR -> t("Fajr", "فجر", lang)
            PrayerName.SUNRISE -> t("Sunrise", "طلوعِ آفتاب", lang)
            PrayerName.DHUHR -> if (isFriday) t("Jumu'ah", "جمعہ", lang) else t("Dhuhr", "ظہر", lang)
            PrayerName.ASR -> t("Asr", "عصر", lang)
            PrayerName.MAGHRIB -> t("Maghrib", "مغرب", lang)
            PrayerName.ISHA -> t("Isha", "عشاء", lang)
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
        return if (lang == AppLang.UR) urList[idx] else enList[idx]
    }

    // Navigation Tabs
    fun navHome(l: AppLang) = t("Home", "ہوم", l)
    fun navQuran(l: AppLang) = t("Quran", "قرآن", l)
    fun navTasbih(l: AppLang) = t("Tasbih", "تسبیح", l)
    fun navPrayer(l: AppLang) = t("Prayer", "نماز", l)
    fun navMore(l: AppLang) = t("More", "مزید", l)

    // Greetings & Common
    fun appTagline(l: AppLang) = t("Har Sahar, Ek Noor", "ہر سحر، ایک نور", l)
    fun assalamuAlaikum(name: String, l: AppLang): String {
        val clean = name.trim().ifEmpty { t("Believer", "مومن", l) }
        return if (langIsUrdu(l)) "السلام علیکم، $clean" else "Assalamu Alaikum, $clean"
    }

    private fun langIsUrdu(l: AppLang) = l == AppLang.UR

    fun save(l: AppLang) = t("Save", "محفوظ کریں", l)
    fun cancel(l: AppLang) = t("Cancel", "منسوخ", l)
    fun reset(l: AppLang) = t("Reset", "ری سیٹ", l)
    fun copy(l: AppLang) = t("Copy", "کاپی", l)
    fun share(l: AppLang) = t("Share", "شیئر", l)
    fun search(l: AppLang) = t("Search", "تلاش کریں", l)
    fun close(l: AppLang) = t("Close", "بند کریں", l)
    fun retry(l: AppLang) = t("Retry", "دوبارہ کوشش", l)
    fun today(l: AppLang) = t("Today", "آج", l)
    fun allTime(l: AppLang) = t("All Time", "کل", l)
    fun streak(l: AppLang) = t("Streak", "تسلسل", l)
    fun days(l: AppLang) = t("days", "دن", l)
    fun completed(l: AppLang) = t("Completed", "مکمل", l)
}
