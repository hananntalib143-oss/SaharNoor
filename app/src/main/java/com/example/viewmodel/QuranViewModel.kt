/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AyahHighlightEntity
import com.example.data.local.AyahNoteEntity
import com.example.data.local.CachedSurahEntity
import com.example.data.local.HifzCardEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.model.AppLang
import com.example.data.model.AyahItem
import com.example.data.staticdata.SurahListData
import com.example.utils.QuranAudioPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface SurahLoadState {
    data object Idle : SurahLoadState
    data object Loading : SurahLoadState
    data class Success(val ayahs: List<AyahItem>) : SurahLoadState
    data class Error(val message: String) : SurahLoadState
}

sealed interface AiExplainState {
    data object Idle : AiExplainState
    data class Loading(val ayahKey: String) : AiExplainState
    data class Success(val ayahKey: String, val text: String) : AiExplainState
    data class Error(val ayahKey: String, val message: String) : AiExplainState
}

sealed interface TafsirLoadState {
    data object Idle : TafsirLoadState
    data class Loading(val ayahKey: String) : TafsirLoadState
    data class Success(val ayahKey: String, val editionTitle: String, val text: String) : TafsirLoadState
    data class Error(val ayahKey: String, val message: String) : TafsirLoadState
}

class QuranViewModel(private val container: AppContainer) : ViewModel() {

    private val _surahState = MutableStateFlow<SurahLoadState>(SurahLoadState.Idle)
    val surahState: StateFlow<SurahLoadState> = _surahState.asStateFlow()

    private val _currentSurahNumber = MutableStateFlow(1)
    val currentSurahNumber: StateFlow<Int> = _currentSurahNumber.asStateFlow()

    private val _searchResults = MutableStateFlow<List<AyahItem>>(emptyList())
    val searchResults: StateFlow<List<AyahItem>> = _searchResults.asStateFlow()

    private val _searchingTranslation = MutableStateFlow(false)
    val searchingTranslation: StateFlow<Boolean> = _searchingTranslation.asStateFlow()

    private val _aiExplainState = MutableStateFlow<AiExplainState>(AiExplainState.Idle)
    val aiExplainState: StateFlow<AiExplainState> = _aiExplainState.asStateFlow()

    private val _tafsirState = MutableStateFlow<TafsirLoadState>(TafsirLoadState.Idle)
    val tafsirState: StateFlow<TafsirLoadState> = _tafsirState.asStateFlow()

    private val _tajweedMap = MutableStateFlow<Map<Int, String>>(emptyMap())
    val tajweedMap: StateFlow<Map<Int, String>> = _tajweedMap.asStateFlow()

    val ayahNotes: StateFlow<List<AyahNoteEntity>> = container.db.contentDao().observeAyahNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ayahHighlights: StateFlow<List<AyahHighlightEntity>> = container.db.contentDao().observeAyahHighlights()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedSurahs: StateFlow<List<CachedSurahEntity>> = container.db.contentDao().observeCachedSurahs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hifzProgress: StateFlow<List<HifzProgressEntity>> = container.db.contentDao().observeHifzProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hifzCards: StateFlow<List<HifzCardEntity>> = container.db.contentDao().observeHifzCards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadSurah(surahNumber: Int, urduEdition: String, autoPlayFromAyah: Int? = null) {
        _currentSurahNumber.value = surahNumber
        _surahState.value = SurahLoadState.Loading
        _tajweedMap.value = emptyMap()
        viewModelScope.launch {
            container.prefs.update { it.copy(lastReadSurah = surahNumber) }
            val result = container.quranApi.getSurahAyahs(surahNumber, urduEdition)
            result.fold(
                onSuccess = { ayahs ->
                    _surahState.value = SurahLoadState.Success(ayahs)
                    if (autoPlayFromAyah != null) {
                        val meta = SurahListData.all114.find { it.number == surahNumber }
                        QuranAudioPlayer.playSurahAyahs(
                            surahNumber = surahNumber,
                            surahTitle = meta?.englishName ?: "Surah $surahNumber",
                            ayahs = ayahs,
                            startAyahNumber = autoPlayFromAyah,
                            onNextSurah = { nextNum ->
                                loadSurah(nextNum, urduEdition, autoPlayFromAyah = 1)
                            }
                        )
                    }
                },
                onFailure = { err ->
                    _surahState.value = SurahLoadState.Error(err.localizedMessage ?: "Failed to load Surah.")
                }
            )
        }
    }

    fun loadTajweed(surahNumber: Int) {
        viewModelScope.launch {
            container.quranApi.getSurahTajweed(surahNumber).onSuccess { map ->
                _tajweedMap.value = map
            }
        }
    }

    fun loadAyahTafsir(surahNumber: Int, ayahNumber: Int, lang: AppLang) {
        val key = "$surahNumber:$ayahNumber"
        _tafsirState.value = TafsirLoadState.Loading(key)
        viewModelScope.launch {
            container.quranApi.getAyahTafsir(surahNumber, ayahNumber, lang).fold(
                onSuccess = { (title, txt) ->
                    _tafsirState.value = TafsirLoadState.Success(key, title, txt)
                },
                onFailure = { e ->
                    _tafsirState.value = TafsirLoadState.Error(key, e.localizedMessage ?: "Tafsir unavailable.")
                }
            )
        }
    }

    fun dismissTafsir() {
        _tafsirState.value = TafsirLoadState.Idle
    }

    fun downloadSurahForOffline(surahNumber: Int, urduEdition: String) {
        viewModelScope.launch {
            container.quranApi.getSurahAyahs(surahNumber, urduEdition)
        }
    }

    fun deleteCachedSurah(cacheKey: String) {
        viewModelScope.launch {
            container.db.contentDao().deleteCachedSurah(cacheKey)
        }
    }

    fun playAyah(surahNumber: Int, ayahNumber: Int, reciterId: String, urduEdition: String) {
        val loaded = (_surahState.value as? SurahLoadState.Success)?.ayahs
        if (loaded != null && _currentSurahNumber.value == surahNumber) {
            val meta = SurahListData.all114.find { it.number == surahNumber }
            QuranAudioPlayer.playSurahAyahs(
                surahNumber = surahNumber,
                surahTitle = meta?.englishName ?: "Surah $surahNumber",
                ayahs = loaded,
                startAyahNumber = ayahNumber,
                reciterId = reciterId,
                onNextSurah = { nextNum ->
                    loadSurah(nextNum, urduEdition, autoPlayFromAyah = 1)
                }
            )
        } else {
            loadSurah(surahNumber, urduEdition, autoPlayFromAyah = ayahNumber)
        }
    }

    fun searchTranslations(query: String) {
        viewModelScope.launch {
            _searchingTranslation.value = true
            _searchResults.value = container.quranApi.searchQuranTranslation(query)
            _searchingTranslation.value = false
        }
    }

    fun clearTranslationSearch() {
        _searchResults.value = emptyList()
    }

    fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            val existing = ayahNotes.value.find { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
            val next = (existing ?: AyahNoteEntity(surahNumber, ayahNumber)).copy(
                isBookmarked = !(existing?.isBookmarked ?: false),
                updatedAt = System.currentTimeMillis()
            )
            container.db.contentDao().upsertAyahNote(next)
            container.prefs.update { it.copy(lastReadSurah = surahNumber, lastReadAyah = ayahNumber) }
        }
    }

    fun setAyahHighlight(surahNumber: Int, ayahNumber: Int, colorIndex: Int, folderName: String) {
        viewModelScope.launch {
            container.db.contentDao().upsertHighlight(
                AyahHighlightEntity(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    colorIndex = colorIndex,
                    folderName = folderName.ifBlank { "My Ayat" },
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun removeAyahHighlight(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            container.db.contentDao().deleteHighlight(surahNumber, ayahNumber)
        }
    }

    fun saveAyahNote(surahNumber: Int, ayahNumber: Int, note: String) {
        viewModelScope.launch {
            val existing = ayahNotes.value.find { it.surahNumber == surahNumber && it.ayahNumber == ayahNumber }
            val next = (existing ?: AyahNoteEntity(surahNumber, ayahNumber)).copy(
                noteText = note.trim(),
                updatedAt = System.currentTimeMillis()
            )
            container.db.contentDao().upsertAyahNote(next)
        }
    }

    fun toggleHifzAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            val existing = hifzProgress.value.find { it.surahNumber == surahNumber }
            val set = existing?.memorizedAyahsCsv
                ?.split(",")
                ?.mapNotNull { it.toIntOrNull() }
                ?.toMutableSet()
                ?: mutableSetOf()
            val added = set.add(ayahNumber)
            if (!added) {
                set.remove(ayahNumber)
            } else {
                // Also register an SM-2 Spaced Repetition Card for Sabqi/Manzil review
                val id = "$surahNumber:$ayahNumber"
                if (hifzCards.value.none { it.id == id }) {
                    container.db.contentDao().upsertHifzCard(
                        HifzCardEntity(
                            id = id,
                            surahNumber = surahNumber,
                            ayahNumber = ayahNumber,
                            stage = "SABAQ"
                        )
                    )
                }
            }
            container.db.contentDao().upsertHifz(
                HifzProgressEntity(
                    surahNumber = surahNumber,
                    memorizedAyahsCsv = set.sorted().joinToString(","),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    /**
     * SM-2 spaced repetition review update.
     * quality: 1 = Hard/Forgot, 3 = Good (Sabqi), 5 = Easy (Manzil)
     */
    fun reviewHifzCard(card: HifzCardEntity, quality: Int) {
        viewModelScope.launch {
            val updated = applySm2(card, quality, System.currentTimeMillis())
            container.db.contentDao().upsertHifzCard(updated)
        }
    }

    fun explainAyahSimply(ayah: AyahItem, language: AppLang, level: String = "simple") {
        val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
        val surahName = SurahListData.all114.find { it.number == ayah.surahNumber }?.englishName ?: "Surah ${ayah.surahNumber}"
        _aiExplainState.value = AiExplainState.Loading(key)
        viewModelScope.launch {
            try {
                val text = container.aiRepository.explainAyahSimply(
                    surahName = surahName,
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    arabic = ayah.arabicText,
                    translation = if (language == AppLang.UR) ayah.urduText else ayah.englishText,
                    language = language,
                    level = level
                )
                _aiExplainState.value = AiExplainState.Success(key, text)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("QuranViewModel", "Explain Ayah failed for $key", e)
                _aiExplainState.value = AiExplainState.Error(
                    key,
                    e.message ?: e.localizedMessage ?: "Failed to explain verse."
                )
            }
        }
    }

    fun dismissExplain() {
        _aiExplainState.value = AiExplainState.Idle
    }

    companion object {
        fun applySm2(card: HifzCardEntity, quality: Int, nowMs: Long): HifzCardEntity {
            val q = quality.coerceIn(0, 5)
            val newReps: Int
            val newInterval: Int
            if (q < 3) {
                newReps = 0
                newInterval = 1
            } else {
                newReps = card.repetitions + 1
                newInterval = when (newReps) {
                    1 -> 1
                    2 -> 6
                    else -> (card.intervalDays * card.easeFactor).roundToInt().coerceAtLeast(6)
                }
            }
            val newEase = (card.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)))
                .coerceAtLeast(1.3)
            val newStage = when {
                newReps >= 4 -> "MANZIL"
                newReps >= 1 -> "SABQI"
                else -> "SABAQ"
            }
            return card.copy(
                stage = newStage,
                easeFactor = newEase,
                intervalDays = newInterval,
                repetitions = newReps,
                nextReviewMs = nowMs + newInterval * 86_400_000L
            )
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = QuranViewModel(container) as T
    }
}
