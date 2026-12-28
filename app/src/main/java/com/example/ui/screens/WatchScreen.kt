package com.example.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.model.AudioTrack
import com.example.model.CameraAngle
import com.example.model.EventMoment
import com.example.model.EventStatus
import com.example.model.LiveChannel
import com.example.model.MomentType
import com.example.model.Side
import com.example.ui.SportsUiState
import com.example.ui.components.AsyncSportImage
import com.example.ui.components.CleanGuaranteePill
import com.example.ui.components.StatComparisonBar
import com.example.ui.components.StatusBadge
import com.example.ui.components.TacticalArenaCanvas
import com.example.ui.components.categoryAccentColor
import com.example.ui.theme.SportTheme
import kotlin.math.abs

@Composable
fun WatchScreen(
    uiState: SportsUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeek: (Float, String?) -> Unit,
    onSkipDelta: (Float) -> Unit,
    onSelectAngle: (CameraAngle) -> Unit,
    onCycleAudio: () -> Unit,
    onCycleQuality: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onToggleSpoilerFree: (Boolean) -> Unit,
    onRevealSpoiler: (String) -> Unit,
    onOpenLiveChannel: (LiveChannel) -> Unit,
    onToggleFavoriteChannel: (String) -> Unit,
    onZapChannel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val player = uiState.player
    val liveChannel = player.activeLiveChannel
    val customStream = player.activeCustomStream
    val event = uiState.activeEvent

    BackHandler {
        if (player.isFullscreen) {
            onToggleFullscreen()
        } else {
            onBack()
        }
    }

    if (liveChannel != null) {
        RealExoPlayerWatchView(
            title = liveChannel.name,
            subtitle = "${liveChannel.category.label} · Прямой эфир без рекламы",
            streamUrl = liveChannel.streamUrl,
            isFullscreen = player.isFullscreen,
            isFavorite = liveChannel.id in uiState.preferences.favoriteChannelIds,
            showChannelControls = true,
            channels = uiState.liveTv.filteredChannels.ifEmpty { uiState.liveTv.channels },
            activeChannelId = liveChannel.id,
            onBack = { if (player.isFullscreen) onToggleFullscreen() else onBack() },
            onToggleFullscreen = onToggleFullscreen,
            onToggleFavorite = { onToggleFavoriteChannel(liveChannel.id) },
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
            subtitle = "Свой HTTPS-поток · Без рекламы",
            streamUrl = customStream.url,
            isFullscreen = player.isFullscreen,
            isFavorite = false,
            showChannelControls = false,
            channels = emptyList(),
            activeChannelId = null,
            onBack = { if (player.isFullscreen) onToggleFullscreen() else onBack() },
            onToggleFullscreen = onToggleFullscreen,
            onToggleFavorite = {},
            onSelectChannel = {},
            onPrevChannel = {},
            onNextChannel = {},
            modifier = modifier
        )
        return
    }

    if (event == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Выберите канал или матч", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onBack) { Text("Назад") }
            }
        }
        return
    }

    // Curated Interactive Match Center View
    val accent = categoryAccentColor(event.category)
    val isFavorite = event.id in uiState.preferences.favoriteIds
    val isReminded = event.id in uiState.preferences.reminderIds
    val isScoreHidden = uiState.isScoreHidden(event)
    val nearestMoment = remember(event.moments, player.progress) {
        event.moments.minByOrNull { abs(it.progress - player.progress) }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = remember(event.fightCard) {
        if (event.fightCard.isNotEmpty()) {
            listOf("Хронология", "Статистика", "Кард")
        } else {
            listOf("Хронология", "Статистика", "Обзор")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = if (player.isFullscreen) {
                Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            } else {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 820.dp)
                    .aspectRatio(16f / 9.5f)
                    .background(Color.Black)
            }
        ) {
            AnimatedContent(
                targetState = player.cameraAngle,
                label = "camera_angle_switch",
                modifier = Modifier.fillMaxSize()
            ) { angle ->
                when (angle) {
                    CameraAngle.MAIN -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AsyncSportImage(
                                resId = event.coverRes,
                                contentDescription = "${event.homeName} — ${event.awayName}",
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.65f),
                                                Color.Black.copy(alpha = 0.15f),
                                                Color.Black.copy(alpha = 0.80f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    CameraAngle.TACTICAL -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            TacticalArenaCanvas(
                                category = event.category,
                                progress = player.progress,
                                homeAccent = accent,
                                awayAccent = SportTheme.colors.info
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 12.dp, bottom = 52.dp)
                            ) {
                                Text(
                                    text = "Тактическая схема · Демо-симуляция",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    CameraAngle.HIGHLIGHTS -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF0A0F16),
                                            accent.copy(alpha = 0.25f),
                                            Color(0xFF0A0F16)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accent.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = nearestMoment?.timeLabel ?: "ПОВТОР",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = nearestMoment?.title ?: "Ключевые моменты",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = nearestMoment?.description ?: event.summaryNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { if (player.isFullscreen) onToggleFullscreen() else onBack() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.48f))
                            .testTag("watch_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = Color.White
                        )
                    }

                    StatusBadge(
                        status = event.status,
                        clockLabel = if (event.status == EventStatus.LIVE) event.clockLabel else null
                    )
                }

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { if (isScoreHidden) onRevealSpoiler(event.id) },
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(event.homeShort, style = MaterialTheme.typography.labelMedium, color = accent)
                        Text(
                            text = if (isScoreHidden) "•• : ••" else if (event.status == EventStatus.UPCOMING) "VS" else event.scoreOrStatus,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Text(event.awayShort, style = MaterialTheme.typography.labelMedium, color = SportTheme.colors.info)
                    }
                }
            }

            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                IconButton(
                    onClick = { onSkipDelta(-0.08f) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.42f))
                ) {
                    Icon(Icons.Filled.Replay10, contentDescription = "Назад", tint = Color.White)
                }

                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.92f))
                        .testTag("watch_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (player.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (player.isPlaying) "Пауза" else "Старт",
                        tint = if (accent == SportTheme.colors.combat) Color.White else Color(0xFF06160D),
                        modifier = Modifier.size(30.dp)
                    )
                }

                IconButton(
                    onClick = { onSkipDelta(0.08f) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.42f))
                ) {
                    Icon(Icons.Filled.Forward10, contentDescription = "Вперёд", tint = Color.White)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Slider(
                    value = player.progress,
                    onValueChange = { onSeek(it, null) },
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .testTag("watch_timeline_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${(player.progress * 100).toInt()}% · ${uiState.preferences.quality.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onCycleQuality() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                        Text(
                            text = "• ${uiState.preferences.audioTrack.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onCycleAudio() }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onCycleAudio, modifier = Modifier.testTag("watch_audio_button")) {
                            Icon(
                                imageVector = if (uiState.preferences.audioTrack == AudioTrack.MUTE) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                },
                                contentDescription = "Звук",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onToggleFullscreen, modifier = Modifier.testTag("watch_fullscreen_button")) {
                            Icon(
                                imageVector = if (player.isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                contentDescription = "Полный экран",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }

        if (player.isFullscreen) return@Column

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CameraAngle.entries.forEach { angle ->
                val active = player.cameraAngle == angle
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectAngle(angle) }
                        .testTag("angle_btn_${angle.name}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) accent else SportTheme.colors.subtleBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = angle.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) accent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${event.homeName} — ${event.awayName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${event.competition} · ${event.venue}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onToggleSpoilerFree(!uiState.preferences.spoilerFree) }) {
                    Icon(
                        imageVector = if (uiState.preferences.spoilerFree) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Без спойлеров",
                        tint = if (uiState.preferences.spoilerFree) SportTheme.colors.football else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (event.status == EventStatus.UPCOMING) {
                    IconButton(onClick = { onToggleReminder(event.id) }) {
                        Icon(
                            imageVector = if (isReminded) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                            contentDescription = "Напомнить",
                            tint = if (isReminded) SportTheme.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { onToggleFavorite(event.id) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "В избранное",
                        tint = if (isFavorite) accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = accent,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 820.dp)
                .padding(top = 6.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item { CleanGuaranteePill() }
                    items(event.moments, key = { it.id }) { moment ->
                        MomentTimelineCard(
                            moment = moment,
                            isActive = nearestMoment?.id == moment.id,
                            homeAccent = accent,
                            awayAccent = SportTheme.colors.info,
                            isSpoilerHidden = isScoreHidden && (moment.type == MomentType.GOAL || moment.type == MomentType.KNOCKDOWN),
                            onClick = {
                                onSeek(moment.progress, moment.id)
                                onSelectAngle(CameraAngle.HIGHLIGHTS)
                            }
                        )
                    }
                }

                1 -> {
                    items(event.stats) { stat ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatComparisonBar(
                                stat = stat,
                                homeAccent = accent,
                                awayAccent = SportTheme.colors.info,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }

                2 -> {
                    if (event.fightCard.isNotEmpty()) {
                        items(event.fightCard) { item ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.title, style = MaterialTheme.typography.labelSmall, color = accent)
                                        Text(item.matchup, style = MaterialTheme.typography.titleMedium)
                                        Text(item.weightClass, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                                    ) {
                                        Text(
                                            text = item.status,
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("О трансляции", style = MaterialTheme.typography.titleMedium)
                                    Text(event.summaryNote, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "Стадион: ${event.venue}\nФормат: ${event.weightOrRounds}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MomentTimelineCard(
    moment: EventMoment,
    isActive: Boolean,
    homeAccent: Color,
    awayAccent: Color,
    isSpoilerHidden: Boolean,
    onClick: () -> Unit
) {
    val sideColor = when (moment.side) {
        Side.HOME -> homeAccent
        Side.AWAY -> awayAccent
        Side.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) sideColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(if (isActive) 1.5.dp else 1.dp, if (isActive) sideColor else SportTheme.colors.subtleBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = RoundedCornerShape(10.dp), color = sideColor.copy(alpha = 0.16f)) {
                Text(
                    text = moment.timeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = sideColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isSpoilerHidden) "Ключевой момент (скрыт)" else moment.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = if (isSpoilerHidden) "Отключите режим «Без спойлеров»." else moment.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = if (moment.type == MomentType.GOAL) Icons.Filled.SportsSoccer else Icons.Filled.SportsScore,
                contentDescription = null,
                tint = sideColor,
                modifier = Modifier.size(18.dp)
            )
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
    onBack: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleFavorite: () -> Unit,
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
        val mediaItem = MediaItem.fromUri(streamUrl)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playbackError = null
                }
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
        // Real Video Player Viewport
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

            // Top overlay controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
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

        // Quick Zap Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        IconButton(
                            onClick = onPrevChannel,
                            modifier = Modifier.testTag("exo_prev_channel")
                        ) {
                            Icon(Icons.Filled.SkipPrevious, contentDescription = "Предыдущий канал")
                        }
                        IconButton(
                            onClick = onNextChannel,
                            modifier = Modifier.testTag("exo_next_channel")
                        ) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Следующий канал")
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = SportTheme.colors.football,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Чистый HLS-плеер (Media3 ExoPlayer) · 0% рекламных вставок от приложения",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Channel switcher list below player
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
                        text = "Другие прямые каналы",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(channels.filter { it.id != activeChannelId }.take(25), key = { it.id }) { ch ->
                    LiveChannelRowCard(
                        channel = ch,
                        isFavorite = false,
                        onClick = { onSelectChannel(ch) },
                        onToggleFavorite = { onSelectChannel(ch) }
                    )
                }
            }
        }
    }
}
