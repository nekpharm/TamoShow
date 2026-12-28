package com.example.data

import com.example.model.ChannelCategory
import com.example.model.LiveChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object M3uPlaylistRepository {

    const val DEFAULT_SPORTS_PLAYLIST_URL = "https://iptv-org.github.io/iptv/categories/sports.m3u"

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    // Guaranteed starter channels while the full open sports directory loads
    val starterChannels: List<LiveChannel> = listOf(
        LiveChannel(
            id = "redbull_tv_hd",
            name = "Red Bull TV HD",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3a/Red_Bull_TV_logo.svg/320px-Red_Bull_TV_logo.svg.png",
            group = "Sports · Global",
            streamUrl = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master_3360.m3u8",
            category = ChannelCategory.EXTREME,
            isFeatured = true,
            description = "Открытый HD-эфир: экстрим, единоборства, автоспорт"
        ),
        LiveChannel(
            id = "redbull_tv_alt",
            name = "Red Bull TV (Резерв)",
            logoUrl = null,
            group = "Sports · Global",
            streamUrl = "https://shls-live-enc.edgenextcdn.net/out/v1/ad35123d4ad041068bce26ae67ee3180/index.m3u8",
            category = ChannelCategory.EXTREME,
            isFeatured = false,
            description = "Резервный прямой поток Red Bull TV"
        )
    )

    suspend fun fetchPlaylist(playlistUrl: String = DEFAULT_SPORTS_PLAYLIST_URL): Result<List<LiveChannel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeUrl = playlistUrl.trim()
                require(safeUrl.startsWith("https://", ignoreCase = true)) {
                    "Плейлист должен использовать безопасную ссылку https://"
                }

                val request = Request.Builder()
                    .url(safeUrl)
                    .header("User-Agent", "CleanSportAndroid/1.0")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Ошибка загрузки списка (HTTP ${response.code})")
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = parseM3u(body)
                    if (parsed.isEmpty()) {
                        error("В плейлисте не найдено доступных HTTPS-каналов")
                    }
                    // Keep starter channels prioritized if loading default directory
                    val merged = if (safeUrl == DEFAULT_SPORTS_PLAYLIST_URL) {
                        val seenUrls = mutableSetOf<String>()
                        (starterChannels + parsed).filter { seenUrls.add(it.streamUrl) }
                    } else {
                        parsed
                    }
                    merged.take(180)
                }
            }
        }

    internal fun parseM3u(content: String): List<LiveChannel> {
        val lines = content.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        val result = mutableListOf<LiveChannel>()
        var currentMeta: String? = null
        val seenUrls = mutableSetOf<String>()

        for (line in lines) {
            when {
                line.startsWith("#EXTINF:", ignoreCase = true) -> {
                    currentMeta = line
                }

                line.startsWith("#") -> {
                    // ignore other directives
                }

                line.startsWith("https://", ignoreCase = true) && currentMeta != null -> {
                    if (seenUrls.add(line)) {
                        val meta = currentMeta
                        val commaIdx = meta.lastIndexOf(',')
                        val rawName = if (commaIdx >= 0 && commaIdx + 1 < meta.length) {
                            meta.substring(commaIdx + 1).trim()
                        } else {
                            "Спортивный канал"
                        }
                        val cleanName = rawName
                            .replace(Regex("\\s*\\(Not 24/7\\)|\\s*\\[Geo-blocked\\]|\\s*\\(\\d+p\\)", RegexOption.IGNORE_CASE), "")
                            .trim()
                            .ifEmpty { rawName }

                        // Skip channels explicitly tagged geo-blocked if name says so
                        val isGeoBlocked = rawName.contains("Geo-blocked", ignoreCase = true)
                        if (!isGeoBlocked) {
                            val logo = extractAttribute(meta, "tvg-logo")
                                ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                            val group = extractAttribute(meta, "group-title") ?: "Спорт"
                            val category = classifyChannel(cleanName, group, line)
                            val featured = isRecognizableChannel(cleanName)

                            result.add(
                                LiveChannel(
                                    id = "ch_${line.hashCode().toUInt()}",
                                    name = cleanName,
                                    logoUrl = logo,
                                    group = group,
                                    streamUrl = line,
                                    category = category,
                                    isFeatured = featured,
                                    description = when (category) {
                                        ChannelCategory.FOOTBALL -> "Футбольный открытый эфир"
                                        ChannelCategory.COMBAT -> "Единоборства, бокс и ММА"
                                        ChannelCategory.RUSSIAN -> "Русскоязычный эфир"
                                        ChannelCategory.EXTREME -> "Экстрим и автоспорт"
                                        ChannelCategory.ALL -> "Открытый спортивный канал"
                                    }
                                )
                            )
                        }
                    }
                    currentMeta = null
                }

                else -> {
                    currentMeta = null
                }
            }
        }

        // Prioritize recognizable channels, football, combat, and Russian channels near the top
        return result.sortedWith(
            compareByDescending<LiveChannel> { it.isFeatured }
                .thenByDescending { it.category == ChannelCategory.RUSSIAN }
                .thenByDescending { it.category == ChannelCategory.FOOTBALL }
                .thenByDescending { it.category == ChannelCategory.COMBAT }
                .thenBy { it.name.lowercase() }
        )
    }

    private fun extractAttribute(meta: String, attrName: String): String? {
        val regex = Regex("""$attrName="([^"]*)"""", RegexOption.IGNORE_CASE)
        return regex.find(meta)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    private fun classifyChannel(name: String, group: String, url: String): ChannelCategory {
        val hay = "$name $group $url".lowercase()
        return when {
            hay.contains("russia") || hay.contains("russian") || hay.contains(".ru/") ||
                hay.contains("матч") || hay.contains("спорт") || hay.contains("qazsport") ||
                hay.contains("belarus") || hay.contains("varzish") || hay.contains("setanta") ||
                hay.contains("khl") || hay.contains("бокс") -> ChannelCategory.RUSSIAN

            hay.contains("football") || hay.contains("soccer") || hay.contains("fifa") ||
                hay.contains("futebol") || hay.contains("futbol") || hay.contains("calcio") ||
                hay.contains("liga") || hay.contains("real madrid") || hay.contains("barca") ||
                hay.contains("mutv") || hay.contains("chelsea") || hay.contains("city") -> ChannelCategory.FOOTBALL

            hay.contains("mma") || hay.contains("ufc") || hay.contains("fight") ||
                hay.contains("box") || hay.contains("combat") || hay.contains("glory") ||
                hay.contains("one ") || hay.contains("bellator") || hay.contains("budo") ||
                hay.contains("wrestling") || hay.contains("judo") || hay.contains("karate") -> ChannelCategory.COMBAT

            hay.contains("red bull") || hay.contains("extreme") || hay.contains("motor") ||
                hay.contains("rally") || hay.contains("racing") || hay.contains("surf") ||
                hay.contains("snow") || hay.contains("bike") -> ChannelCategory.EXTREME

            else -> ChannelCategory.ALL
        }
    }

    private fun isRecognizableChannel(name: String): Boolean {
        val lower = name.lowercase()
        val keywords = listOf(
            "red bull", "fifa", "real madrid", "fight", "combat", "box", "mma",
            "soccer", "football", "glory", "trace sport", "strongman", "fuel tv",
            "world poker", "dazn", "eurosport", "qazsport", "varzish", "матч", "спорт", "khl"
        )
        return keywords.any { lower.contains(it) }
    }
}
