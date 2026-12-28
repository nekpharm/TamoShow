package com.example.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.model.LiveChannel
import com.example.ui.SportsUiState
import com.example.ui.theme.SportTheme

@Composable
fun WatchScreen(
    uiState: SportsUiState,
    onBack: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onOpenLiveChannel: (LiveChannel) -> Unit,
    onToggleFavoriteChannel: (String) -> Unit,
    onZapChannel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player
    val liveChannel = player.activeLiveChannel
    val customStream = player.activeCustomStream

    BackHandler {
        if (player.isFullscreen) onToggleFullscreen() else onBack()
    }

    if (liveChannel != null) {
        RealExoPlayerWatchView(
            title = liveChannel.name,
            subtitle = "${liveChannel.category.label} · Прямой эфир",
            streamUrl = liveChannel.streamUrl,
            isFullscreen = player.isFullscreen,
            isFavorite = liveChannel.id in uiState.preferences.favoriteChannelIds,
            showChannelControls = true,
            channels = uiState.liveTv.filteredChannels.ifEmpty { uiState.liveTv.channels },
            activeChannelId = liveChannel.id,
            favoriteChannelIds = uiState.preferences.favoriteChannelIds,
            onBack = { if (player.isFullscreen) onToggleFullscreen() else onBack() },
            onToggleFullscreen = onToggleFullscreen,
            onToggleFavorite = { onToggleFavoriteChannel(liveChannel.id) },
            onToggleFavoriteById = onToggleFavoriteChannel,
            onSelectChannel = onOpenLiveChannel,
            onPrevChannel = { onZapChannel(-1) },
            onNextChannel = { onZapChannel(1) },
            modifier = modifier
        )
        return
    }

    if (customStream != null) {
        RealExoPlayerWatchView(
            title = customStream.title,
            subtitle = "Свой HTTPS-поток · Прямой эфир",
            streamUrl = customStream.url,
            isFullscreen = player.isFullscreen,
            isFavorite = false,
            showChannelControls = false,
            channels = emptyList(),
            activeChannelId = null,
            favoriteChannelIds = emptySet(),
            onBack = { if (player.isFullscreen) onToggleFullscreen() else onBack() },
            onToggleFullscreen = onToggleFullscreen,
            onToggleFavorite = {},
            onToggleFavoriteById = {},
            onSelectChannel = {},
            onPrevChannel = {},
            onNextChannel = {},
            modifier = modifier
        )
        return
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Выберите канал для просмотра", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onBack) { Text("К каналам") }
        }
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun RealExoPlayerWatchView(
    title: String,
    subtitle: String,
    streamUrl: String,
    isFullscreen: Boolean,
    isFavorite: Boolean,
    showChannelControls: Boolean,
    channels: List<LiveChannel>,
    activeChannelId: String?,
    favoriteChannelIds: Set<String>,
    onBack: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleFavoriteById: (String) -> Unit,
    onSelectChannel: (LiveChannel) -> Unit,
    onPrevChannel: () -> Unit,
    onNextChannel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isBuffering by remember(streamUrl) { mutableStateOf(true) }
    var playbackError by remember(streamUrl) { mutableStateOf<String?>(null) }
    var retryCounter by remember(streamUrl) { mutableIntStateOf(0) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    LaunchedEffect(streamUrl, retryCounter) {
        isBuffering = true
        playbackError = null
        exoPlayer.setMediaItem(MediaItem.fromUri(streamUrl))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) playbackError = null
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playbackError = "Поток временно недоступен или ограничен в регионе."
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isFullscreen) Color.Black else MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = if (isFullscreen) {
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            } else {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
                    .aspectRatio(16f / 9f)
                    .background(Color.Black)
            }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) view.player = exoPlayer
                },
                modifier = Modifier.fillMaxSize()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("exo_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Без рекламы · Без ставок",
                            style = MaterialTheme.typography.labelSmall,
                            color = SportTheme.colors.football
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showChannelControls) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "В избранное",
                                tint = if (isFavorite) SportTheme.colors.football else Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleFullscreen,
                        modifier = Modifier.testTag("exo_fullscreen_button")
                    ) {
                        Icon(
                            imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            contentDescription = "Полный экран",
                            tint = Color.White
                        )
                    }
                }
            }

            if (isBuffering && playbackError == null) {
                CircularProgressIndicator(
                    color = SportTheme.colors.football,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (playbackError != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xEE111720),
                    border = BorderStroke(1.dp, SportTheme.colors.combat.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = SportTheme.colors.combat,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = playbackError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { retryCounter++ }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Повторить")
                            }
                            if (showChannelControls) {
                                Button(onClick = onNextChannel) {
                                    Text("Следующий")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isFullscreen) return@Column

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (showChannelControls) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPrevChannel, modifier = Modifier.testTag("exo_prev_channel")) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Предыдущий канал")
                        }
                        IconButton(onClick = onNextChannel, modifier = Modifier.testTag("exo_next_channel")) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Следующий канал")
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = SportTheme.colors.football,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Прямой эфир · Без рекламы и ставок",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (showChannelControls && channels.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 860.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Другие каналы",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(channels.filter { it.id != activeChannelId }.take(40), key = { it.id }) { ch ->
                    LiveChannelRowCard(
                        channel = ch,
                        isFavorite = ch.id in favoriteChannelIds,
                        onClick = { onSelectChannel(ch) },
                        onToggleFavorite = { onToggleFavoriteById(ch.id) }
                    )
                }
            }
        }
    }
}
