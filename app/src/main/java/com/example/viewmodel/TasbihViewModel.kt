package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CustomZikrEntity
import com.example.data.local.TasbihDailyEntity
import com.example.data.local.TasbihStateEntity
import com.example.data.model.ZikrPreset
import com.example.data.staticdata.ZikrData
import com.example.utils.SoundEffects
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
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
    val focusMode: Boolean = false
)

class TasbihViewModel(private val container: AppContainer) : ViewModel() {

    private val _fatimaMode = MutableStateFlow(false)
    private val _fatimaStep = MutableStateFlow(0)
    private val _celebrationNonce = MutableStateFlow(0L)
    private val _focusMode = MutableStateFlow(false)

    private val dao = container.db.tasbihDao()

    private val customZikrs = dao.observeCustomZikrs()
    private val allStates = dao.observeAllStates()
    private val dailyLogs = dao.observeDailyLogs()

    val uiState: StateFlow<TasbihUiState> = combine(
        container.prefs.prefsFlow,
        customZikrs,
        allStates,
        dailyLogs,
        combine(_fatimaMode, _fatimaStep, _celebrationNonce, _focusMode) { fm, fs, cn, foc ->
            listOf(fm, fs, cn, foc)
        }
    ) { prefs, custom, states, dailies, extras ->
        val fm = extras[0] as Boolean
        val fs = extras[1] as Int
        val cn = extras[2] as Long
        val foc = extras[3] as Boolean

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

        val activeZikr = if (fm) {
            ZikrData.fatimaSteps[fs.coerceIn(0, 2)].first
        } else {
            allPresets.find { it.id == prefs.activeZikrId } ?: ZikrData.presets.first()
        }

        val stateEntity = states.find { it.zikrId == activeZikr.id }
        val target = if (fm) {
            ZikrData.fatimaSteps[fs.coerceIn(0, 2)].second
        } else {
            stateEntity?.targetCount ?: activeZikr.defaultTarget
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
            focusMode = foc
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, TasbihUiState())

    val allDailyLogs: StateFlow<List<TasbihDailyEntity>> = dailyLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStatesList: StateFlow<List<TasbihStateEntity>> = allStates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectZikr(zikrId: String) {
        _fatimaMode.value = false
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
            container.prefs.update { it.copy(activeZikrId = id) }
        }
    }

    fun toggleFatimaMode() {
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
            val target = current.target // 0 means unlimited
            val reachedTarget = target > 0 && newCount >= target

            val nextCount: Int
            val nextRounds: Int
            if (reachedTarget) {
                nextRounds = prevState.roundsCompleted + 1
                nextCount = if (autoNextRound || current.fatimaMode) 0 else newCount
                _celebrationNonce.value = System.currentTimeMillis()
                onTargetReached()
                if (current.fatimaMode) {
                    if (soundEnabled) SoundEffects.playFatimaStepChime()
                    val nextStep = _fatimaStep.value + 1
                    if (nextStep < ZikrData.fatimaSteps.size) {
                        _fatimaStep.value = nextStep
                    } else {
                        _fatimaStep.value = 0
                    }
                } else {
                    if (soundEnabled) SoundEffects.playTargetChime()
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

    private fun todayDateKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = TasbihViewModel(container) as T
    }
}
