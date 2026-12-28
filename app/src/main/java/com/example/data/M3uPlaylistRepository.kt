package com.example.data

import com.example.model.ChannelCategory
import com.example.model.LiveChannel
import com.example.model.PlaylistPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object M3uPlaylistRepository {

    const val DEFAULT_SPORTS_PLAYLIST_URL = "preset://euro_football"

    val presets: List<PlaylistPreset> = listOf(
        PlaylistPreset(
            id = "euro_football",
            title = "Еврофутбол + СНГ",
            description = "FIFA+, Real Madrid TV, Varzish/TJ, Qazsport/KZ и футбольные каналы Европы",
            url = DEFAULT_SPORTS_PLAYLIST_URL
        ),
        PlaylistPreset(
            id = "football_world",
            title = "Футбол (Мир)",
            description = "Открытые клубные и футбольные каналы со всего мира",
            url = "https://iptv-org.github.io/iptv/categories/sports.m3u"
        ),
        PlaylistPreset(
            id = "tj",
            title = "Таджикистан",
            description = "Открытые каналы Таджикистана (TJ)",
            url = "https://iptv-org.github.io/iptv/countries/tj.m3u"
        ),
        PlaylistPreset(
            id = "kz",
            title = "Казахстан",
            description = "Открытые каналы Казахстана (KZ)",
            url = "https://iptv-org.github.io/iptv/countries/kz.m3u"
        ),
        PlaylistPreset(
            id = "rus",
            title = "Русский язык",
            description = "Открытые русскоязычные телеканалы",
            url = "https://iptv-org.github.io/iptv/languages/rus.m3u"
        )
    )

    private val euroFootballBundle: List<Pair<String, String>> = listOf(
        "TJ" to "https://iptv-org.github.io/iptv/countries/tj.m3u",
        "KZ" to "https://iptv-org.github.io/iptv/countries/kz.m3u",
        "RU" to "https://iptv-org.github.io/iptv/countries/ru.m3u",
        "BY" to "https://iptv-org.github.io/iptv/countries/by.m3u",
        "EU" to "https://iptv-org.github.io/iptv/categories/sports.m3u"
    )

    private val excludedNoiseKeywords = listOf(
        "red bull", "extreme", "surf", "poker", "golf", "cricket", "snooker",
        "darts", "fishing", "hunting", "racing", "motor", "rally", "nascar",
        "bike", "bmx", "snowboard", "skate", "ski ", "equestrian", "horse",
        "bowling", "esport", "e-sport", "billiard", "pool", "yacht", "sail",
        "outdoor", "pursuit", "pickleball", "rugby", "baseball", "lacrosse",
        "cornhole", "cheer"
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    // Official free-to-air football streams (zero extreme sports filler)
    val starterChannels: List<LiveChannel> = listOf(
        LiveChannel(
            id = "fifa_plus_en",
            name = "FIFA+",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/a/aa/FIFA_logo_without_slogan.svg/320px-FIFA_logo_without_slogan.svg.png",
            group = "Football · Europe",
            streamUrl = "https://a62dad94.wurl.com/master/f36d25e7e52f1ba8d7e56eb859c636563214f541/UmFrdXRlblRWLWV1X0ZJRkFQbHVzRW5nbGlzaF9ITFM/playlist.m3u8",
            category = ChannelCategory.FOOTBALL,
            isFeatured = true,
            description = "Официальный открытый футбольный канал · EU",
            sourceTag = "EU"
        ),
        LiveChannel(
            id = "rmtv_en",
            name = "Real Madrid TV (EN)",
            logoUrl = "https://upload.wikimedia.org/wikipedia/en/thumb/5/56/Real_Madrid_CF.svg/240px-Real_Madrid_CF.svg.png",
            group = "Football · La Liga",
            streamUrl = "https://rmtv.akamaized.net/hls/live/2043154/rmtv-en-web/master.m3u8",
            category = ChannelCategory.FOOTBALL,
            isFeatured = true,
            description = "Официальный клубный канал Реал Мадрид · EU",
            sourceTag = "ES"
        ),
        LiveChannel(
            id = "rmtv_es",
            name = "Real Madrid TV (ES)",
            logoUrl = "https://upload.wikimedia.org/wikipedia/en/thumb/5/56/Real_Madrid_CF.svg/240px-Real_Madrid_CF.svg.png",
            group = "Football · La Liga",
            streamUrl = "https://rmtv.akamaized.net/hls/live/2043153/rmtv-es-web/master.m3u8",
            category = ChannelCategory.FOOTBALL,
            isFeatured = false,
            description = "Прямой эфир Real Madrid TV на испанском · ES",
            sourceTag = "ES"
        )
    )

    suspend fun fetchPlaylist(playlistUrl: String = DEFAULT_SPORTS_PLAYLIST_URL): Result<List<LiveChannel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeUrl = playlistUrl.trim()
                if (safeUrl == DEFAULT_SPORTS_PLAYLIST_URL || safeUrl.isEmpty() || safeUrl == "preset://cis_sports") {
                    fetchMergedEuroFootball()
                } else {
                    require(safeUrl.startsWith("https://", ignoreCase = true)) {
                        "Плейлист должен использовать безопасную ссылку https://"
                    }
                    val tag = detectTagFromUrl(safeUrl)
                    val parsed = fetchSingle(safeUrl, tag = tag)
                        .filterNot { isExtremeNoise(it.name, it.group, it.streamUrl) }
                    val finalList = if (safeUrl.contains("sports.m3u", ignoreCase = true)) {
                        val footballAndCombat = parsed.filter {
                            it.category == ChannelCategory.FOOTBALL ||
                                it.category == ChannelCategory.COMBAT ||
                                it.category == ChannelCategory.CIS
                        }
                        if (footballAndCombat.size >= 5) starterChannels + footballAndCombat else starterChannels + parsed
                    } else {
                        parsed
                    }
                    if (finalList.isEmpty()) {
                        error("В плейлисте не найдено доступных HTTPS-каналов")
                    }
                    val seen = mutableSetOf<String>()
                    sortChannels(finalList.filter { seen.add(it.streamUrl) }).take(200)
                }
            }
        }

    private suspend fun fetchMergedEuroFootball(): List<LiveChannel> = coroutineScope {
        val fetched = euroFootballBundle.map { (tag, url) ->
            async {
                runCatching { fetchSingle(url, tag) }.getOrDefault(emptyList())
            }
        }.awaitAll().flatten()

        val seenUrls = mutableSetOf<String>()
        val combined = (starterChannels + fetched)
            .filter { seenUrls.add(it.streamUrl) }
            .filterNot { isExtremeNoise(it.name, it.group, it.streamUrl) }

        // Strictly keep Football, European Club TV, CIS sports/public channels, and Combat
        val focused = combined.filter { ch ->
            ch.category == ChannelCategory.FOOTBALL ||
                ch.category == ChannelCategory.CIS ||
                ch.category == ChannelCategory.COMBAT ||
                isPopularFootballOrCisChannel(ch.name)
        }

        val finalPool = if (focused.size >= 10) focused else starterChannels + combined
        sortChannels(finalPool).take(200)
    }

    private fun fetchSingle(url: String, tag: String): List<LiveChannel> {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "CleanSportAndroid/1.0")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val body = response.body?.string().orEmpty()
            return parseM3u(body, tag)
        }
    }

    internal fun parseM3u(content: String, sourceTag: String = ""): List<LiveChannel> {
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
                    // ignore directives
                }

                line.startsWith("https://", ignoreCase = true) && currentMeta != null -> {
                    if (seenUrls.add(line)) {
                        val meta = currentMeta
                        val commaIdx = meta.lastIndexOf(',')
                        val rawName = if (commaIdx >= 0 && commaIdx + 1 < meta.length) {
                            meta.substring(commaIdx + 1).trim()
                        } else {
                            "Футбольный канал"
                        }
                        val cleanName = rawName
                            .replace(Regex("\\s*\\(Not 24/7\\)|\\s*\\[Geo-blocked\\]|\\s*\\(\\d+p\\)", RegexOption.IGNORE_CASE), "")
                            .trim()
                            .ifEmpty { rawName }

                        val isGeoBlocked = rawName.contains("Geo-blocked", ignoreCase = true)
                        if (!isGeoBlocked) {
                            val logo = extractAttribute(meta, "tvg-logo")
                                ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                            val group = extractAttribute(meta, "group-title") ?: "Футбол"
                            val category = classifyChannel(cleanName, group, line, sourceTag)
                            val featured = isHighPriorityFootballChannel(cleanName)

                            result.add(
                                LiveChannel(
                                    id = "ch_${line.hashCode().toUInt()}",
                                    name = cleanName,
                                    logoUrl = logo,
                                    group = group,
                                    streamUrl = line,
                                    category = category,
                                    isFeatured = featured,
                                    sourceTag = sourceTag,
                                    description = buildChannelDescription(category, sourceTag)
                                )
                            )
                        }
                    }
                    currentMeta = null
                }

                else -> currentMeta = null
            }
        }

        return result
    }

    private fun isExtremeNoise(name: String, group: String, url: String): Boolean {
        val hay = "$name $group $url".lowercase()
        // Never hide core football/club channels even if a group says something generic
        if (hay.contains("football") || hay.contains("soccer") || hay.contains("fifa") || hay.contains("real madrid") || hay.contains("barca") || hay.contains("varzish") || hay.contains("qazsport")) {
            return false
        }
        return excludedNoiseKeywords.any { hay.contains(it) }
    }

    private fun buildChannelDescription(category: ChannelCategory, sourceTag: String): String {
        val region = if (sourceTag.isNotBlank()) " · $sourceTag" else ""
        return when (category) {
            ChannelCategory.FOOTBALL -> "Европейский футбол · эфир$region"
            ChannelCategory.CIS -> "Канал СНГ · спорт / ТВ$region"
            ChannelCategory.COMBAT -> "Единоборства · бокс / ММА$region"
            ChannelCategory.ALL -> "Открытый спортивный эфир$region"
        }
    }

    private fun sortChannels(list: List<LiveChannel>): List<LiveChannel> {
        return list.sortedWith(
            compareByDescending<LiveChannel> { channelPriorityScore(it) }
                .thenBy { it.name.lowercase() }
        )
    }

    private fun channelPriorityScore(ch: LiveChannel): Int {
        val lower = ch.name.lowercase()
        var score = 0
        if (ch.category == ChannelCategory.FOOTBALL) score += 120
        if (ch.isFeatured) score += 80
        if (lower.contains("fifa+")) score += 110
        if (lower.contains("real madrid tv (en)")) score += 105
        if (lower.contains("real madrid")) score += 95
        if (lower.contains("barca") || lower.contains("barça") || lower.contains("milan") || lower.contains("juventus") || lower.contains("mutv") || lower.contains("chelsea") || lower.contains("man city") || lower.contains("city tv") || lower.contains("psg") || lower.contains("inter")) score += 90
        if (lower.contains("varzish") || lower.contains("варзиш")) score += 100
        if (lower.contains("qazsport") || lower.contains("казспорт")) score += 100
        if (lower.contains("football") || lower.contains("футбол") || lower.contains("futbol") || lower.contains("futebol") || lower.contains("calcio")) score += 70
        if (lower.contains("матч") || lower.contains("match")) score += 85
        if (lower.contains("belarus 5") || lower.contains("беларусь 5")) score += 75
        if (lower.contains("setanta") || lower.contains("eurosport") || lower.contains("uefa") || lower.contains("liga")) score += 65
        if (ch.category == ChannelCategory.COMBAT) score += 35
        if (ch.sourceTag in setOf("TJ", "KZ")) score += 25
        if (ch.logoUrl != null) score += 10
        return score
    }

    private fun extractAttribute(meta: String, attrName: String): String? {
        val regex = Regex("""$attrName="([^"]*)"""", RegexOption.IGNORE_CASE)
        return regex.find(meta)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    private fun detectTagFromUrl(url: String): String = when {
        url.contains("/tj.m3u", ignoreCase = true) -> "TJ"
        url.contains("/kz.m3u", ignoreCase = true) -> "KZ"
        url.contains("/ru.m3u", ignoreCase = true) -> "RU"
        url.contains("/by.m3u", ignoreCase = true) -> "BY"
        url.contains("sports.m3u", ignoreCase = true) -> "EU"
        else -> "M3U"
    }

    private fun isPopularFootballOrCisChannel(name: String): Boolean {
        val lower = name.lowercase()
        return listOf(
            "varzish", "варзиш", "qazsport", "футбол", "football", "soccer", "fifa",
            "real madrid", "barca", "milan", "chelsea", "city", "juventus", "mutv",
            "belarus 5", "беларусь 5", "матч", "setanta", "eurosport", "dazn"
        ).any { lower.contains(it) }
    }

    private fun classifyChannel(name: String, group: String, url: String, sourceTag: String): ChannelCategory {
        val hay = "$name $group $url".lowercase()
        return when {
            hay.contains("football") || hay.contains("soccer") || hay.contains("fifa") ||
                hay.contains("futebol") || hay.contains("futbol") || hay.contains("футбол") ||
                hay.contains("calcio") || hay.contains("liga") || hay.contains("uefa") ||
                hay.contains("real madrid") || hay.contains("barca") || hay.contains("barça") ||
                hay.contains("mutv") || hay.contains("chelsea") || hay.contains("milan") ||
                hay.contains("juventus") || hay.contains("inter tv") || hay.contains("lazio") ||
                hay.contains("roma") || hay.contains("bologna") || hay.contains("torino") ||
                hay.contains("varzish") || hay.contains("варзиш") -> ChannelCategory.FOOTBALL

            hay.contains("mma") || hay.contains("ufc") || hay.contains("fight") ||
                hay.contains("box") || hay.contains("бокс") || hay.contains("combat") ||
                hay.contains("glory") || hay.contains("wrestling") -> ChannelCategory.COMBAT

            sourceTag in setOf("RU", "KZ", "TJ", "BY") ||
                hay.contains("russia") || hay.contains("матч") || hay.contains("спорт") ||
                hay.contains("qazsport") || hay.contains("belarus") || hay.contains("setanta") -> ChannelCategory.CIS

            else -> ChannelCategory.ALL
        }
    }

    private fun isHighPriorityFootballChannel(name: String): Boolean {
        val lower = name.lowercase()
        return listOf(
            "fifa+", "real madrid", "barca", "barça", "milan", "juventus", "chelsea",
            "mutv", "varzish", "варзиш", "qazsport", "football", "футбол", "uefa",
            "calcio", "match", "матч", "belarus 5", "setanta"
        ).any { lower.contains(it) }
    }
}
