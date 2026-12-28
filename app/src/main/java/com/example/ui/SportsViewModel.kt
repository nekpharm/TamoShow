package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.M3uPlaylistRepository
import com.example.data.PreferencesRepository
import com.example.data.UserPreferences
import com.example.model.ChannelCategory
import com.example.model.CustomStream
import com.example.model.LiveChannel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LiveChannelsState(
    val channels: List<LiveChannel> = M3uPlaylistRepository.starterChannels,
    val selectedCategory: ChannelCategory = ChannelCategory.FOOTBALL,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val lastUpdatedCount: Int = 0
) {
    val filteredChannels: List<LiveChannel>
        get() = channels.filter { ch ->
            val matchesCat = selectedCategory == ChannelCategory.ALL || ch.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                ch.group.lowercase().contains(q) ||
                ch.category.label.lowercase().contains(q)
            matchesCat && matchesQuery
        }
}

data class PlayerState(
    val activeCustomStream: CustomStream? = null,
    val activeLiveChannel: LiveChannel? = null,
    val isFullscreen: Boolean = false
)

data class SportsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val player: PlayerState = PlayerState(),
    val liveTv: LiveChannelsState = LiveChannelsState()
) {
    val favoriteChannels: List<LiveChannel>
        get() = liveTv.channels.filter { it.id in preferences.favoriteChannelIds }
}

class SportsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    private val _playerState = MutableStateFlow(PlayerState())
    private val _liveTvState = MutableStateFlow(LiveChannelsState())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<SportsUiState> = combine(
        prefsRepo.preferencesFlow,
        _playerState,
        _liveTvState
    ) { prefs, player, liveTv ->
        SportsUiState(
            preferences = prefs,
            player = player,
            liveTv = liveTv
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SportsUiState()
    )

    init {
        viewModelScope.launch {
            val savedUrl = prefsRepo.preferencesFlow.first().playlistUrl
            loadLiveChannels(savedUrl, showToast = false)
        }
    }

    fun loadLiveChannels(
        url: String = uiState.value.preferences.playlistUrl,
        showToast: Boolean = true
    ) {
        viewModelScope.launch {
            _liveTvState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = M3uPlaylistRepository.fetchPlaylist(url)
            result.onSuccess { list ->
                _liveTvState.update {
                    it.copy(
                        channels = list,
                        isLoading = false,
                        errorMessage = null,
                        lastUpdatedCount = list.size
                    )
                }
                if (showToast) {
                    _messages.tryEmit("Загружено каналов: ${list.size}")
                }
            }.onFailure { err ->
                _liveTvState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Не удалось загрузить плейлист"
                    )
                }
                if (showToast) {
                    _messages.tryEmit("Не удалось обновить список каналов")
                }
            }
        }
    }

    fun selectPlaylistPreset(presetUrl: String) {
        viewModelScope.launch {
            prefsRepo.setPlaylistUrl(presetUrl)
            loadLiveChannels(presetUrl, showToast = true)
        }
    }

    fun updatePlaylistUrl(newUrl: String): Boolean {
        val trimmed = newUrl.trim()
        if (
            !trimmed.startsWith("https://", ignoreCase = true) &&
            !trimmed.startsWith("preset://", ignoreCase = true)
        ) {
            _messages.tryEmit("Ссылка на плейлист должна начинаться с https://")
            return false
        }
        viewModelScope.launch {
            prefsRepo.setPlaylistUrl(trimmed)
            loadLiveChannels(trimmed, showToast = true)
        }
        return true
    }

    fun resetDefaultPlaylist() {
        viewModelScope.launch {
            val url = M3uPlaylistRepository.DEFAULT_SPORTS_PLAYLIST_URL
            prefsRepo.setPlaylistUrl(url)
            loadLiveChannels(url, showToast = true)
        }
    }

    fun selectChannelCategory(category: ChannelCategory) {
        _liveTvState.update { it.copy(selectedCategory = category) }
    }

    fun updateChannelSearch(query: String) {
        _liveTvState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavoriteChannel(channelId: String) {
        viewModelScope.launch {
            val wasFav = channelId in uiState.value.preferences.favoriteChannelIds
            prefsRepo.toggleFavoriteChannel(channelId)
            _messages.tryEmit(
                if (wasFav) "Канал убран из избранного" else "Канал добавлен в избранное"
            )
        }
    }

    fun openLiveChannel(channel: LiveChannel) {
        _playerState.value = PlayerState(
            activeCustomStream = null,
            activeLiveChannel = channel,
            isFullscreen = false
        )
    }

    fun openCustomStream(stream: CustomStream) {
        _playerState.value = PlayerState(
            activeCustomStream = stream,
            activeLiveChannel = null,
            isFullscreen = false
        )
    }

    fun playAdjacentChannel(step: Int) {
        val current = _playerState.value.activeLiveChannel ?: return
        val pool = _liveTvState.value.filteredChannels.ifEmpty { _liveTvState.value.channels }
        if (pool.isEmpty()) return
        val index = pool.indexOfFirst { it.id == current.id }
        val targetIndex = if (index < 0) 0 else (index + step + pool.size) % pool.size
        openLiveChannel(pool[targetIndex])
    }

    fun addCustomStream(title: String, url: String): Boolean {
        val cleanTitle = title.trim()
        val cleanUrl = url.trim()
        if (cleanTitle.isEmpty()) {
            _messages.tryEmit("Укажите название потока")
            return false
        }
        if (!cleanUrl.startsWith("https://", ignoreCase = true)) {
            _messages.tryEmit("Поддерживаются только безопасные ссылки https://")
            return false
        }
        viewModelScope.launch {
            prefsRepo.addCustomStream(cleanTitle, cleanUrl)
            _messages.tryEmit("Поток «$cleanTitle» добавлен")
        }
        return true
    }

    fun removeCustomStream(streamId: String) {
        viewModelScope.launch {
            prefsRepo.removeCustomStream(streamId)
            _messages.tryEmit("Поток удалён")
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _playerState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun closePlayer() {
        _playerState.update { it.copy(isFullscreen = false) }
    }
}
