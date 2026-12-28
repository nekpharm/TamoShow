package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AudioTrack
import com.example.model.CustomStream
import com.example.model.VideoQuality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cleanSportDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "clean_sport_prefs"
)

data class UserPreferences(
    val favoriteIds: Set<String> = emptySet(),
    val favoriteChannelIds: Set<String> = emptySet(),
    val reminderIds: Set<String> = emptySet(),
    val spoilerFree: Boolean = false,
    val darkTheme: Boolean = true,
    val quality: VideoQuality = VideoQuality.AUTO,
    val audioTrack: AudioTrack = AudioTrack.COMMENTARY,
    val customStreams: List<CustomStream> = emptyList(),
    val playlistUrl: String = M3uPlaylistRepository.DEFAULT_SPORTS_PLAYLIST_URL
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_event_ids")
        val FAVORITE_CHANNELS = stringSetPreferencesKey("favorite_channel_ids")
        val REMINDERS = stringSetPreferencesKey("reminder_event_ids")
        val SPOILER_FREE = booleanPreferencesKey("spoiler_free_mode")
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        val QUALITY = stringPreferencesKey("video_quality")
        val AUDIO = stringPreferencesKey("audio_track")
        val CUSTOM_STREAMS = stringSetPreferencesKey("custom_streams")
        val PLAYLIST_URL = stringPreferencesKey("m3u_playlist_url")
    }

    val preferencesFlow: Flow<UserPreferences> = context.cleanSportDataStore.data.map { prefs ->
        val qualityName = prefs[Keys.QUALITY] ?: VideoQuality.AUTO.name
        val audioName = prefs[Keys.AUDIO] ?: AudioTrack.COMMENTARY.name
        val streams = (prefs[Keys.CUSTOM_STREAMS] ?: emptySet())
            .mapNotNull { encoded ->
                val parts = encoded.split("|||")
                if (parts.size == 3) {
                    CustomStream(id = parts[0], title = parts[1], url = parts[2])
                } else {
                    null
                }
            }
            .sortedBy { it.title }

        UserPreferences(
            favoriteIds = prefs[Keys.FAVORITES] ?: emptySet(),
            favoriteChannelIds = prefs[Keys.FAVORITE_CHANNELS] ?: emptySet(),
            reminderIds = prefs[Keys.REMINDERS] ?: emptySet(),
            spoilerFree = prefs[Keys.SPOILER_FREE] ?: false,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            quality = runCatching { VideoQuality.valueOf(qualityName) }.getOrDefault(VideoQuality.AUTO),
            audioTrack = runCatching { AudioTrack.valueOf(audioName) }.getOrDefault(AudioTrack.COMMENTARY),
            customStreams = streams,
            playlistUrl = prefs[Keys.PLAYLIST_URL]
                ?.takeIf {
                    it.startsWith("https://", ignoreCase = true) ||
                        it.startsWith("preset://", ignoreCase = true)
                }
                ?: M3uPlaylistRepository.DEFAULT_SPORTS_PLAYLIST_URL
        )
    }

    suspend fun toggleFavorite(eventId: String) {
        context.cleanSportDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(eventId)) current.remove(eventId)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun toggleFavoriteChannel(channelId: String) {
        context.cleanSportDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_CHANNELS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(channelId)) current.remove(channelId)
            prefs[Keys.FAVORITE_CHANNELS] = current
        }
    }

    suspend fun setPlaylistUrl(url: String) {
        context.cleanSportDataStore.edit { prefs ->
            prefs[Keys.PLAYLIST_URL] = url.trim()
        }
    }

    suspend fun toggleReminder(eventId: String) {
        context.cleanSportDataStore.edit { prefs ->
            val current = prefs[Keys.REMINDERS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(eventId)) current.remove(eventId)
            prefs[Keys.REMINDERS] = current
        }
    }

    suspend fun setSpoilerFree(enabled: Boolean) {
        context.cleanSportDataStore.edit { prefs ->
            prefs[Keys.SPOILER_FREE] = enabled
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.cleanSportDataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }

    suspend fun setQuality(quality: VideoQuality) {
        context.cleanSportDataStore.edit { prefs ->
            prefs[Keys.QUALITY] = quality.name
        }
    }

    suspend fun setAudioTrack(track: AudioTrack) {
        context.cleanSportDataStore.edit { prefs ->
            prefs[Keys.AUDIO] = track.name
        }
    }

    suspend fun addCustomStream(title: String, url: String) {
        context.cleanSportDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_STREAMS]?.toMutableSet() ?: mutableSetOf()
            val cleanId = "cs_${System.currentTimeMillis()}"
            val safeTitle = title.replace("|||", " ").trim()
            val safeUrl = url.replace("|||", "").trim()
            current.add("$cleanId|||$safeTitle|||$safeUrl")
            prefs[Keys.CUSTOM_STREAMS] = current
        }
    }

    suspend fun removeCustomStream(streamId: String) {
        context.cleanSportDataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_STREAMS]?.toMutableSet() ?: mutableSetOf()
            current.removeAll { it.startsWith("$streamId|||") }
            prefs[Keys.CUSTOM_STREAMS] = current
        }
    }
}
