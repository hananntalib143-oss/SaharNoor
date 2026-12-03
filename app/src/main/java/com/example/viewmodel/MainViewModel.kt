/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.FastingLogEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.IbadahDayEntity
import com.example.data.local.JamaatTimeEntity
import com.example.data.local.JournalEntryEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.local.SadaqahLogEntity
import com.example.data.model.AppLang
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.DailyInspirations
import com.example.data.model.DayPrayerTimes
import com.example.data.model.HighLatRule
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerLogStatus
import com.example.data.model.PrayerName
import com.example.data.model.PrayerPeriod
import com.example.data.model.UserPreferences
import com.example.data.remote.CitySearchResult
import com.example.data.staticdata.CalendarEventsData
import com.example.data.staticdata.DuasData
import com.example.data.staticdata.HadithData
import com.example.domain.HijriCalendarUtil
import com.example.domain.PrayerCalculator
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class MainViewModel(private val container: AppContainer) : ViewModel() {

    val prefs: StateFlow<UserPreferences> = container.prefs.prefsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    private val _todayPrayers = MutableStateFlow<DayPrayerTimes?>(null)
    val todayPrayers: StateFlow<DayPrayerTimes?> = _todayPrayers.asStateFlow()

    private val _tomorrowPrayers = MutableStateFlow<DayPrayerTimes?>(null)
    val tomorrowPrayers: StateFlow<DayPrayerTimes?> = _tomorrowPrayers.asStateFlow()

    private val _weekPrayers = MutableStateFlow<List<DayPrayerTimes>>(emptyList())
    val weekPrayers: StateFlow<List<DayPrayerTimes>> = _weekPrayers.asStateFlow()

    private val _monthPrayers = MutableStateFlow<List<DayPrayerTimes>>(emptyList())
    val monthPrayers: StateFlow<List<DayPrayerTimes>> = _monthPrayers.asStateFlow()

    private val _cityResults = MutableStateFlow<List<CitySearchResult>>(container.placesApi.presetCities)
    val cityResults: StateFlow<List<CitySearchResult>> = _cityResults.asStateFlow()

    private val _locationBusy = MutableStateFlow(false)
    val locationBusy: StateFlow<Boolean> = _locationBusy.asStateFlow()

    private val _locationMessage = MutableStateFlow<String?>(null)
    val locationMessage: StateFlow<String?> = _locationMessage.asStateFlow()

    val prayerLogs: StateFlow<List<PrayerLogEntity>> = container.db.prayerLogDao().observeAllLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jamaatTimes: StateFlow<List<JamaatTimeEntity>> = container.db.prayerLogDao().observeJamaatTimes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ibadahDays: StateFlow<List<IbadahDayEntity>> = container.db.ibadahDao().observeAllDays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fastingLogs: StateFlow<List<FastingLogEntity>> = container.db.ibadahDao().observeFastingLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sadaqahLogs: StateFlow<List<SadaqahLogEntity>> = container.db.ibadahDao().observeSadaqahLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalEntries: StateFlow<List<JournalEntryEntity>> = container.db.ibadahDao().observeJournalEntries()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = container.db.contentDao().observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihDailyLogs = container.db.tasbihDao().observeDailyLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            container.prefs.ensureMigrated()
        }

        viewModelScope.launch {
            while (true) {
                _nowMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }

        viewModelScope.launch {
            prefs.distinctUntilChanged { a, b ->
                a.latitude == b.latitude &&
                    a.longitude == b.longitude &&
                    a.timeZoneId == b.timeZoneId &&
                    a.calcMethod == b.calcMethod &&
                    a.asrSchool == b.asrSchool &&
                    a.highLatRule == b.highLatRule &&
                    a.prayerOffsets == b.prayerOffsets
            }.collect { p ->
                refreshPrayerTimes(p)
            }
        }
    }

    fun todayKey(tzId: String = prefs.value.timeZoneId): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone(tzId)
        return sdf.format(Date(_nowMillis.value))
    }

    fun currentHijri(p: UserPreferences = prefs.value): HijriDateInfo {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(p.timeZoneId)).apply {
            timeInMillis = _nowMillis.value
        }
        return HijriCalendarUtil.gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            p.hijriAdjustment
        )
    }

    fun dailyInspirations(): DailyInspirations {
        val cal = Calendar.getInstance()
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val ayahs = CalendarEventsData.dailyAyahs
        val ayah = ayahs[dayOfYear % ayahs.size]
        val hadiths = HadithData.starterSet
        val hadith = hadiths[dayOfYear % hadiths.size]
        val duas = DuasData.all
        val dua = duas[dayOfYear % duas.size]
        return DailyInspirations(
            ayahArabic = ayah.arabic,
            ayahEn = ayah.en,
            ayahUr = ayah.ur,
            ayahRef = ayah.ref,
            hadith = hadith,
            dua = dua
        )
    }

    fun currentPeriod(): PrayerPeriod {
        val t = _todayPrayers.value ?: return PrayerPeriod.FAJR
        return PrayerCalculator.currentPeriod(_nowMillis.value, t)
    }

    private suspend fun refreshPrayerTimes(p: UserPreferences) {
        val tz = TimeZone.getTimeZone(p.timeZoneId)
        val cal = Calendar.getInstance(tz)
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)

        val today = container.aladhanApi.getDayPrayerTimes(
            y, m, d, p.latitude, p.longitude, p.timeZoneId,
            p.calcMethod, p.asrSchool, p.highLatRule, p.prayerOffsets
        )
        _todayPrayers.value = today

        val tomCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrow = container.aladhanApi.getDayPrayerTimes(
            tomCal.get(Calendar.YEAR), tomCal.get(Calendar.MONTH) + 1, tomCal.get(Calendar.DAY_OF_MONTH),
            p.latitude, p.longitude, p.timeZoneId,
            p.calcMethod, p.asrSchool, p.highLatRule, p.prayerOffsets
        )
        _tomorrowPrayers.value = tomorrow

        val week = (0..6).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
            PrayerCalculator.calculateDay(
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH),
                p.latitude, p.longitude, p.timeZoneId, p.calcMethod, p.asrSchool, p.highLatRule, p.prayerOffsets
            )
        }
        _weekPrayers.value = week

        val monthDays = (0..29).map { offset ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
            PrayerCalculator.calculateDay(
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH),
                p.latitude, p.longitude, p.timeZoneId, p.calcMethod, p.asrSchool, p.highLatRule, p.prayerOffsets
            )
        }
        _monthPrayers.value = monthDays
    }

    fun updatePrefs(transform: (UserPreferences) -> UserPreferences) {
        viewModelScope.launch {
            container.prefs.update(transform)
        }
    }

    fun toggleDailyAmal(amalId: String, dateKey: String) {
        updatePrefs { cur ->
            val existingSet = if (cur.dailyAmalDateKey == dateKey) {
                cur.completedAmalIdsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            } else {
                mutableSetOf()
            }
            if (!existingSet.add(amalId)) existingSet.remove(amalId)
            cur.copy(
                dailyAmalDateKey = dateKey,
                completedAmalIdsCsv = existingSet.joinToString(",")
            )
        }
    }

    fun toggleHomeWidgetVisible(widgetId: String) {
        updatePrefs { cur ->
            val hidden = cur.hiddenHomeWidgetsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (!hidden.add(widgetId)) hidden.remove(widgetId)
            cur.copy(hiddenHomeWidgetsCsv = hidden.joinToString(","))
        }
    }

    fun moveHomeWidget(widgetId: String, delta: Int) {
        updatePrefs { cur ->
            val list = cur.homeWidgetOrderCsv.split(",").filter { it.isNotBlank() }.toMutableList()
            val idx = list.indexOf(widgetId)
            if (idx >= 0) {
                val target = (idx + delta).coerceIn(0, list.lastIndex)
                if (target != idx) {
                    val item = list.removeAt(idx)
                    list.add(target, item)
                }
            }
            cur.copy(homeWidgetOrderCsv = list.joinToString(","))
        }
    }

    fun upsertJamaatTime(prayer: PrayerName, time24: String, remindMinutesBefore: Int, enabled: Boolean) {
        viewModelScope.launch {
            container.db.prayerLogDao().upsertJamaatTime(
                JamaatTimeEntity(
                    prayerName = prayer.name,
                    iqamahTime24 = time24,
                    remindMinutesBefore = remindMinutesBefore,
                    enabled = enabled
                )
            )
        }
    }

    fun addSadaqah(amount: Double, currency: String, category: String, note: String, dateKey: String) {
        viewModelScope.launch {
            container.db.ibadahDao().upsertSadaqah(
                SadaqahLogEntity(
                    id = UUID.randomUUID().toString(),
                    dateKey = dateKey,
                    amount = amount,
                    currency = currency,
                    category = category,
                    note = note.trim()
                )
            )
            updateIbadahDay(dateKey) { it.copy(sadaqahDone = true) }
        }
    }

    fun deleteSadaqah(id: String) {
        viewModelScope.launch {
            container.db.ibadahDao().deleteSadaqah(id)
        }
    }

    fun upsertJournalEntry(
        id: String?,
        title: String,
        body: String,
        tagsCsv: String,
        mood: String,
        dateKey: String
    ) {
        viewModelScope.launch {
            container.db.ibadahDao().upsertJournalEntry(
                JournalEntryEntity(
                    id = id ?: UUID.randomUUID().toString(),
                    dateKey = dateKey,
                    title = title.trim(),
                    body = body.trim(),
                    tagsCsv = tagsCsv,
                    mood = mood
                )
            )
        }
    }

    fun deleteJournalEntry(id: String) {
        viewModelScope.launch {
            container.db.ibadahDao().deleteJournalEntry(id)
        }
    }

    fun recordQuizCompletion(isCorrect: Boolean, dateKey: String) {
        updatePrefs { cur ->
            val newStreak = if (isCorrect) {
                if (cur.lastQuizDateKey == dateKey) cur.quizStreak else cur.quizStreak + 1
            } else {
                0
            }
            cur.copy(quizStreak = newStreak, lastQuizDateKey = dateKey)
        }
    }

    fun clearAiHistory() {
        viewModelScope.launch {
            container.db.contentDao().clearAiHistory()
        }
    }

    fun searchCities(query: String) {
        viewModelScope.launch {
            _cityResults.value = container.placesApi.searchCities(query)
        }
    }

    fun selectCity(city: CitySearchResult) {
        updatePrefs {
            it.copy(
                cityName = city.name,
                latitude = city.lat,
                longitude = city.lon,
                timeZoneId = city.timeZoneId
            )
        }
        _locationMessage.value = null
    }

    @SuppressLint("MissingPermission")
    fun detectGpsLocation(context: Context) {
        _locationBusy.value = true
        _locationMessage.value = null
        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    viewModelScope.launch {
                        val label = withContext(Dispatchers.IO) {
                            runCatching {
                                @Suppress("DEPRECATION")
                                val addresses = Geocoder(context, Locale.getDefault())
                                    .getFromLocation(loc.latitude, loc.longitude, 1)
                                val addr = addresses?.firstOrNull()
                                listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.countryName)
                                    .joinToString(", ")
                            }.getOrNull().orEmpty()
                        }.ifBlank {
                            String.format(Locale.US, "%.2f°, %.2f°", loc.latitude, loc.longitude)
                        }
                        updatePrefs {
                            it.copy(
                                cityName = label,
                                latitude = loc.latitude,
                                longitude = loc.longitude,
                                timeZoneId = TimeZone.getDefault().id
                            )
                        }
                        _locationBusy.value = false
                    }
                } else {
                    _locationBusy.value = false
                    _locationMessage.value = "GPS signal unavailable; please choose a city manually."
                }
            }
            .addOnFailureListener {
                _locationBusy.value = false
                _locationMessage.value = "Location unavailable; please pick your city manually."
            }
    }

    fun setPrayerStatus(dateKey: String, prayer: PrayerName, status: PrayerLogStatus) {
        viewModelScope.launch {
            val dao = container.db.prayerLogDao()
            val cur = dao.getLog(dateKey) ?: PrayerLogEntity(dateKey)
            val updated = when (prayer) {
                PrayerName.FAJR -> cur.copy(fajr = status.name)
                PrayerName.DHUHR -> cur.copy(dhuhr = status.name)
                PrayerName.ASR -> cur.copy(asr = status.name)
                PrayerName.MAGHRIB -> cur.copy(maghrib = status.name)
                PrayerName.ISHA -> cur.copy(isha = status.name)
                PrayerName.SUNRISE -> cur
            }
            dao.upsertLog(updated)
        }
    }

    fun adjustQazaCount(dateKey: String, delta: Int) {
        viewModelScope.launch {
            val dao = container.db.prayerLogDao()
            val cur = dao.getLog(dateKey) ?: PrayerLogEntity(dateKey)
            dao.upsertLog(cur.copy(qazaCounted = (cur.qazaCounted + delta).coerceAtLeast(0)))
        }
    }

    fun updateIbadahDay(dateKey: String, transform: (IbadahDayEntity) -> IbadahDayEntity) {
        viewModelScope.launch {
            val dao = container.db.ibadahDao()
            val cur = dao.getDay(dateKey) ?: IbadahDayEntity(dateKey)
            dao.upsertDay(transform(cur))
        }
    }

    fun toggleFasting(dateKey: String, type: String) {
        viewModelScope.launch {
            val existing = fastingLogs.value.find { it.dateKey == dateKey }
            if (existing != null && existing.type == type) {
                container.db.ibadahDao().deleteFasting(dateKey)
            } else {
                container.db.ibadahDao().upsertFasting(FastingLogEntity(dateKey, type))
            }
        }
    }

    fun toggleFavorite(category: String, itemId: String) {
        viewModelScope.launch {
            val exists = favorites.value.any { it.category == category && it.itemId == itemId }
            if (exists) {
                container.db.contentDao().removeFavorite(category, itemId)
            } else {
                container.db.contentDao().addFavorite(FavoriteEntity(category, itemId))
            }
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val p = prefs.value
        val root = JSONObject().apply {
            put("version", 2)
            put("userName", p.userName)
            put("cityName", p.cityName)
            put("latitude", p.latitude)
            put("longitude", p.longitude)
            put("language", p.language.name)
            put("themeMode", p.themeMode.name)
            put("calcMethod", p.calcMethod.id)
            put("asrSchool", p.asrSchool.code)
            put("prayerLogs", JSONArray().apply {
                prayerLogs.value.forEach { log ->
                    put(JSONObject().apply {
                        put("dateKey", log.dateKey)
                        put("fajr", log.fajr)
                        put("dhuhr", log.dhuhr)
                        put("asr", log.asr)
                        put("maghrib", log.maghrib)
                        put("isha", log.isha)
                    })
                }
            })
            put("favorites", JSONArray().apply {
                favorites.value.forEach { f ->
                    put(JSONObject().apply {
                        put("category", f.category)
                        put("itemId", f.itemId)
                    })
                }
            })
            put("sadaqahLogs", JSONArray().apply {
                sadaqahLogs.value.forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id)
                        put("dateKey", s.dateKey)
                        put("amount", s.amount)
                        put("currency", s.currency)
                        put("category", s.category)
                        put("note", s.note)
                    })
                }
            })
            put("journalEntries", JSONArray().apply {
                journalEntries.value.forEach { j ->
                    put(JSONObject().apply {
                        put("id", j.id)
                        put("dateKey", j.dateKey)
                        put("title", j.title)
                        put("body", j.body)
                        put("tagsCsv", j.tagsCsv)
                        put("mood", j.mood)
                    })
                }
            })
        }
        root.toString(2)
    }

    fun importBackupJson(raw: String, onDone: (Boolean) -> Unit) {
        viewModelScope.launch {
            val ok = runCatching {
                val obj = JSONObject(raw)
                container.prefs.update { cur ->
                    cur.copy(
                        userName = obj.optString("userName", cur.userName),
                        cityName = obj.optString("cityName", cur.cityName),
                        latitude = obj.optDouble("latitude", cur.latitude),
                        longitude = obj.optDouble("longitude", cur.longitude),
                        language = runCatching { AppLang.valueOf(obj.optString("language")) }.getOrDefault(cur.language),
                        calcMethod = CalcMethod.entries.find { it.id == obj.optInt("calcMethod") } ?: cur.calcMethod,
                        asrSchool = AsrSchool.entries.find { it.code == obj.optInt("asrSchool") } ?: cur.asrSchool
                    )
                }
                val logsArr = obj.optJSONArray("prayerLogs")
                if (logsArr != null) {
                    for (i in 0 until logsArr.length()) {
                        val l = logsArr.getJSONObject(i)
                        container.db.prayerLogDao().upsertLog(
                            PrayerLogEntity(
                                dateKey = l.getString("dateKey"),
                                fajr = l.optString("fajr", "NONE"),
                                dhuhr = l.optString("dhuhr", "NONE"),
                                asr = l.optString("asr", "NONE"),
                                maghrib = l.optString("maghrib", "NONE"),
                                isha = l.optString("isha", "NONE")
                            )
                        )
                    }
                }
                val favArr = obj.optJSONArray("favorites")
                if (favArr != null) {
                    for (i in 0 until favArr.length()) {
                        val f = favArr.getJSONObject(i)
                        container.db.contentDao().addFavorite(
                            FavoriteEntity(f.getString("category"), f.getString("itemId"))
                        )
                    }
                }
                val sadArr = obj.optJSONArray("sadaqahLogs")
                if (sadArr != null) {
                    for (i in 0 until sadArr.length()) {
                        val s = sadArr.getJSONObject(i)
                        container.db.ibadahDao().upsertSadaqah(
                            SadaqahLogEntity(
                                id = s.optString("id", UUID.randomUUID().toString()),
                                dateKey = s.getString("dateKey"),
                                amount = s.optDouble("amount", 0.0),
                                currency = s.optString("currency", "PKR"),
                                category = s.optString("category", "General"),
                                note = s.optString("note", "")
                            )
                        )
                    }
                }
                val jourArr = obj.optJSONArray("journalEntries")
                if (jourArr != null) {
                    for (i in 0 until jourArr.length()) {
                        val j = jourArr.getJSONObject(i)
                        container.db.ibadahDao().upsertJournalEntry(
                            JournalEntryEntity(
                                id = j.optString("id", UUID.randomUUID().toString()),
                                dateKey = j.getString("dateKey"),
                                title = j.optString("title", ""),
                                body = j.optString("body", ""),
                                tagsCsv = j.optString("tagsCsv", ""),
                                mood = j.optString("mood", "grateful")
                            )
                        )
                    }
                }
            }.isSuccess
            onDone(ok)
        }
    }

    fun clearAllUserData() {
        viewModelScope.launch {
            container.db.tasbihDao().clearStates()
            container.db.tasbihDao().clearDaily()
            container.db.tasbihDao().clearCustom()
            container.db.tasbihDao().clearWirds()
            container.db.prayerLogDao().clearAll()
            container.db.prayerLogDao().clearJamaat()
            container.db.ibadahDao().clearIbadah()
            container.db.ibadahDao().clearFasting()
            container.db.ibadahDao().clearSadaqah()
            container.db.ibadahDao().clearJournal()
            container.db.contentDao().clearFavorites()
            container.db.contentDao().clearAyahNotes()
            container.db.contentDao().clearHighlights()
            container.db.contentDao().clearHifz()
            container.db.contentDao().clearHifzCards()
            container.db.contentDao().clearAiHistory()
            container.prefs.clearAll()
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(container) as T
    }
}
