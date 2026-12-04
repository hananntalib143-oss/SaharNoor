/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AiChatMessageEntity
import com.example.data.model.AppLang
import com.example.data.model.ChatMessage
import com.example.data.model.DuaItem
import com.example.data.model.HadithItem
import com.example.data.model.MasjidPlace
import com.example.data.remote.StudyPlanResult
import com.example.data.remote.WeeklyReflectionResult
import com.example.data.staticdata.DuasData
import com.example.data.staticdata.HadithData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface MasjidsUiState {
    data object Idle : MasjidsUiState
    data object Loading : MasjidsUiState
    data class Success(val places: List<MasjidPlace>) : MasjidsUiState
    data class Error(val message: String) : MasjidsUiState
}

sealed interface SmartDuaUiState {
    data object Idle : SmartDuaUiState
    data object Loading : SmartDuaUiState
    data class Success(val matches: List<Pair<DuaItem, String>>) : SmartDuaUiState
    data class Error(val message: String) : SmartDuaUiState
}

sealed interface WeeklyReflectionUiState {
    data object Idle : WeeklyReflectionUiState
    data object Loading : WeeklyReflectionUiState
    data class Success(val result: WeeklyReflectionResult) : WeeklyReflectionUiState
    data class Error(val message: String) : WeeklyReflectionUiState
}

sealed interface StudyPlanUiState {
    data object Idle : StudyPlanUiState
    data object Loading : StudyPlanUiState
    data class Success(val result: StudyPlanResult) : StudyPlanUiState
    data class Error(val message: String) : StudyPlanUiState
}

class ExploreViewModel(private val container: AppContainer) : ViewModel() {

    // Hadith state
    private val _hadithList = MutableStateFlow<List<HadithItem>>(HadithData.starterSet)
    val hadithList: StateFlow<List<HadithItem>> = _hadithList.asStateFlow()

    private val _hadithLoading = MutableStateFlow(false)
    val hadithLoading: StateFlow<Boolean> = _hadithLoading.asStateFlow()

    private val _selectedCollection = MutableStateFlow("starter")
    val selectedCollection: StateFlow<String> = _selectedCollection.asStateFlow()

    // Masjids state
    private val _masjidsState = MutableStateFlow<MasjidsUiState>(MasjidsUiState.Idle)
    val masjidsState: StateFlow<MasjidsUiState> = _masjidsState.asStateFlow()

    // Ask SaharNoor AI Chat state (Room-persisted + active streaming buffer)
    private val _streamingMsg = MutableStateFlow<ChatMessage?>(null)
    val messages: StateFlow<List<ChatMessage>> = combine(
        container.db.contentDao().observeAiHistory(),
        _streamingMsg
    ) { saved, streaming ->
        val list = saved.map {
            ChatMessage(
                id = it.id,
                isUser = it.isUser,
                text = it.text,
                isStreaming = false,
                isError = false,
                feedback = it.feedback
            )
        }
        if (streaming != null) list + streaming else list
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _isAiStreaming = MutableStateFlow(false)
    val isAiStreaming: StateFlow<Boolean> = _isAiStreaming.asStateFlow()

    private val _smartDuaState = MutableStateFlow<SmartDuaUiState>(SmartDuaUiState.Idle)
    val smartDuaState: StateFlow<SmartDuaUiState> = _smartDuaState.asStateFlow()

    private val _weeklyReflectionState = MutableStateFlow<WeeklyReflectionUiState>(WeeklyReflectionUiState.Idle)
    val weeklyReflectionState: StateFlow<WeeklyReflectionUiState> = _weeklyReflectionState.asStateFlow()

    private val _studyPlanState = MutableStateFlow<StudyPlanUiState>(StudyPlanUiState.Idle)
    val studyPlanState: StateFlow<StudyPlanUiState> = _studyPlanState.asStateFlow()

    fun selectHadithCollection(key: String) {
        _selectedCollection.value = key
        _hadithLoading.value = true
        viewModelScope.launch {
            _hadithList.value = container.hadithApi.fetchCollection(key)
            _hadithLoading.value = false
        }
    }

    fun loadNearbyMasjids(lat: Double, lon: Double, includeHalalFood: Boolean) {
        _masjidsState.value = MasjidsUiState.Loading
        viewModelScope.launch {
            container.placesApi.findNearbyMasjids(
                lat = lat,
                lon = lon,
                radiusMeters = 5000,
                includeHalalFood = includeHalalFood
            ).fold(
                onSuccess = { list ->
                    _masjidsState.value = MasjidsUiState.Success(list)
                },
                onFailure = { err ->
                    _masjidsState.value = MasjidsUiState.Error(
                        err.localizedMessage ?: "Could not fetch nearby masjids."
                    )
                }
            )
        }
    }

    fun askSaharNoor(question: String, language: AppLang, level: String = "simple") {
        val q = question.trim()
        if (q.isEmpty() || _isAiStreaming.value) return

        val priorHistory = messages.value
            .filter { !it.isError && !it.isStreaming && it.text.isNotBlank() }
            .map { it.isUser to it.text.replace(Regex("""\[\[ACTION:[^\]]+]]"""), "").trim() }

        val now = System.currentTimeMillis()
        val userEntity = AiChatMessageEntity(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = q,
            createdAt = now
        )
        val botId = UUID.randomUUID().toString()
        _streamingMsg.value = ChatMessage(id = botId, isUser = false, text = "", isStreaming = true)
        _isAiStreaming.value = true

        viewModelScope.launch {
            try {
                container.db.contentDao().upsertAiMessage(userEntity)
                var finalAccumulated = ""
                var hadError = false
                container.aiRepository.streamAskSaharNoor(q, language, level, priorHistory)
                    .catch { e ->
                        if (e is CancellationException) throw e
                        hadError = true
                        Log.e("ExploreViewModel", "Ask SaharNoor stream error", e)
                        _streamingMsg.value = ChatMessage(
                            id = botId,
                            isUser = false,
                            text = e.message ?: e.localizedMessage ?: "Request failed.",
                            isStreaming = false,
                            isError = true
                        )
                    }
                    .collect { accumulated ->
                        finalAccumulated = accumulated
                        _streamingMsg.value = ChatMessage(
                            id = botId,
                            isUser = false,
                            text = accumulated,
                            isStreaming = true
                        )
                    }

                if (!hadError && finalAccumulated.isNotBlank()) {
                    container.db.contentDao().upsertAiMessage(
                        AiChatMessageEntity(
                            id = botId,
                            isUser = false,
                            text = finalAccumulated,
                            createdAt = System.currentTimeMillis()
                        )
                    )
                    _streamingMsg.value = null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ExploreViewModel", "Ask SaharNoor unexpected error", e)
                _streamingMsg.value = ChatMessage(
                    id = botId,
                    isUser = false,
                    text = e.message ?: e.localizedMessage ?: "Request failed.",
                    isStreaming = false,
                    isError = true
                )
            } finally {
                _isAiStreaming.value = false
            }
        }
    }

    fun setMessageFeedback(messageId: String, feedback: Int) {
        viewModelScope.launch {
            val cur = messages.value.find { it.id == messageId } ?: return@launch
            val next = if (cur.feedback == feedback) 0 else feedback
            container.db.contentDao().upsertAiMessage(
                AiChatMessageEntity(
                    id = cur.id,
                    isUser = cur.isUser,
                    text = cur.text,
                    feedback = next
                )
            )
        }
    }

    fun clearChat() {
        _streamingMsg.value = null
        _isAiStreaming.value = false
        viewModelScope.launch {
            container.db.contentDao().clearAiHistory()
        }
    }

    fun findMatchingDuas(situation: String, language: AppLang) {
        val clean = situation.trim()
        if (clean.isEmpty()) return
        _smartDuaState.value = SmartDuaUiState.Loading
        viewModelScope.launch {
            try {
                val catalog = DuasData.all.joinToString("\n") {
                    "${it.id} | ${it.titleEn} | ${it.categoryId} | ${it.reference}"
                }
                val hits = container.aiRepository.findSmartDuas(clean, catalog, language)
                val paired = hits.mapNotNull { hit ->
                    val dua = DuasData.all.find { it.id == hit.duaId }
                    if (dua != null) dua to hit.reason else null
                }
                if (paired.isEmpty()) {
                    _smartDuaState.value = SmartDuaUiState.Error("No verified Dua IDs matched. Try describing another feeling or topic.")
                } else {
                    _smartDuaState.value = SmartDuaUiState.Success(paired)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ExploreViewModel", "Smart Dua Finder error", e)
                _smartDuaState.value = SmartDuaUiState.Error(e.localizedMessage ?: "Failed to find Duas.")
            }
        }
    }

    fun generateWeeklyReflection(
        prayersLogged7d: Int,
        tasbihTotal7d: Long,
        quranPagesTotal: Int,
        sadaqahCount: Int,
        language: AppLang
    ) {
        _weeklyReflectionState.value = WeeklyReflectionUiState.Loading
        viewModelScope.launch {
            try {
                val res = container.aiRepository.generateWeeklyReflection(
                    prayersLogged7d = prayersLogged7d,
                    tasbihTotal7d = tasbihTotal7d,
                    quranPagesTotal = quranPagesTotal,
                    sadaqahCount = sadaqahCount,
                    language = language
                )
                _weeklyReflectionState.value = WeeklyReflectionUiState.Success(res)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ExploreViewModel", "Weekly reflection error", e)
                _weeklyReflectionState.value = WeeklyReflectionUiState.Error(e.localizedMessage ?: "Unable to reflect right now.")
            }
        }
    }

    fun generateStudyPlan(goal: String, minutesPerDay: Int, language: AppLang) {
        val g = goal.trim().ifBlank { "Complete a calm Qur'an reading routine" }
        _studyPlanState.value = StudyPlanUiState.Loading
        viewModelScope.launch {
            try {
                val res = container.aiRepository.generateStudyPlan(g, minutesPerDay, language)
                _studyPlanState.value = StudyPlanUiState.Success(res)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ExploreViewModel", "Study planner error", e)
                _studyPlanState.value = StudyPlanUiState.Error(e.localizedMessage ?: "Unable to create study plan.")
            }
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ExploreViewModel(container) as T
    }
}
