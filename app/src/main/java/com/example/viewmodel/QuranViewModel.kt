package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AyahNoteEntity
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

    val ayahNotes: StateFlow<List<AyahNoteEntity>> = container.db.contentDao().observeAyahNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hifzProgress: StateFlow<List<HifzProgressEntity>> = container.db.contentDao().observeHifzProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadSurah(surahNumber: Int, urduEdition: String, autoPlayFromAyah: Int? = null) {
        _currentSurahNumber.value = surahNumber
        _surahState.value = SurahLoadState.Loading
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
            if (!set.add(ayahNumber)) {
                set.remove(ayahNumber)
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

    fun explainAyahSimply(ayah: AyahItem, language: AppLang) {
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
                    language = language
                )
                _aiExplainState.value = AiExplainState.Success(key, text)
            } catch (e: Exception) {
                _aiExplainState.value = AiExplainState.Error(
                    key,
                    e.localizedMessage ?: "Failed to explain verse."
                )
            }
        }
    }

    fun dismissExplain() {
        _aiExplainState.value = AiExplainState.Idle
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = QuranViewModel(container) as T
    }
}
