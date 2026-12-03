/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AdhanTone
import com.example.data.model.AppLang
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.HighLatRule
import com.example.data.model.PrayerAlertMode
import com.example.data.model.PrayerName
import com.example.data.model.TasbihSkin
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "saharnoor_prefs")

class PrefsDataStore(private val context: Context) {
    private object Keys {
        val PREFS_VERSION = intPreferencesKey("prefs_version")
        val HAS_SEEN_INTRO = booleanPreferencesKey("has_seen_intro")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val USER_NAME = stringPreferencesKey("user_name")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CITY_NAME = stringPreferencesKey("city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val CALC_METHOD = intPreferencesKey("calc_method")
        val ASR_SCHOOL = intPreferencesKey("asr_school")
        val HIGH_LAT_RULE = intPreferencesKey("high_lat_rule")
        val HIJRI_ADJ = intPreferencesKey("hijri_adj")
        val OFFSETS_JSON = stringPreferencesKey("offsets_json")
        val ALERTS_JSON = stringPreferencesKey("alerts_json")
        val ADHAN_TONE = stringPreferencesKey("adhan_tone")
        val ADHAN_VOL = floatPreferencesKey("adhan_vol")
        val SHOW_MAKRUH = booleanPreferencesKey("show_makruh")
        val USE_24H = booleanPreferencesKey("use_24h")
        val USE_KM = booleanPreferencesKey("use_km")
        val ARABIC_SCALE = floatPreferencesKey("arabic_scale")
        val URDU_SCALE = floatPreferencesKey("urdu_scale")
        val ENGLISH_SCALE = floatPreferencesKey("english_scale")
        val TASBIH_SOUND = booleanPreferencesKey("tasbih_sound")
        val TASBIH_HAPTICS = booleanPreferencesKey("tasbih_haptics")
        val TASBIH_TAP_ANY = booleanPreferencesKey("tasbih_tap_any")
        val TASBIH_AUTO_ROUND = booleanPreferencesKey("tasbih_auto_round")
        val TASBIH_LEFT_HAND = booleanPreferencesKey("tasbih_left_hand")
        val TASBIH_BEADS = booleanPreferencesKey("tasbih_beads")
        val TASBIH_SKIN = stringPreferencesKey("tasbih_skin")
        val TASBIH_RHYTHM_BPM = intPreferencesKey("tasbih_rhythm_bpm")
        val ISAL_E_SAWAB_NAME = stringPreferencesKey("isal_e_sawab_name")
        val ACTIVE_CHALLENGE_ID = stringPreferencesKey("active_challenge_id")
        val CHALLENGE_DAYS_CSV = stringPreferencesKey("challenge_days_csv")
        val KEEP_AWAKE = booleanPreferencesKey("keep_awake")
        val TASBIH_DAILY_GOAL = intPreferencesKey("tasbih_daily_goal")
        val ACTIVE_ZIKR_ID = stringPreferencesKey("active_zikr_id")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val QURAN_URDU = booleanPreferencesKey("quran_urdu")
        val QURAN_ENG = booleanPreferencesKey("quran_eng")
        val QURAN_TRANSLIT = booleanPreferencesKey("quran_translit")
        val QURAN_URDU_ED = stringPreferencesKey("quran_urdu_ed")
        val QURAN_RECITER = stringPreferencesKey("quran_reciter")
        val QURAN_THEME = intPreferencesKey("quran_theme")
        val KHATAM_DAYS = intPreferencesKey("khatam_days")
        val KHATAM_PAGES = intPreferencesKey("khatam_pages")

        // v2.0 Keys
        val EASY_MODE = booleanPreferencesKey("easy_mode")
        val REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        val CARD_WATERMARK = booleanPreferencesKey("card_watermark")
        val AI_ENABLED = booleanPreferencesKey("ai_enabled")
        val AI_CONSENT_ASKED = booleanPreferencesKey("ai_consent_asked")
        val PREVIEW_RAMADAN = booleanPreferencesKey("preview_ramadan")
        val HIDDEN_HOME_WIDGETS = stringPreferencesKey("hidden_home_widgets")
        val HOME_WIDGET_ORDER = stringPreferencesKey("home_widget_order")
        val COMPLETED_AMAL_IDS = stringPreferencesKey("completed_amal_ids")
        val DAILY_AMAL_DATE = stringPreferencesKey("daily_amal_date")
        val JOURNAL_PIN_HASH = stringPreferencesKey("journal_pin_hash")
        val ZAKAT_HIJRI_MONTH = intPreferencesKey("zakat_hijri_month")
        val ZAKAT_HIJRI_DAY = intPreferencesKey("zakat_hijri_day")
        val QUIZ_STREAK = intPreferencesKey("quiz_streak")
        val LAST_QUIZ_DATE = stringPreferencesKey("last_quiz_date")
    }

    val prefsFlow: Flow<UserPreferences> = context.dataStore.data.map { mapFromPrefs(it) }

    /**
     * Explicit v1 -> v2 preference migration preserving all user data.
     */
    suspend fun ensureMigrated() {
        context.dataStore.edit { p ->
            val currentVer = p[Keys.PREFS_VERSION] ?: 1
            if (currentVer < 2) {
                // Migrate legacy tasbihBeadsSkin boolean -> TasbihSkin enum
                val legacyBeads = p[Keys.TASBIH_BEADS] ?: false
                if (p[Keys.TASBIH_SKIN] == null) {
                    p[Keys.TASBIH_SKIN] = if (legacyBeads) TasbihSkin.BEADS.name else TasbihSkin.RING.name
                }
                // Preserve onboardingDone users as having seen v1
                if (p[Keys.ONBOARDING_DONE] == true && p[Keys.HAS_SEEN_INTRO] == null) {
                    p[Keys.HAS_SEEN_INTRO] = false // show celebratory v2.0 intro once!
                }
                p[Keys.PREFS_VERSION] = 2
            }
        }
    }

    private fun mapFromPrefs(p: Preferences): UserPreferences {
        val offsets = parseOffsets(p[Keys.OFFSETS_JSON])
        val alerts = parseAlerts(p[Keys.ALERTS_JSON])
        val legacyBeads = p[Keys.TASBIH_BEADS] ?: false
        val skin = runCatching {
            TasbihSkin.valueOf(
                p[Keys.TASBIH_SKIN] ?: if (legacyBeads) TasbihSkin.BEADS.name else TasbihSkin.RING.name
            )
        }.getOrDefault(TasbihSkin.RING)

        return UserPreferences(
            prefsVersion = p[Keys.PREFS_VERSION] ?: 2,
            hasSeenIntro = p[Keys.HAS_SEEN_INTRO] ?: false,
            onboardingDone = p[Keys.ONBOARDING_DONE] ?: false,
            userName = p[Keys.USER_NAME] ?: "",
            language = runCatching { AppLang.valueOf(p[Keys.LANGUAGE] ?: "EN") }.getOrDefault(AppLang.EN),
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "NIGHT_NOOR") }.getOrDefault(ThemeMode.NIGHT_NOOR),
            cityName = p[Keys.CITY_NAME] ?: "Karachi, Pakistan",
            latitude = p[Keys.LATITUDE] ?: 24.8607,
            longitude = p[Keys.LONGITUDE] ?: 67.0011,
            timeZoneId = p[Keys.TIMEZONE_ID] ?: "Asia/Karachi",
            calcMethod = CalcMethod.entries.find { it.id == (p[Keys.CALC_METHOD] ?: 1) } ?: CalcMethod.KARACHI,
            asrSchool = AsrSchool.entries.find { it.code == (p[Keys.ASR_SCHOOL] ?: 1) } ?: AsrSchool.HANAFI,
            highLatRule = HighLatRule.entries.find { it.code == (p[Keys.HIGH_LAT_RULE] ?: 3) } ?: HighLatRule.ANGLE_BASED,
            hijriAdjustment = p[Keys.HIJRI_ADJ] ?: 0,
            prayerOffsets = offsets,
            prayerAlerts = alerts,
            adhanTone = AdhanTone.entries.find { it.id == (p[Keys.ADHAN_TONE] ?: "makkah") } ?: AdhanTone.MAKKAH,
            adhanVolume = p[Keys.ADHAN_VOL] ?: 0.8f,
            showMakruh = p[Keys.SHOW_MAKRUH] ?: true,
            use24Hour = p[Keys.USE_24H] ?: false,
            useKm = p[Keys.USE_KM] ?: true,
            arabicFontScale = p[Keys.ARABIC_SCALE] ?: 1.0f,
            urduFontScale = p[Keys.URDU_SCALE] ?: 1.0f,
            englishFontScale = p[Keys.ENGLISH_SCALE] ?: 1.0f,
            tasbihSound = p[Keys.TASBIH_SOUND] ?: true,
            tasbihHaptics = p[Keys.TASBIH_HAPTICS] ?: true,
            tasbihTapAnywhere = p[Keys.TASBIH_TAP_ANY] ?: false,
            tasbihAutoNextRound = p[Keys.TASBIH_AUTO_ROUND] ?: true,
            tasbihLeftHanded = p[Keys.TASBIH_LEFT_HAND] ?: false,
            tasbihBeadsSkin = legacyBeads || skin == TasbihSkin.BEADS,
            tasbihSkin = skin,
            tasbihRhythmBpm = p[Keys.TASBIH_RHYTHM_BPM] ?: 0,
            isalESawabName = p[Keys.ISAL_E_SAWAB_NAME] ?: "",
            activeChallengeId = p[Keys.ACTIVE_CHALLENGE_ID] ?: "",
            challengeDaysCsv = p[Keys.CHALLENGE_DAYS_CSV] ?: "",
            keepScreenAwake = p[Keys.KEEP_AWAKE] ?: false,
            tasbihDailyGoal = p[Keys.TASBIH_DAILY_GOAL] ?: 100,
            activeZikrId = p[Keys.ACTIVE_ZIKR_ID] ?: "subhanallah",
            lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = p[Keys.LAST_AYAH] ?: 1,
            quranShowUrdu = p[Keys.QURAN_URDU] ?: true,
            quranShowEnglish = p[Keys.QURAN_ENG] ?: true,
            quranShowTranslit = p[Keys.QURAN_TRANSLIT] ?: false,
            quranUrduEdition = p[Keys.QURAN_URDU_ED] ?: "ur.jalandhry",
            quranReciterId = p[Keys.QURAN_RECITER] ?: "ar.alafasy",
            quranReaderTheme = p[Keys.QURAN_THEME] ?: 0,
            khatamDaysTarget = p[Keys.KHATAM_DAYS] ?: 30,
            khatamPagesRead = p[Keys.KHATAM_PAGES] ?: 0,
            easyMode = p[Keys.EASY_MODE] ?: false,
            reduceMotion = p[Keys.REDUCE_MOTION] ?: false,
            cardWatermarkEnabled = p[Keys.CARD_WATERMARK] ?: true,
            aiEnabled = p[Keys.AI_ENABLED] ?: false,
            aiConsentAsked = p[Keys.AI_CONSENT_ASKED] ?: false,
            previewRamadan = p[Keys.PREVIEW_RAMADAN] ?: false,
            hiddenHomeWidgetsCsv = p[Keys.HIDDEN_HOME_WIDGETS] ?: "",
            homeWidgetOrderCsv = p[Keys.HOME_WIDGET_ORDER]
                ?: "next_prayer,right_now,noor_garden,daily_amal,moon_phase,continue_reading,mini_tasbih,daily_ayah,ibadah_streak",
            completedAmalIdsCsv = p[Keys.COMPLETED_AMAL_IDS] ?: "",
            dailyAmalDateKey = p[Keys.DAILY_AMAL_DATE] ?: "",
            journalPinHash = p[Keys.JOURNAL_PIN_HASH] ?: "",
            zakatHijriMonth = p[Keys.ZAKAT_HIJRI_MONTH] ?: 9,
            zakatHijriDay = p[Keys.ZAKAT_HIJRI_DAY] ?: 1,
            quizStreak = p[Keys.QUIZ_STREAK] ?: 0,
            lastQuizDateKey = p[Keys.LAST_QUIZ_DATE] ?: ""
        )
    }

    suspend fun update(transform: (UserPreferences) -> UserPreferences) {
        context.dataStore.edit { p ->
            val current = mapFromPrefs(p)
            val next = transform(current)
            p[Keys.PREFS_VERSION] = 2
            p[Keys.HAS_SEEN_INTRO] = next.hasSeenIntro
            p[Keys.ONBOARDING_DONE] = next.onboardingDone
            p[Keys.USER_NAME] = next.userName
            p[Keys.LANGUAGE] = next.language.name
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.CITY_NAME] = next.cityName
            p[Keys.LATITUDE] = next.latitude
            p[Keys.LONGITUDE] = next.longitude
            p[Keys.TIMEZONE_ID] = next.timeZoneId
            p[Keys.CALC_METHOD] = next.calcMethod.id
            p[Keys.ASR_SCHOOL] = next.asrSchool.code
            p[Keys.HIGH_LAT_RULE] = next.highLatRule.code
            p[Keys.HIJRI_ADJ] = next.hijriAdjustment
            p[Keys.OFFSETS_JSON] = encodeOffsets(next.prayerOffsets)
            p[Keys.ALERTS_JSON] = encodeAlerts(next.prayerAlerts)
            p[Keys.ADHAN_TONE] = next.adhanTone.id
            p[Keys.ADHAN_VOL] = next.adhanVolume
            p[Keys.SHOW_MAKRUH] = next.showMakruh
            p[Keys.USE_24H] = next.use24Hour
            p[Keys.USE_KM] = next.useKm
            p[Keys.ARABIC_SCALE] = next.arabicFontScale
            p[Keys.URDU_SCALE] = next.urduFontScale
            p[Keys.ENGLISH_SCALE] = next.englishFontScale
            p[Keys.TASBIH_SOUND] = next.tasbihSound
            p[Keys.TASBIH_HAPTICS] = next.tasbihHaptics
            p[Keys.TASBIH_TAP_ANY] = next.tasbihTapAnywhere
            p[Keys.TASBIH_AUTO_ROUND] = next.tasbihAutoNextRound
            p[Keys.TASBIH_LEFT_HAND] = next.tasbihLeftHanded
            p[Keys.TASBIH_BEADS] = next.tasbihSkin == TasbihSkin.BEADS || next.tasbihBeadsSkin
            p[Keys.TASBIH_SKIN] = next.tasbihSkin.name
            p[Keys.TASBIH_RHYTHM_BPM] = next.tasbihRhythmBpm
            p[Keys.ISAL_E_SAWAB_NAME] = next.isalESawabName
            p[Keys.ACTIVE_CHALLENGE_ID] = next.activeChallengeId
            p[Keys.CHALLENGE_DAYS_CSV] = next.challengeDaysCsv
            p[Keys.KEEP_AWAKE] = next.keepScreenAwake
            p[Keys.TASBIH_DAILY_GOAL] = next.tasbihDailyGoal
            p[Keys.ACTIVE_ZIKR_ID] = next.activeZikrId
            p[Keys.LAST_SURAH] = next.lastReadSurah
            p[Keys.LAST_AYAH] = next.lastReadAyah
            p[Keys.QURAN_URDU] = next.quranShowUrdu
            p[Keys.QURAN_ENG] = next.quranShowEnglish
            p[Keys.QURAN_TRANSLIT] = next.quranShowTranslit
            p[Keys.QURAN_URDU_ED] = next.quranUrduEdition
            p[Keys.QURAN_RECITER] = next.quranReciterId
            p[Keys.QURAN_THEME] = next.quranReaderTheme
            p[Keys.KHATAM_DAYS] = next.khatamDaysTarget
            p[Keys.KHATAM_PAGES] = next.khatamPagesRead
            p[Keys.EASY_MODE] = next.easyMode
            p[Keys.REDUCE_MOTION] = next.reduceMotion
            p[Keys.CARD_WATERMARK] = next.cardWatermarkEnabled
            p[Keys.AI_ENABLED] = next.aiEnabled
            p[Keys.AI_CONSENT_ASKED] = next.aiConsentAsked
            p[Keys.PREVIEW_RAMADAN] = next.previewRamadan
            p[Keys.HIDDEN_HOME_WIDGETS] = next.hiddenHomeWidgetsCsv
            p[Keys.HOME_WIDGET_ORDER] = next.homeWidgetOrderCsv
            p[Keys.COMPLETED_AMAL_IDS] = next.completedAmalIdsCsv
            p[Keys.DAILY_AMAL_DATE] = next.dailyAmalDateKey
            p[Keys.JOURNAL_PIN_HASH] = next.journalPinHash
            p[Keys.ZAKAT_HIJRI_MONTH] = next.zakatHijriMonth
            p[Keys.ZAKAT_HIJRI_DAY] = next.zakatHijriDay
            p[Keys.QUIZ_STREAK] = next.quizStreak
            p[Keys.LAST_QUIZ_DATE] = next.lastQuizDateKey
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }

    private fun parseOffsets(json: String?): Map<PrayerName, Int> {
        if (json.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(json)
            val map = mutableMapOf<PrayerName, Int>()
            obj.keys().forEach { key ->
                runCatching { PrayerName.valueOf(key) }.getOrNull()?.let {
                    map[it] = obj.optInt(key, 0)
                }
            }
            map
        }.getOrDefault(emptyMap())
    }

    private fun encodeOffsets(map: Map<PrayerName, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.name, v) }
        return obj.toString()
    }

    private fun parseAlerts(json: String?): Map<PrayerName, PrayerAlertMode> {
        if (json.isNullOrBlank()) {
            return mapOf(
                PrayerName.FAJR to PrayerAlertMode.ADHAN,
                PrayerName.DHUHR to PrayerAlertMode.NOTIFICATION,
                PrayerName.ASR to PrayerAlertMode.NOTIFICATION,
                PrayerName.MAGHRIB to PrayerAlertMode.ADHAN,
                PrayerName.ISHA to PrayerAlertMode.NOTIFICATION
            )
        }
        return runCatching {
            val obj = JSONObject(json)
            val map = mutableMapOf<PrayerName, PrayerAlertMode>()
            obj.keys().forEach { key ->
                val pName = runCatching { PrayerName.valueOf(key) }.getOrNull()
                val mode = runCatching { PrayerAlertMode.valueOf(obj.optString(key)) }.getOrNull()
                if (pName != null && mode != null) map[pName] = mode
            }
            map
        }.getOrDefault(emptyMap())
    }

    private fun encodeAlerts(map: Map<PrayerName, PrayerAlertMode>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.name, v.name) }
        return obj.toString()
    }
}
