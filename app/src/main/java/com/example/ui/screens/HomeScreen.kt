package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SportCategory
import com.example.model.SportEvent
import com.example.ui.SportsUiState
import com.example.ui.components.AsyncSportImage
import com.example.ui.components.CleanGuaranteePill
import com.example.ui.components.HeroBroadcastCard
import com.example.ui.components.SportCategoryFilterRow
import com.example.ui.components.SportEventCard
import com.example.ui.components.categoryAccentColor
import com.example.ui.components.categoryIcon
import com.example.ui.theme.SportTheme

@Composable
fun HomeScreen(
    uiState: SportsUiState,
    onSelectCategory: (SportCategory) -> Unit,
    onSearchToggle: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleSpoilerFree: (Boolean) -> Unit,
    onEventClick: (SportEvent) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onRevealSpoiler: (String) -> Unit,
    onOpenSchedule: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hero = uiState.heroEvent
    val secondaryLive = uiState.liveEvents.filter { it.id != hero?.id }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Branded Top Bar
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 16.dp, end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Чистый Спорт",
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            CleanGuaranteePill()
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onToggleSpoilerFree(!uiState.preferences.spoilerFree) },
                                modifier = Modifier.testTag("home_spoiler_toggle")
                            ) {
                                Icon(
                                    imageVector = if (uiState.preferences.spoilerFree) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = "Режим без спойлеров",
                                    tint = if (uiState.preferences.spoilerFree) {
                                        SportTheme.colors.football
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }

                            IconButton(
                                onClick = { onSearchToggle(!uiState.isSearchActive) },
                                modifier = Modifier.testTag("home_search_toggle")
                            ) {
                                Icon(
                                    imageVector = if (uiState.isSearchActive) Icons.Filled.Close else Icons.Filled.Search,
                                    contentDescription = "Поиск событий",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = uiState.isSearchActive) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Клуб, боец или турнир...") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Очистить поиск"
                                        )
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = SportTheme.colors.subtleBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(end = 8.dp)
                                .testTag("home_search_input")
                        )
                    }
                }
            }

            // Category Filter Chips
            item {
                SportCategoryFilterRow(
                    selected = uiState.selectedCategory,
                    onSelect = onSelectCategory
                )
            }

            // Empty search state
            if (uiState.filteredEvents.isEmpty()) {
                item {
                    EmptyFilterCard(
                        title = "Событий не найдено",
                        description = "Попробуйте изменить запрос или выбрать категорию «Все».",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                // Featured Hero Broadcast
                if (hero != null) {
                    item {
                        HeroBroadcastCard(
                            event = hero,
                            isFavorite = hero.id in uiState.preferences.favoriteIds,
                            isScoreHidden = uiState.isScoreHidden(hero),
                            onWatchClick = { onEventClick(hero) },
                            onToggleFavorite = { onToggleFavorite(hero.id) },
                            onRevealSpoiler = { onRevealSpoiler(hero.id) },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // Live Now Section
                if (secondaryLive.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = "Сейчас в эфире",
                            countLabel = "${uiState.liveEvents.size} эфира",
                            iconTint = SportTheme.colors.combat,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    items(secondaryLive, key = { it.id }) { event ->
                        SportEventCard(
                            event = event,
                            isFavorite = event.id in uiState.preferences.favoriteIds,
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

                // Upcoming Rail
                if (uiState.upcomingEvents.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Скоро начнётся",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Весь календарь",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onOpenSchedule() }
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                            )
                        }
                    }

                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.upcomingEvents, key = { it.id }) { event ->
                                UpcomingCompactCard(
                                    event = event,
                                    isReminded = event.id in uiState.preferences.reminderIds,
                                    onClick = { onEventClick(event) },
                                    onToggleReminder = { onToggleReminder(event.id) }
                                )
                            }
                        }
                    }
                }

                // Replays Without Spoilers
                if (uiState.replayEvents.isNotEmpty()) {
                    item {
                        SectionHeaderRow(
                            title = "Повторы без спойлеров",
                            countLabel = "1080p60",
                            iconTint = SportTheme.colors.info,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    items(uiState.replayEvents, key = { it.id }) { event ->
                        SportEventCard(
                            event = event,
                            isFavorite = event.id in uiState.preferences.favoriteIds,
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
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    countLabel: String,
    iconTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(iconTint)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun UpcomingCompactCard(
    event: SportEvent,
    isReminded: Boolean,
    onClick: () -> Unit,
    onToggleReminder: () -> Unit
) {
    val accent = categoryAccentColor(event.category)
    Surface(
        modifier = Modifier
            .width(238.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, SportTheme.colors.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = categoryIcon(event.category),
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = event.dateGroup,
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                }

                IconButton(
                    onClick = onToggleReminder,
                    modifier = Modifier.testTag("compact_remind_${event.id}")
                ) {
                    Icon(
                        imageVector = if (isReminded) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = "Напомнить",
                        tint = if (isReminded) SportTheme.colors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${event.homeName} — ${event.awayName}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${event.competition} · ${event.startTime}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun EmptyFilterCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, SportTheme.colors.subtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncSportImage(
                resId = R.drawable.img_stadium_empty_1798474929459,
                contentDescription = "Пустой стадион",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Icon(
                imageVector = Icons.Filled.LiveTv,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
