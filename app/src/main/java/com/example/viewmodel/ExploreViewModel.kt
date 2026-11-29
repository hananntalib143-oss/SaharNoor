package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLang
import com.example.data.model.ChatMessage
import com.example.data.model.HadithItem
import com.example.data.model.MasjidPlace
import com.example.data.staticdata.HadithData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface MasjidsUiState {
    data object Idle : MasjidsUiState
    data object Loading : MasjidsUiState
    data class Success(val places: List<MasjidPlace>) : MasjidsUiState
    data class Error(val message: String) : MasjidsUiState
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

    // Ask SaharNoor AI Chat state
    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isAiStreaming = MutableStateFlow(false)
    val isAiStreaming: StateFlow<Boolean> = _isAiStreaming.asStateFlow()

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

    fun askSaharNoor(question: String, language: AppLang) {
        val q = question.trim()
        if (q.isEmpty() || _isAiStreaming.value) return

        val userMsg = ChatMessage(id = UUID.randomUUID().toString(), isUser = true, text = q)
        val botId = UUID.randomUUID().toString()
        val placeholder = ChatMessage(id = botId, isUser = false, text = "", isStreaming = true)

        _messages.value = _messages.value + userMsg + placeholder
        _isAiStreaming.value = true

        viewModelScope.launch {
            container.aiRepository.streamAskSaharNoor(q, language)
                .catch { e ->
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == botId) {
                            msg.copy(
                                text = e.localizedMessage ?: "Request failed.",
                                isStreaming = false,
                                isError = true
                            )
                        } else msg
                    }
                    _isAiStreaming.value = false
                }
                .collect { accumulated ->
                    _messages.value = _messages.value.map { msg ->
                        if (msg.id == botId) {
                            msg.copy(text = accumulated, isStreaming = true)
                        } else msg
                    }
                }

            _messages.value = _messages.value.map { msg ->
                if (msg.id == botId) msg.copy(isStreaming = false) else msg
            }
            _isAiStreaming.value = false
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ExploreViewModel(container) as T
    }
}
