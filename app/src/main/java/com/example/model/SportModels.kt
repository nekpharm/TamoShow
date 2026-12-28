package com.example.model

import androidx.annotation.DrawableRes

enum class SportCategory(val label: String) {
    ALL("Все"),
    FOOTBALL("Футбол"),
    MMA("ММА"),
    BOXING("Бокс")
}

enum class EventStatus(val label: String) {
    LIVE("ПРЯМОЙ ЭФИР"),
    UPCOMING("СКОРО"),
    REPLAY("ПОВТОР")
}

enum class MomentType {
    GOAL,
    YELLOW_CARD,
    CHANCE,
    WHISTLE,
    KNOCKDOWN,
    TAKEDOWN,
    STRIKE_SERIES,
    ROUND_END,
    SUBMISSION
}

enum class Side {
    HOME,
    AWAY,
    NEUTRAL
}

enum class AudioTrack(val label: String, val subtitle: String) {
    COMMENTARY("Комментатор", "Студийный русский"),
    STADIUM("Звук арены", "Без голоса комментатора"),
    MUTE("Без звука", "Тихий режим")
}

enum class CameraAngle(val label: String) {
    MAIN("Главная"),
    TACTICAL("Тактика"),
    HIGHLIGHTS("Повтор")
}

enum class VideoQuality(val label: String) {
    AUTO("Авто"),
    FHD60("1080p60"),
    HD("720p"),
    SAVER("480p")
}

data class EventMoment(
    val id: String,
    val timeLabel: String,
    val progress: Float,
    val type: MomentType,
    val title: String,
    val description: String,
    val side: Side
)

data class MatchStat(
    val label: String,
    val homeValue: String,
    val awayValue: String,
    val homeRatio: Float
)

data class FightCardItem(
    val title: String,
    val matchup: String,
    val weightClass: String,
    val status: String
)

data class CustomStream(
    val id: String,
    val title: String,
    val url: String
)

enum class ChannelCategory(val label: String) {
    ALL("Все"),
    FOOTBALL("Футбол"),
    CIS("СНГ / ТВ"),
    COMBAT("Бои / ММА")
}

data class LiveChannel(
    val id: String,
    val name: String,
    val logoUrl: String?,
    val group: String,
    val streamUrl: String,
    val category: ChannelCategory,
    val isFeatured: Boolean = false,
    val description: String = "Прямой открытый эфир",
    val sourceTag: String = ""
)

data class PlaylistPreset(
    val id: String,
    val title: String,
    val description: String,
    val url: String
)

data class SportEvent(
    val id: String,
    val category: SportCategory,
    val status: EventStatus,
    val competition: String,
    val stage: String,
    val dateGroup: String,
    val startTime: String,
    val venue: String,
    val homeName: String,
    val homeShort: String,
    val homeMeta: String,
    val awayName: String,
    val awayShort: String,
    val awayMeta: String,
    val scoreOrStatus: String,
    val homeScore: String,
    val awayScore: String,
    val clockLabel: String,
    val viewerCount: String,
    val isTitleEvent: Boolean,
    val weightOrRounds: String,
    @DrawableRes val coverRes: Int,
    val moments: List<EventMoment>,
    val stats: List<MatchStat>,
    val fightCard: List<FightCardItem> = emptyList(),
    val summaryNote: String,
    val replayOutcome: String = "",
    val homeLogoUrl: String? = null,
    val awayLogoUrl: String? = null,
    val isRealLiveData: Boolean = false,
    val leagueSlug: String? = null,
    val rawEventId: String? = null
)
