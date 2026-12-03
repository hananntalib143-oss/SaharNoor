/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CustomZikrEntity
import com.example.data.local.TasbihDailyEntity
import com.example.data.local.TasbihStateEntity
import com.example.data.local.WirdRoutineEntity
import com.example.data.model.WirdStep
import com.example.data.model.ZikrPreset
import com.example.data.staticdata.ZikrData
import com.example.utils.SoundEffects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class TasbihUiState(
    val presets: List<ZikrPreset> = ZikrData.presets,
    val activeZikr: ZikrPreset = ZikrData.presets.first(),
    val currentCount: Int = 0,
    val target: Int = 33,
    val roundsCompleted: Int = 0,
    val allTimeTotal: Long = 0L,
    val todayTotal: Int = 0,
    val fatimaMode: Boolean = false,
    val fatimaStepIndex: Int = 0,
    val celebrationNonce: Long = 0L,
    val focusMode: Boolean = false,
    val activeWirdTitle: String? = null,
    val activeWirdSteps: List<WirdStep> = emptyList(),
    val wirdStepIndex: Int = 0
)

class TasbihViewModel(private val container: AppContainer) : ViewModel() {

    private val _fatimaMode = MutableStateFlow(false)
    private val _fatimaStep = MutableStateFlow(0)
    private val _celebrationNonce = MutableStateFlow(0L)
    private val _focusMode = MutableStateFlow(false)
    private val _activeWird = MutableStateFlow<Pair<WirdRoutineEntity, List<WirdStep>>?>(null)
    private val _wirdStepIndex = MutableStateFlow(0)

    private val dao = container.db.tasbihDao()

    private val customZikrs = dao.observeCustomZikrs()
    private val allStates = dao.observeAllStates()
    private val dailyLogs = dao.observeDailyLogs()

    val wirdRoutines: StateFlow<List<WirdRoutineEntity>> = dao.observeWirds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<TasbihUiState> = combine(
        container.prefs.prefsFlow,
        customZikrs,
        allStates,
        dailyLogs,
        combine(_fatimaMode, _fatimaStep, _celebrationNonce, _focusMode, _activeWird, _wirdStepIndex) { arr ->
            arr
        }
    ) { prefs, custom, states, dailies, extras ->
        val fm = extras[0] as Boolean
        val fs = extras[1] as Int
        val cn = extras[2] as Long
        val foc = extras[3] as Boolean
        @Suppress("UNCHECKED_CAST")
        val activeWirdPair = extras[4] as Pair<WirdRoutineEntity, List<WirdStep>>?
        val wirdIdx = extras[5] as Int

        val customMapped = custom.map {
            ZikrPreset(
                id = it.id,
                titleEn = it.titleEn,
                titleUr = it.titleUr,
                arabic = it.arabic,
                transliteration = it.transliteration,
                meaningEn = it.meaningEn,
                meaningUr = it.meaningUr,
                defaultTarget = it.defaultTarget,
                colorHex = it.colorHex,
                isCustom = true
            )
        }
        val allPresets = ZikrData.presets + customMapped

        val activeZikr = when {
            activeWirdPair != null && activeWirdPair.second.isNotEmpty() -> {
                val step = activeWirdPair.second[wirdIdx.coerceIn(0, activeWirdPair.second.lastIndex)]
                allPresets.find { it.id == step.zikrId } ?: ZikrPreset(
                    id = step.zikrId,
                    titleEn = step.title,
                    titleUr = step.title,
                    arabic = step.arabic,
                    transliteration = step.title,
                    meaningEn = activeWirdPair.first.title,
                    meaningUr = activeWirdPair.first.title,
                    defaultTarget = step.target
                )
            }
            fm -> ZikrData.fatimaSteps[fs.coerceIn(0, 2)].first
            else -> allPresets.find { it.id == prefs.activeZikrId } ?: ZikrData.presets.first()
        }

        val stateEntity = states.find { it.zikrId == activeZikr.id }
        val target = when {
            activeWirdPair != null && activeWirdPair.second.isNotEmpty() ->
                activeWirdPair.second[wirdIdx.coerceIn(0, activeWirdPair.second.lastIndex)].target
            fm -> ZikrData.fatimaSteps[fs.coerceIn(0, 2)].second
            else -> stateEntity?.targetCount ?: activeZikr.defaultTarget
        }

        val todayKey = todayDateKey()
        val todayTotal = dailies.filter { it.dateKey == todayKey }.sumOf { it.count }
        val totalAll = states.sumOf { it.allTimeTotal }

        TasbihUiState(
            presets = allPresets,
            activeZikr = activeZikr,
            currentCount = stateEntity?.currentCount ?: 0,
            target = target,
            roundsCompleted = stateEntity?.roundsCompleted ?: 0,
            allTimeTotal = totalAll,
            todayTotal = todayTotal,
            fatimaMode = fm,
            fatimaStepIndex = fs,
            celebrationNonce = cn,
            focusMode = foc,
            activeWirdTitle = activeWirdPair?.first?.title,
            activeWirdSteps = activeWirdPair?.second ?: emptyList(),
            wirdStepIndex = wirdIdx
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TasbihUiState())

    val allDailyLogs: StateFlow<List<TasbihDailyEntity>> = dailyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStatesList: StateFlow<List<TasbihStateEntity>> = allStates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectZikr(zikrId: String) {
        _fatimaMode.value = false
        _activeWird.value = null
        viewModelScope.launch {
            container.prefs.update { it.copy(activeZikrId = zikrId) }
        }
    }

    fun startFromName99(arabic: String, title: String, meaningEn: String, meaningUr: String) {
        val id = "name_${title.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")}"
        viewModelScope.launch {
            dao.insertCustomZikr(
                CustomZikrEntity(
                    id = id,
                    titleEn = title,
                    titleUr = arabic,
                    arabic = arabic,
                    transliteration = title,
                    meaningEn = meaningEn,
                    meaningUr = meaningUr,
                    defaultTarget = 99,
                    colorHex = 0xFFD9B45A
                )
            )
            _fatimaMode.value = false
            _activeWird.value = null
            container.prefs.update { it.copy(activeZikrId = id) }
        }
    }

    fun toggleFatimaMode() {
        _activeWird.value = null
        val next = !_fatimaMode.value
        _fatimaMode.value = next
        _fatimaStep.value = 0
        if (next) {
            viewModelScope.launch {
                ZikrData.fatimaSteps.forEach { (preset, tgt) ->
                    val existing = dao.getState(preset.id)
                    dao.upsertState(
                        (existing ?: TasbihStateEntity(preset.id, targetCount = tgt))
                            .copy(currentCount = 0, targetCount = tgt)
                    )
                }
            }
        }
    }

    fun toggleFocusMode() {
        _focusMode.value = !_focusMode.value
    }

    fun saveWirdRoutine(title: String, steps: List<WirdStep>) {
        if (title.isBlank() || steps.isEmpty()) return
        viewModelScope.launch {
            val arr = JSONArray()
            steps.forEach { s ->
                arr.put(
                    JSONObject().apply {
                        put("zikrId", s.zikrId)
                        put("title", s.title)
                        put("arabic", s.arabic)
                        put("target", s.target)
                    }
                )
            }
            dao.upsertWird(
                WirdRoutineEntity(
                    id = "wird_${UUID.randomUUID().toString().take(8)}",
                    title = title.trim(),
                    stepsJson = arr.toString()
                )
            )
        }
    }

    fun deleteWirdRoutine(id: String) {
        if (_activeWird.value?.first?.id == id) {
            _activeWird.value = null
        }
        viewModelScope.launch { dao.deleteWird(id) }
    }

    fun startWirdRoutine(entity: WirdRoutineEntity) {
        val steps = parseWirdSteps(entity.stepsJson)
        if (steps.isEmpty()) return
        _fatimaMode.value = false
        _activeWird.value = entity to steps
        _wirdStepIndex.value = 0
        viewModelScope.launch {
            steps.forEach { step ->
                val prev = dao.getState(step.zikrId)
                dao.upsertState((prev ?: TasbihStateEntity(step.zikrId)).copy(currentCount = 0, targetCount = step.target))
            }
        }
    }

    fun stopWird() {
        _activeWird.value = null
    }

    fun toggleChallengeToday(challengeId: String, dateKey: String) {
        viewModelScope.launch {
            container.prefs.update { cur ->
                val set = if (cur.activeChallengeId == challengeId) {
                    cur.challengeDaysCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                } else {
                    mutableSetOf()
                }
                if (!set.add(dateKey)) set.remove(dateKey)
                cur.copy(
                    activeChallengeId = challengeId,
                    challengeDaysCsv = set.sorted().joinToString(",")
                )
            }
        }
    }

    fun tap(soundEnabled: Boolean, autoNextRound: Boolean, onTargetReached: () -> Unit) {
        val current = uiState.value
        val zikrId = current.activeZikr.id
        viewModelScope.launch {
            val prevState = dao.getState(zikrId) ?: TasbihStateEntity(
                zikrId = zikrId,
                currentCount = 0,
                targetCount = current.target
            )
            val newCount = prevState.currentCount + 1
            val target = current.target
            val reachedTarget = target > 0 && newCount >= target

            val nextCount: Int
            val nextRounds: Int
            if (reachedTarget) {
                nextRounds = prevState.roundsCompleted + 1
                nextCount = if (autoNextRound || current.fatimaMode || _activeWird.value != null) 0 else newCount
                _celebrationNonce.value = System.currentTimeMillis()
                onTargetReached()

                val activeWirdPair = _activeWird.value
                when {
                    activeWirdPair != null -> {
                        if (soundEnabled) SoundEffects.playFatimaStepChime()
                        val nextWirdIdx = _wirdStepIndex.value + 1
                        if (nextWirdIdx < activeWirdPair.second.size) {
                            _wirdStepIndex.value = nextWirdIdx
                        } else {
                            dao.upsertWird(activeWirdPair.first.copy(completedCount = activeWirdPair.first.completedCount + 1))
                            _wirdStepIndex.value = 0
                            _activeWird.value = null
                        }
                    }
                    current.fatimaMode -> {
                        if (soundEnabled) SoundEffects.playFatimaStepChime()
                        val nextStep = _fatimaStep.value + 1
                        _fatimaStep.value = if (nextStep < ZikrData.fatimaSteps.size) nextStep else 0
                    }
                    else -> {
                        if (soundEnabled) SoundEffects.playTargetChime()
                    }
                }
            } else {
                nextCount = newCount
                nextRounds = prevState.roundsCompleted
                if (soundEnabled) SoundEffects.playTasbihClick()
            }

            dao.upsertState(
                prevState.copy(
                    currentCount = nextCount,
                    targetCount = current.target,
                    roundsCompleted = nextRounds,
                    allTimeTotal = prevState.allTimeTotal + 1,
                    updatedAt = System.currentTimeMillis()
                )
            )

            val dateKey = todayDateKey()
            val daily = dao.getDaily(dateKey, zikrId) ?: TasbihDailyEntity(dateKey, zikrId, 0)
            dao.upsertDaily(daily.copy(count = daily.count + 1))
        }
    }

    fun undo() {
        val current = uiState.value
        val zikrId = current.activeZikr.id
        viewModelScope.launch {
            val prev = dao.getState(zikrId) ?: return@launch
            if (prev.currentCount <= 0) return@launch
            dao.upsertState(
                prev.copy(
                    currentCount = (prev.currentCount - 1).coerceAtLeast(0),
                    allTimeTotal = (prev.allTimeTotal - 1).coerceAtLeast(0L)
                )
            )
            val dateKey = todayDateKey()
            val daily = dao.getDaily(dateKey, zikrId)
            if (daily != null && daily.count > 0) {
                dao.upsertDaily(daily.copy(count = daily.count - 1))
            }
        }
    }

    fun resetCurrentCount() {
        val current = uiState.value
        val zikrId = current.activeZikr.id
        viewModelScope.launch {
            val prev = dao.getState(zikrId) ?: TasbihStateEntity(zikrId, targetCount = current.target)
            dao.upsertState(prev.copy(currentCount = 0))
        }
    }

    fun setTargetForActive(newTarget: Int) {
        val current = uiState.value
        val zikrId = current.activeZikr.id
        viewModelScope.launch {
            val prev = dao.getState(zikrId) ?: TasbihStateEntity(zikrId)
            dao.upsertState(prev.copy(targetCount = newTarget))
        }
    }

    fun addCustomZikr(
        name: String,
        arabic: String,
        meaning: String,
        target: Int,
        colorHex: Long
    ) {
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        viewModelScope.launch {
            dao.insertCustomZikr(
                CustomZikrEntity(
                    id = id,
                    titleEn = name,
                    titleUr = name,
                    arabic = arabic.ifBlank { name },
                    transliteration = name,
                    meaningEn = meaning.ifBlank { "Personal Zikr" },
                    meaningUr = meaning.ifBlank { "ذاتی ذکر" },
                    defaultTarget = target,
                    colorHex = colorHex
                )
            )
            dao.upsertState(TasbihStateEntity(zikrId = id, targetCount = target))
            container.prefs.update { it.copy(activeZikrId = id) }
        }
    }

    private fun parseWirdSteps(json: String): List<WirdStep> {
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                WirdStep(
                    zikrId = o.getString("zikrId"),
                    title = o.getString("title"),
                    arabic = o.optString("arabic", ""),
                    target = o.optInt("target", 33)
                )
            }
        }.getOrDefault(emptyList())
    }

    private fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = TasbihViewModel(container) as T
    }
}
