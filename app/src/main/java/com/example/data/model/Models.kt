/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.data.model

enum class AppLang(val label: String, val isRtl: Boolean) {
    EN("English", false),
    UR("اردو", true),
    ROMAN_UR("Roman Urdu", false),
    AR("العربية", true)
}

enum class ThemeMode { NIGHT_NOOR, SAHAR_LIGHT, AUTO, OLED_BLACK, SEPIA }

enum class TasbihSkin(val en: String, val ur: String) {
    RING("Luminous Ring", "نورانی دائرہ"),
    BEADS("Prayer Beads", "تسبیح کے دانے"),
    LANTERN("Lantern Glow", "فانوسِ نور"),
    BLOOMING_STAR("Blooming Star", "کھلتا ستارہ"),
    DIGITAL("Classic Digital", "کلاسک ڈیجیٹل")
}

enum class PrayerName { FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA }

enum class PrayerPeriod { FAJR, SUNRISE, DHUHR, ASR, MAGHRIB, ISHA }

enum class PrayerLogStatus { NONE, ON_TIME, LATE, MISSED }

enum class AsrSchool(val code: Int, val en: String, val ur: String) {
    SHAFI(0, "Shafi'i / Standard (1x)", "شافعی / جمہور (1x)"),
    HANAFI(1, "Hanafi (2x shadow)", "حنفی (2x سایہ)")
}

enum class CalcMethod(
    val id: Int,
    val en: String,
    val ur: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    KARACHI(1, "Univ. of Islamic Sciences, Karachi", "جامعہ علوم اسلامیہ، کراچی", 18.0, 18.0),
    MWL(3, "Muslim World League", "رابطہ عالم اسلامی", 18.0, 17.0),
    ISNA(2, "ISNA (North America)", "اسنا (شمالی امریکہ)", 15.0, 15.0),
    UMM_AL_QURA(4, "Umm al-Qura University, Makkah", "ام القریٰ، مکہ مکرمہ", 18.5, 0.0, 90),
    EGYPTIAN(5, "Egyptian General Authority", "مصری جنرل اتھارٹی", 19.5, 17.5),
    TEHRAN(7, "Institute of Geophysics, Tehran", "تہران انسٹیٹیوٹ", 17.7, 14.0),
    GULF(8, "Gulf Region", "خلیجی علاقہ", 19.5, 0.0, 90)
}

enum class HighLatRule(val code: Int, val en: String, val ur: String) {
    MIDDLE_OF_NIGHT(1, "Middle of the Night", "آدھی رات"),
    ONE_SEVENTH(2, "One-Seventh of Night", "رات کا ساتواں حصہ"),
    ANGLE_BASED(3, "Angle-Based", "زاویہ کے مطابق")
}

enum class PrayerAlertMode { ADHAN, NOTIFICATION, SILENT }

enum class AdhanTone(val id: String, val en: String, val ur: String) {
    MAKKAH("makkah", "Makkah Resonant Chime", "مکہ مکرمہ اذان دھن"),
    MADINAH("madinah", "Madinah Dawn Chime", "مدینہ منورہ سحر دھن"),
    AL_AQSA("aqsa", "Al-Aqsa Soft Bell", "الاقصیٰ مدھم گھنٹی"),
    GENTLE_CHIME("chime", "Gentle Spiritual Chime", "نرم روحانی چائم")
}

data class PrayerTimeEntry(
    val name: PrayerName,
    val timeMillis: Long,
    val formatted24: String,
    val formatted12: String
)

data class DayPrayerTimes(
    val dateKey: String,
    val fajr: Long,
    val sunrise: Long,
    val dhuhr: Long,
    val asr: Long,
    val maghrib: Long,
    val isha: Long,
    val imsak: Long,
    val ishraq: Long,
    val midnight: Long,
    val tahajjud: Long,
    val makruhWindows: List<Pair<Long, Long>>,
    val source: String = "Calculated"
)

data class HijriDateInfo(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameEn: String,
    val monthNameUr: String,
    val isRamadan: Boolean,
    val daysUntilRamadan: Int
)

data class UserPreferences(
    val prefsVersion: Int = 2,
    val hasSeenIntro: Boolean = false,
    val onboardingDone: Boolean = false,
    val userName: String = "",
    val language: AppLang = AppLang.EN,
    val themeMode: ThemeMode = ThemeMode.NIGHT_NOOR,
    val cityName: String = "Karachi, Pakistan",
    val latitude: Double = 24.8607,
    val longitude: Double = 67.0011,
    val timeZoneId: String = "Asia/Karachi",
    val calcMethod: CalcMethod = CalcMethod.KARACHI,
    val asrSchool: AsrSchool = AsrSchool.HANAFI,
    val highLatRule: HighLatRule = HighLatRule.ANGLE_BASED,
    val hijriAdjustment: Int = 0,
    val prayerOffsets: Map<PrayerName, Int> = emptyMap(),
    val prayerAlerts: Map<PrayerName, PrayerAlertMode> = mapOf(
        PrayerName.FAJR to PrayerAlertMode.ADHAN,
        PrayerName.DHUHR to PrayerAlertMode.NOTIFICATION,
        PrayerName.ASR to PrayerAlertMode.NOTIFICATION,
        PrayerName.MAGHRIB to PrayerAlertMode.ADHAN,
        PrayerName.ISHA to PrayerAlertMode.NOTIFICATION
    ),
    val adhanTone: AdhanTone = AdhanTone.MAKKAH,
    val adhanVolume: Float = 0.8f,
    val showMakruh: Boolean = true,
    val use24Hour: Boolean = false,
    val useKm: Boolean = true,
    val arabicFontScale: Float = 1.0f,
    val urduFontScale: Float = 1.0f,
    val englishFontScale: Float = 1.0f,
    val tasbihSound: Boolean = true,
    val tasbihHaptics: Boolean = true,
    val tasbihTapAnywhere: Boolean = false,
    val tasbihAutoNextRound: Boolean = true,
    val tasbihLeftHanded: Boolean = false,
    val tasbihBeadsSkin: Boolean = false,
    val tasbihSkin: TasbihSkin = TasbihSkin.RING,
    val tasbihRhythmBpm: Int = 0,
    val isalESawabName: String = "",
    val activeChallengeId: String = "",
    val challengeDaysCsv: String = "",
    val keepScreenAwake: Boolean = false,
    val tasbihDailyGoal: Int = 100,
    val activeZikrId: String = "subhanallah",
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val quranShowUrdu: Boolean = true,
    val quranShowEnglish: Boolean = true,
    val quranShowTranslit: Boolean = false,
    val quranUrduEdition: String = "ur.jalandhry",
    val quranReciterId: String = "ar.alafasy",
    val quranReaderTheme: Int = 0, // 0=Auto/Theme, 1=Day, 2=Night, 3=Sepia
    val khatamDaysTarget: Int = 30,
    val khatamPagesRead: Int = 0,
    // v2.0 Preferences
    val easyMode: Boolean = false,
    val reduceMotion: Boolean = false,
    val cardWatermarkEnabled: Boolean = true,
    val aiEnabled: Boolean = false,
    val aiConsentAsked: Boolean = false,
    val previewRamadan: Boolean = false,
    val hiddenHomeWidgetsCsv: String = "",
    val homeWidgetOrderCsv: String = "next_prayer,right_now,noor_garden,daily_amal,moon_phase,continue_reading,mini_tasbih,daily_ayah,ibadah_streak",
    val completedAmalIdsCsv: String = "",
    val dailyAmalDateKey: String = "",
    val journalPinHash: String = "",
    val zakatHijriMonth: Int = 9,
    val zakatHijriDay: Int = 1,
    val quizStreak: Int = 0,
    val lastQuizDateKey: String = ""
)

data class ZikrPreset(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningUr: String,
    val defaultTarget: Int,
    val colorHex: Long = 0xFFD9B45A,
    val isCustom: Boolean = false
)

data class DuaItem(
    val id: String,
    val categoryId: String,
    val titleEn: String,
    val titleUr: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val urdu: String,
    val reference: String,
    val repeatCount: Int = 1,
    val isMorning: Boolean = false,
    val isEvening: Boolean = false
)

data class DuaCategory(
    val id: String,
    val en: String,
    val ur: String
)

data class NameOfAllah(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningUr: String,
    val reflectionEn: String,
    val reflectionUr: String
)

data class HadithItem(
    val id: String,
    val collection: String,
    val bookNumber: String,
    val narratorEn: String,
    val narratorUr: String,
    val grading: String,
    val arabic: String,
    val english: String,
    val urdu: String
)

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val englishMeaning: String,
    val urduName: String,
    val ayahCount: Int,
    val isMeccan: Boolean,
    val juzStart: Int
)

data class AyahItem(
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val englishText: String,
    val urduText: String,
    val transliteration: String = "",
    val hasSajdah: Boolean = false
)

data class KalimaItem(
    val number: Int,
    val titleEn: String,
    val titleUr: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val urdu: String
)

data class GuideTopic(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val summaryEn: String,
    val summaryUr: String,
    val stepsEn: List<String>,
    val stepsUr: List<String>
)

data class BabyNameItem(
    val id: String,
    val name: String,
    val arabic: String,
    val gender: String, // "boy" or "girl"
    val meaningEn: String,
    val meaningUr: String,
    val origin: String
)

data class IslamicEvent(
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleEn: String,
    val titleUr: String,
    val noteEn: String,
    val noteUr: String
)

data class MasjidPlace(
    val id: Long,
    val name: String,
    val lat: Double,
    val lon: Double,
    val distanceKm: Double,
    val address: String,
    val isHalalFood: Boolean = false
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val feedback: Int = 0 // 0=none, 1=up, -1=down
)

data class DailyInspirations(
    val ayahArabic: String,
    val ayahEn: String,
    val ayahUr: String,
    val ayahRef: String,
    val hadith: HadithItem,
    val dua: DuaItem
)

data class DailyAmalItem(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val reference: String
)

data class SeerahEvent(
    val yearLabel: String,
    val hijriOrEra: String,
    val titleEn: String,
    val titleUr: String,
    val summaryEn: String,
    val summaryUr: String
)

data class QaidaLesson(
    val id: String,
    val number: Int,
    val titleEn: String,
    val titleUr: String,
    val subtitleEn: String,
    val items: List<Pair<String, String>> // Arabic symbol to pronunciation
)

data class SakinahMood(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val arabicDhikr: String,
    val translit: String,
    val duaId: String,
    val ayahRef: String,
    val ayahArabic: String,
    val ayahEn: String,
    val ayahUr: String
)

data class SunnahPrayerGuide(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val rakats: String,
    val timingEn: String,
    val timingUr: String,
    val reference: String
)

data class WirdStep(
    val zikrId: String,
    val title: String,
    val arabic: String,
    val target: Int
)

data class SearchHit(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val arabic: String = "",
    val route: String
)
