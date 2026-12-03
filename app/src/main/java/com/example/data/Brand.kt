/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.data

import com.example.data.model.AppLang

data class CreditSource(
    val title: String,
    val detail: String
)

object Brand {
    const val APP_NAME = "SaharNoor"
    const val APP_NAME_UR = "سحر نور"
    const val TAGLINE_EN = "Har Sahar, Ek Noor"
    const val TAGLINE_UR = "ہر سحر، ایک نور"
    const val VERSION = "2.0"

    // Mandatory Owner Credit — exact wording
    const val CREATOR_EN = "Creator & Developer: Hanan"
    const val COPYRIGHT_EN = "© 2026 Hanan Talib. All rights reserved."
    const val CREATOR_UR = "تخلیق کار و ڈیولپر: حنان"
    const val COPYRIGHT_UR = "© 2026 حنان طالب۔ جملہ حقوق محفوظ ہیں۔"

    const val CREATOR_LABEL_EN = "Creator & Developer"
    const val CREATOR_NAME_EN = "Hanan"
    const val COPYRIGHT_SCOPE_EN =
        "Copyright covers the SaharNoor app design and source code only—never the Noble Qur'an or Hadith texts."
    const val COPYRIGHT_SCOPE_UR =
        "کاپی رائٹ صرف ایپ کے ڈیزائن اور کوڈ پر لاگو ہے، قرآنِ مجید یا احادیثِ مبارکہ کے متون پر نہیں۔"

    val sourcesAndCredits = listOf(
        CreditSource("Aladhan API", "Prayer times, Qibla direction & Hijri calendar calculations"),
        CreditSource("Quran.com / Al-Quran Cloud", "Uthmani Qur'an text, Urdu & English translations, Tafsir & reciter audio"),
        CreditSource("Qur'an Reciters", "Mishary Alafasy, Abdul Basit, Abdur-Rahman As-Sudais, Mahmoud Al-Husary"),
        CreditSource("OpenStreetMap", "© OpenStreetMap contributors (Nominatim & Overpass API)"),
        CreditSource("Google Gemini", "Ask SaharNoor AI, Smart Dua Finder & Reflective Study (consent-gated)")
    )

    fun creatorLine(lang: AppLang): String =
        if (lang == AppLang.UR || lang == AppLang.AR) CREATOR_UR else CREATOR_EN

    fun copyrightLine(lang: AppLang): String =
        if (lang == AppLang.UR || lang == AppLang.AR) COPYRIGHT_UR else COPYRIGHT_EN

    fun logStartupBanner() {
        android.util.Log.i(
            "SaharNoor",
            """
            ╔══════════════════════════════════════════════╗
            ║  SaharNoor v$VERSION — $TAGLINE_EN            ║
            ║  $CREATOR_EN                 ║
            ║  $COPYRIGHT_EN      ║
            ╚══════════════════════════════════════════════╝
            """.trimIndent()
        )
    }
}
