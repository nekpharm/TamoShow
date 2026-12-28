package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.M3uPlaylistRepository
import com.example.data.PreferencesRepository
import com.example.data.SportsCatalog
import com.example.data.UserPreferences
import com.example.model.AudioTrack
import com.example.model.CameraAngle
import com.example.model.ChannelCategory
import com.example.model.CustomStream
import com.example.model.EventStatus
import com.example.model.LiveChannel
import com.example.model.SportCategory
import com.example.model.SportEvent
import com.example.model.VideoQuality
import kotlinx.coroutines.delay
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
    val selectedCategory: ChannelCategory = ChannelCategory.ALL,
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
    val activeEventId: String? = null,
    val activeCustomStream: CustomStream? = null,
    val activeLiveChannel: LiveChannel? = null,
    val isPlaying: Boolean = true,
    val progress: Float = 0.72f,
    val cameraAngle: CameraAngle = CameraAngle.MAIN,
    val isFullscreen: Boolean = false,
    val activeMomentId: String? = null
)

data class SportsUiState(
    val allEvents: List<SportEvent> = SportsCatalog.events,
    val selectedCategory: SportCategory = SportCategory.ALL,
    val selectedDateGroup: String = "Все",
    val searchQuery: String = "",
    val isSearchActive: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val revealedSpoilerIds: Set<String> = emptySet(),
    val player: PlayerState = PlayerState(),
    val liveTv: LiveChannelsState = LiveChannelsState()
) {
    val filteredEvents: List<SportEvent>
        get() = allEvents.filter { event ->
            val matchesCategory = selectedCategory == SportCategory.ALL || event.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                event.homeName.lowercase().contains(q) ||
                event.awayName.lowercase().contains(q) ||
                event.competition.lowercase().contains(q) ||
                event.category.label.lowercase().contains(q)
            matchesCategory && matchesQuery
        }

    val liveEvents: List<SportEvent>
        get() = filteredEvents.filter { it.status == EventStatus.LIVE }

    val upcomingEvents: List<SportEvent>
        get() = filteredEvents.filter { it.status == EventStatus.UPCOMING }

    val replayEvents: List<SportEvent>
        get() = filteredEvents.filter { it.status == EventStatus.REPLAY }

    val heroEvent: SportEvent?
        get() = liveEvents.firstOrNull { it.isTitleEvent }
            ?: liveEvents.firstOrNull()
            ?: filteredEvents.firstOrNull()

    val scheduleEvents: List<SportEvent>
        get() = filteredEvents.filter { event ->
            selectedDateGroup == "Все" || event.dateGroup == selectedDateGroup
        }

    val favoriteEvents: List<SportEvent>
        get() = allEvents.filter { it.id in preferences.favoriteIds }

    val favoriteChannels: List<LiveChannel>
        get() = liveTv.channels.filter { it.id in preferences.favoriteChannelIds }

    val remindedEvents: List<SportEvent>
        get() = allEvents.filter { it.id in preferences.reminderIds }

    val activeEvent: SportEvent?
        get() = allEvents.firstOrNull { it.id == player.activeEventId }

    fun isScoreHidden(event: SportEvent): Boolean {
        if (!preferences.spoilerFree) return false
        if (event.id in revealedSpoilerIds) return false
        return event.status != EventStatus.UPCOMING
    }
}

class SportsViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    private val _selectedCategory = MutableStateFlow(SportCategory.ALL)
    private val _selectedDateGroup = MutableStateFlow("Все")
    private val _searchQuery = MutableStateFlow("")
    private val _isSearchActive = MutableStateFlow(false)
    private val _revealedSpoilerIds = MutableStateFlow<Set<String>>(emptySet())
    private val _playerState = MutableStateFlow(PlayerState())
    private val _liveTvState = MutableStateFlow(LiveChannelsState())

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<SportsUiState> = combine(
        prefsRepo.preferencesFlow,
        _selectedCategory,
        _selectedDateGroup,
        combine(_searchQuery, _isSearchActive) { q, active -> q to active },
        combine(_revealedSpoilerIds, _playerState, _liveTvState) { revealed, player, liveTv ->
            Triple(revealed, player, liveTv)
        }
    ) { prefs, category, dateGroup, (query, searchActive), (revealed, player, liveTv) ->
        SportsUiState(
            selectedCategory = category,
            selectedDateGroup = dateGroup,
            searchQuery = query,
            isSearchActive = searchActive,
            preferences = prefs,
            revealedSpoilerIds = revealed,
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

        // Gentle playback progress tick for curated interactive match center
        viewModelScope.launch {
            while (true) {
                delay(1_200L)
                val current = _playerState.value
                if (
                    current.activeEventId != null &&
                    current.activeCustomStream == null &&
                    current.activeLiveChannel == null &&
                    current.isPlaying
                ) {
                    _playerState.update { state ->
                        val next = (state.progress + 0.0025f).coerceAtMost(1f)
                        state.copy(progress = if (next >= 1f) 0f else next)
                    }
                }
            }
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

    fun updatePlaylistUrl(newUrl: String): Boolean {
        val trimmed = newUrl.trim()
        if (!trimmed.startsWith("https://", ignoreCase = true)) {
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
            activeEventId = null,
            activeCustomStream = null,
            activeLiveChannel = channel,
            isPlaying = true,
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

    fun selectCategory(category: SportCategory) {
        _selectedCategory.value = category
    }

    fun selectDateGroup(group: String) {
        _selectedDateGroup.value = group
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
        if (!active) _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(eventId: String) {
        viewModelScope.launch {
            val wasFavorite = eventId in uiState.value.preferences.favoriteIds
            prefsRepo.toggleFavorite(eventId)
            _messages.tryEmit(
                if (wasFavorite) "Удалено из избранного" else "Добавлено в избранное"
            )
        }
    }

    fun toggleReminder(eventId: String) {
        viewModelScope.launch {
            val wasReminded = eventId in uiState.value.preferences.reminderIds
            prefsRepo.toggleReminder(eventId)
            _messages.tryEmit(
                if (wasReminded) "Напоминание отключено" else "Напомним перед началом эфира"
            )
        }
    }

    fun toggleSpoilerFree(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setSpoilerFree(enabled)
            if (!enabled) _revealedSpoilerIds.value = emptySet()
            _messages.tryEmit(
                if (enabled) "Режим «Без спойлеров» включён" else "Счёт снова отображается"
            )
        }
    }

    fun revealSpoiler(eventId: String) {
        _revealedSpoilerIds.update { current ->
            if (eventId in current) current - eventId else current + eventId
        }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun setVideoQuality(quality: VideoQuality) {
        viewModelScope.launch {
            prefsRepo.setQuality(quality)
            _messages.tryEmit("Качество: ${quality.label}")
        }
    }

    fun setAudioTrack(track: AudioTrack) {
        viewModelScope.launch {
            prefsRepo.setAudioTrack(track)
            _messages.tryEmit("Звук: ${track.label}")
        }
    }

    fun openEvent(event: SportEvent) {
        val initialProgress = when (event.status) {
            EventStatus.LIVE -> event.moments.lastOrNull()?.progress ?: 0.65f
            EventStatus.REPLAY -> 0.08f
            EventStatus.UPCOMING -> 0f
        }
        _playerState.value = PlayerState(
            activeEventId = event.id,
            activeCustomStream = null,
            activeLiveChannel = null,
            isPlaying = event.status != EventStatus.UPCOMING,
            progress = initialProgress,
            cameraAngle = CameraAngle.MAIN,
            isFullscreen = false,
            activeMomentId = event.moments.lastOrNull()?.id
        )
    }

    fun openCustomStream(stream: CustomStream) {
        _playerState.value = PlayerState(
            activeEventId = null,
            activeCustomStream = stream,
            activeLiveChannel = null,
            isPlaying = true,
            progress = 0f,
            cameraAngle = CameraAngle.MAIN,
            isFullscreen = false
        )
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

    fun togglePlayPause() {
        _playerState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun seekTo(progress: Float, momentId: String? = null) {
        _playerState.update {
            it.copy(
                progress = progress.coerceIn(0f, 1f),
                activeMomentId = momentId ?: it.activeMomentId
            )
        }
    }

    fun skipDelta(delta: Float) {
        _playerState.update { it.copy(progress = (it.progress + delta).coerceIn(0f, 1f)) }
    }

    fun setCameraAngle(angle: CameraAngle) {
        _playerState.update { it.copy(cameraAngle = angle) }
    }

    fun setFullscreen(fullscreen: Boolean) {
        _playerState.update { it.copy(isFullscreen = fullscreen) }
    }

    fun closePlayer() {
        _playerState.update { it.copy(isFullscreen = false) }
    }
}
