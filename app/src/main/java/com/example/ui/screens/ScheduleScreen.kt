package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.SportCategory
import com.example.model.SportEvent
import com.example.ui.SportsUiState
import com.example.ui.components.SportCategoryFilterRow
import com.example.ui.components.SportEventCard
import com.example.ui.theme.SportTheme

@Composable
fun ScheduleScreen(
    uiState: SportsUiState,
    onSelectCategory: (SportCategory) -> Unit,
    onSelectDateGroup: (String) -> Unit,
    onEventClick: (SportEvent) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onRevealSpoiler: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateGroups = listOf("Все", "Сегодня", "Завтра", "Выходные")
    val grouped = uiState.scheduleEvents.groupBy { it.dateGroup }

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
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Календарь",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Чистое расписание футбола, ММА и бокса без рекламных вставок",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Date group selector
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    dateGroups.forEach { group ->
                        val selected = uiState.selectedDateGroup == group
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("date_chip_$group")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectDateGroup(group) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else SportTheme.colors.subtleBorder
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = group,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Sport category filter
            item {
                SportCategoryFilterRow(
                    selected = uiState.selectedCategory,
                    onSelect = onSelectCategory
                )
            }

            if (grouped.isEmpty()) {
                item {
                    EmptyFilterCard(
                        title = "В этот день нет трансляций",
                        description = "Выберите другую дату или сбросьте фильтр по виду спорта.",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                grouped.forEach { (dateLabel, events) ->
                    item(key = "header_$dateLabel") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${events.size} соб.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    items(events, key = { "sched_${it.id}" }) { event ->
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
