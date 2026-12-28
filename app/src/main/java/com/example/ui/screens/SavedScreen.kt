package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CustomStream
import com.example.model.SportEvent
import com.example.ui.SportsUiState
import com.example.ui.components.CustomStreamDialog
import com.example.ui.components.SportEventCard
import com.example.ui.theme.SportTheme

@Composable
fun SavedScreen(
    uiState: SportsUiState,
    onEventClick: (SportEvent) -> Unit,
    onChannelClick: (com.example.model.LiveChannel) -> Unit,
    onToggleFavoriteChannel: (String) -> Unit,
    onCustomStreamClick: (CustomStream) -> Unit,
    onAddCustomStream: (String, String) -> Boolean,
    onRemoveCustomStream: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onRevealSpoiler: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddStreamDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Избранное",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Любимые каналы, матчи и свои потоки",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = { showAddStreamDialog = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_stream_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Поток", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (uiState.favoriteChannels.isNotEmpty()) {
                item {
                    Text(
                        text = "Избранные ТВ-каналы",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                items(uiState.favoriteChannels, key = { "fav_ch_${it.id}" }) { ch ->
                    LiveChannelRowCard(
                        channel = ch,
                        isFavorite = true,
                        onClick = { onChannelClick(ch) },
                        onToggleFavorite = { onToggleFavoriteChannel(ch.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Custom Streams section
            item {
                Text(
                    text = "Мои видеопотоки",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (uiState.preferences.customStreams.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showAddStreamDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, SportTheme.colors.subtleBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Смотрите свои легальные потоки",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Добавьте прямую HTTPS-ссылку на MP4 или M3U8 — плеер откроет её без рекламы и всплывающих окон.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                items(uiState.preferences.customStreams, key = { it.id }) { stream ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onCustomStreamClick(stream) }
                            .testTag("custom_stream_${stream.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, SportTheme.colors.football.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayCircle,
                                contentDescription = null,
                                tint = SportTheme.colors.football,
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stream.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stream.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { onRemoveCustomStream(stream.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Удалить поток",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Saved favorites
            item {
                Text(
                    text = "Сохранённые события",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (uiState.favoriteEvents.isEmpty()) {
                item {
                    EmptyFilterCard(
                        title = "Пока ничего не сохранено",
                        description = "Нажмите на значок закладки у любого матча, боя или ТВ-канала.",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(uiState.favoriteEvents, key = { "fav_${it.id}" }) { event ->
                    SportEventCard(
                        event = event,
                        isFavorite = true,
                        isReminded = event.id in uiState.preferences.reminderIds,
                        isScoreHidden = uiState.isScoreHidden(event),
                        onClick = { onEventClick(event) },
                        onToggleFavorite = { onToggleFavorite(event.id) },
                        onToggleReminder = { onToggleReminder(event.id) },
                        onRevealSpoiler = { onRevealSpoiler(event.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Reminders list
            if (uiState.remindedEvents.isNotEmpty()) {
                item {
                    Text(
                        text = "Напоминания (${uiState.remindedEvents.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                items(uiState.remindedEvents, key = { "rem_${it.id}" }) { event ->
                    SportEventCard(
                        event = event,
                        isFavorite = event.id in uiState.preferences.favoriteIds,
                        isReminded = true,
                        isScoreHidden = uiState.isScoreHidden(event),
                        onClick = { onEventClick(event) },
                        onToggleFavorite = { onToggleFavorite(event.id) },
                        onToggleReminder = { onToggleReminder(event.id) },
                        onRevealSpoiler = { onRevealSpoiler(event.id) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }

    if (showAddStreamDialog) {
        CustomStreamDialog(
            onDismiss = { showAddStreamDialog = false },
            onSave = onAddCustomStream
        )
    }
}
