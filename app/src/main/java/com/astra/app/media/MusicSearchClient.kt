package com.astra.app.media

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class MusicTrackResult(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String = "",
    val previewUrl: String = "",
    val durationMs: Long = 0L,
    val isCuratedFallback: Boolean = false,
    val streamVideoId: String = "",
    val previewFallbackUrl: String = "",
    val isFullLength: Boolean = false
) {
    val playbackQuery: String
        get() = if (artist.isNotBlank()) "$title $artist" else title
}

data class ResolvedAudioStream(
    val streamUrl: String,
    val durationMs: Long = 0L,
    val artworkUrl: String = "",
    val isFullLength: Boolean = true
)

/**
 * Multi-source full-length music search and stream resolver:
 * 1. JioSaavn public API mirrors (direct full-length .mp4/.m4a streams + 500x500 art)
 * 2. Piped multi-instance mirrors (/search + /streams -> full .m4a/.opus audio + hi-res thumbs)
 * 3. Invidious multi-instance mirrors (/api/v1/search + /api/v1/videos)
 * 4. iTunes catalog fallback (1000x1000bb high-res artwork + 30s preview last-resort fallback)
 *
 * Uses a 1.5s per-mirror timeout with proper browser User-Agent headers so slow mirrors fail over fast.
 */
object MusicSearchClient {

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; ASTRA) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    private val saavnMirrors = listOf(
        "https://saavn.dev",
        "https://jiosaavn-api-privatecvc2.vercel.app",
        "https://saavn.sumit.co"
    )

    private val pipedMirrors = listOf(
        "https://pipedapi.kavin.rocks",
        "https://pipedapi.tokhmi.xyz",
        "https://pipedapi.moomoo.me",
        "https://pipedapi.syncpundit.io",
        "https://api-piped.mha.fi"
    )

    private val invidiousMirrors = listOf(
        "https://inv.nadeko.net",
        "https://invidious.nerdvpn.de",
        "https://invidious.privacyredirect.com",
        "https://yewtu.be"
    )

    private val fastClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(1200, TimeUnit.MILLISECONDS)
            .readTimeout(1400, TimeUnit.MILLISECONDS)
            .callTimeout(1500, TimeUnit.MILLISECONDS)
            .build()
    }

    private val fallbackClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3000, TimeUnit.MILLISECONDS)
            .readTimeout(3500, TimeUnit.MILLISECONDS)
            .callTimeout(4000, TimeUnit.MILLISECONDS)
            .build()
    }

    private val curatedCatalog: List<Pair<String, List<MusicTrackResult>>> = listOf(
        "phonk" to listOf(
            MusicTrackResult("cur-phonk-1", "METAMORPHOSIS", "INTERWORLD", "Phonk Gym", durationMs = 142_000L, isCuratedFallback = true),
            MusicTrackResult("cur-phonk-2", "NEON BLADE", "MoonDeity", "Phonk Gym", durationMs = 266_000L, isCuratedFallback = true),
            MusicTrackResult("cur-phonk-3", "CLOSE EYES", "DVRST", "Phonk Gym", durationMs = 132_000L, isCuratedFallback = true),
            MusicTrackResult("cur-phonk-4", "RAVE", "Dxrk ダーク", "Phonk Gym", durationMs = 169_000L, isCuratedFallback = true)
        ),
        "metal" to listOf(
            MusicTrackResult("cur-metal-1", "BFG Division", "Mick Gordon", "DOOM Heavy Metal Lift", durationMs = 506_000L, isCuratedFallback = true),
            MusicTrackResult("cur-metal-2", "Master of Puppets", "Metallica", "Heavy Metal Lift", durationMs = 515_000L, isCuratedFallback = true),
            MusicTrackResult("cur-metal-3", "Psychosocial", "Slipknot", "Heavy Metal Lift", durationMs = 284_000L, isCuratedFallback = true)
        ),
        "focus" to listOf(
            MusicTrackResult("cur-focus-1", "Time", "Hans Zimmer", "Deep Focus", durationMs = 275_000L, isCuratedFallback = true),
            MusicTrackResult("cur-focus-2", "Cornfield Chase", "Hans Zimmer", "Deep Focus", durationMs = 126_000L, isCuratedFallback = true),
            MusicTrackResult("cur-focus-3", "Weightless", "Marconi Union", "Deep Focus", durationMs = 485_000L, isCuratedFallback = true)
        ),
        "workout" to listOf(
            MusicTrackResult("cur-work-1", "Till I Collapse", "Eminem", "The Eminem Show", durationMs = 297_000L, isCuratedFallback = true),
            MusicTrackResult("cur-work-2", "Numb", "Linkin Park", "Meteora", durationMs = 187_000L, isCuratedFallback = true),
            MusicTrackResult("cur-work-3", "Stronger", "Kanye West", "Graduation", durationMs = 311_000L, isCuratedFallback = true),
            MusicTrackResult("cur-work-4", "Can't Hold Us", "Macklemore & Ryan Lewis", "PR Anthems", durationMs = 258_000L, isCuratedFallback = true)
        )
    )

    private fun executeGet(url: String, client: OkHttpClient = fastClient): String? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        }.getOrNull()
    }

    suspend fun searchTracks(rawQuery: String): List<MusicTrackResult> = withContext(Dispatchers.IO) {
        val clean = rawQuery.trim()
        if (clean.isEmpty()) return@withContext searchCuratedWorkoutTracks("")
        val encoded = URLEncoder.encode(clean, "UTF-8")

        coroutineScope {
            val fullStreamDeferred = async {
                searchSaavnMirrors(encoded)
                    .ifEmpty { searchPipedMirrors(encoded) }
                    .ifEmpty { searchInvidiousMirrors(encoded) }
            }
            val itunesDeferred = async {
                searchItunesCatalog(encoded)
            }

            val fullTracks = fullStreamDeferred.await()
            val itunesTracks = itunesDeferred.await()

            when {
                fullTracks.isNotEmpty() && itunesTracks.isNotEmpty() -> {
                    // Enrich Saavn/Piped full-length tracks with 1000x1000 square iTunes album artwork when titles match
                    fullTracks.map { track ->
                        val matchingItunes = itunesTracks.firstOrNull {
                            it.title.contains(track.title.take(12), ignoreCase = true) ||
                                track.title.contains(it.title.take(12), ignoreCase = true)
                        }
                        if (matchingItunes != null && matchingItunes.artworkUrl.isNotBlank()) {
                            track.copy(
                                artworkUrl = matchingItunes.artworkUrl,
                                previewFallbackUrl = track.previewFallbackUrl.ifBlank { matchingItunes.previewFallbackUrl }
                            )
                        } else track
                    }
                }
                fullTracks.isNotEmpty() -> fullTracks
                itunesTracks.isNotEmpty() -> itunesTracks
                else -> searchCuratedWorkoutTracks(clean)
            }
        }
    }

    /**
     * Resolves a full-length playable audio stream (.m4a / .opus / .mp4) for [track],
     * trying Piped/Invidious mirrors and Saavn full tracks before falling back to iTunes 30s preview.
     */
    suspend fun resolvePlayableStreamUrl(track: MusicTrackResult): ResolvedAudioStream? = withContext(Dispatchers.IO) {
        if (track.isFullLength && track.previewUrl.isNotBlank()) {
            return@withContext ResolvedAudioStream(
                streamUrl = track.previewUrl,
                durationMs = track.durationMs,
                artworkUrl = track.artworkUrl,
                isFullLength = true
            )
        }

        // 1. Resolve directly from YouTube/Piped/Invidious video ID when available
        if (track.streamVideoId.isNotBlank()) {
            val stream = resolveVideoIdAudioStream(track.streamVideoId)
            if (stream != null) {
                return@withContext stream.copy(
                    durationMs = stream.durationMs.takeIf { it > 0L } ?: track.durationMs,
                    artworkUrl = track.artworkUrl.ifBlank { stream.artworkUrl }
                )
            }
        }

        // 2. Try finding a full-length match across Saavn -> Piped -> Invidious by query
        val encoded = URLEncoder.encode(track.playbackQuery, "UTF-8")
        val saavnHit = searchSaavnMirrors(encoded).firstOrNull { it.previewUrl.isNotBlank() }
        if (saavnHit != null) {
            return@withContext ResolvedAudioStream(
                streamUrl = saavnHit.previewUrl,
                durationMs = saavnHit.durationMs.takeIf { it > 0L } ?: track.durationMs,
                artworkUrl = track.artworkUrl.ifBlank { saavnHit.artworkUrl },
                isFullLength = true
            )
        }

        val ytMatch = searchPipedMirrors(encoded).firstOrNull() ?: searchInvidiousMirrors(encoded).firstOrNull()
        if (ytMatch != null && ytMatch.streamVideoId.isNotBlank()) {
            val ytStream = resolveVideoIdAudioStream(ytMatch.streamVideoId)
            if (ytStream != null) {
                return@withContext ytStream.copy(
                    durationMs = ytStream.durationMs.takeIf { it > 0L } ?: ytMatch.durationMs.takeIf { it > 0L } ?: track.durationMs,
                    artworkUrl = track.artworkUrl.ifBlank { ytMatch.artworkUrl.ifBlank { ytStream.artworkUrl } }
                )
            }
        }

        // 3. Last-resort fallback: iTunes 30s preview stream
        val preview = track.previewFallbackUrl.ifBlank { track.previewUrl }.ifBlank {
            searchItunesCatalog(encoded).firstOrNull { it.previewUrl.isNotBlank() }?.previewUrl.orEmpty()
        }
        if (preview.isNotBlank()) {
            ResolvedAudioStream(
                streamUrl = preview,
                durationMs = 30_000L,
                artworkUrl = track.artworkUrl,
                isFullLength = false
            )
        } else {
            null
        }
    }

    private fun searchSaavnMirrors(encodedQuery: String): List<MusicTrackResult> {
        for (mirror in saavnMirrors) {
            val url = if (mirror.contains("api/")) {
                "$mirror?query=$encodedQuery&limit=12"
            } else if (mirror == "https://saavn.dev" || mirror == "https://saavn.sumit.co") {
                "$mirror/api/search/songs?query=$encodedQuery&limit=12"
            } else {
                "$mirror/search/songs?query=$encodedQuery&limit=12"
            }
            val body = executeGet(url) ?: continue
            val parsed = parseSaavnSongsJson(body)
            if (parsed.isNotEmpty()) return parsed
        }
        return emptyList()
    }

    private fun searchPipedMirrors(encodedQuery: String): List<MusicTrackResult> {
        for (mirror in pipedMirrors) {
            val body = executeGet("$mirror/search?q=$encodedQuery&filter=music_songs") ?: continue
            val parsed = parsePipedSearchJson(body)
            if (parsed.isNotEmpty()) return parsed
        }
        return emptyList()
    }

    private fun searchInvidiousMirrors(encodedQuery: String): List<MusicTrackResult> {
        for (mirror in invidiousMirrors) {
            val body = executeGet("$mirror/api/v1/search?q=$encodedQuery&type=video") ?: continue
            val parsed = parseInvidiousSearchJson(body)
            if (parsed.isNotEmpty()) return parsed
        }
        return emptyList()
    }

    private fun resolveVideoIdAudioStream(videoId: String): ResolvedAudioStream? {
        for (mirror in pipedMirrors) {
            val body = executeGet("$mirror/streams/$videoId") ?: continue
            val resolved = parsePipedStreamsJson(body)
            if (resolved != null) return resolved
        }
        for (mirror in invidiousMirrors) {
            val body = executeGet("$mirror/api/v1/videos/$videoId") ?: continue
            val resolved = parseInvidiousVideoJson(body)
            if (resolved != null) return resolved
        }
        return null
    }

    private fun searchItunesCatalog(encodedQuery: String): List<MusicTrackResult> {
        val body = executeGet(
            "https://itunes.apple.com/search?term=$encodedQuery&media=music&entity=song&limit=15",
            client = fallbackClient
        ) ?: return emptyList()
        return parseItunesTracksJson(body)
    }

    internal fun searchCuratedWorkoutTracks(rawQuery: String): List<MusicTrackResult> {
        val clean = rawQuery.trim().lowercase()
        val all = curatedCatalog.flatMap { it.second }
        if (clean.isBlank()) return all.take(8)

        val directMatches = all.filter {
            it.title.lowercase().contains(clean) ||
                it.artist.lowercase().contains(clean) ||
                it.album.lowercase().contains(clean)
        }
        if (directMatches.isNotEmpty()) return directMatches

        val tokens = clean.split(Regex("\\s+")).filter { it.length >= 2 }
        val tokenMatches = curatedCatalog
            .filter { (tag, tracks) ->
                tokens.any { tok ->
                    tag.contains(tok) || tracks.any {
                        it.title.lowercase().contains(tok) ||
                            it.artist.lowercase().contains(tok) ||
                            it.album.lowercase().contains(tok)
                    }
                }
            }
            .flatMap { it.second }
            .distinctBy { it.id }

        if (tokenMatches.isNotEmpty()) return tokenMatches

        return listOf(
            MusicTrackResult(
                id = "query-$clean",
                title = rawQuery.trim(),
                artist = "Full Track Search",
                album = "ASTRA Audio",
                isCuratedFallback = true
            )
        ) + all.take(4)
    }

    internal fun parseSaavnSongsJson(jsonBody: String): List<MusicTrackResult> {
        if (jsonBody.isBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(jsonBody)
            val dataObj = root.optJSONObject("data")
            val results = dataObj?.optJSONArray("results")
                ?: root.optJSONArray("results")
                ?: return@runCatching emptyList()

            buildList {
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val title = decodeHtmlEntities(item.optString("name").ifBlank { item.optString("title") }).trim()
                    if (title.isBlank()) continue

                    val artist = extractSaavnArtist(item)
                    val album = decodeHtmlEntities(
                        item.optJSONObject("album")?.optString("name").orEmpty()
                    ).trim()
                    val durationSec = item.optLong("duration", 0L).coerceAtLeast(0L)
                    val durationMs = durationSec * 1000L

                    val imageArr = item.optJSONArray("image")
                    val artUrl = pickBestQualityUrl(imageArr)
                        .replace("http://", "https://")
                        .replace("150x150", "500x500")
                        .replace("50x50", "500x500")

                    val downloadArr = item.optJSONArray("downloadUrl")
                    val streamUrl = pickBestQualityUrl(downloadArr)
                        .replace("http://", "https://")
                    if (streamUrl.isBlank()) continue

                    val id = item.optString("id").ifBlank { "saavn-$i" }
                    add(
                        MusicTrackResult(
                            id = "saavn-$id",
                            title = title,
                            artist = artist,
                            album = album,
                            artworkUrl = artUrl,
                            previewUrl = streamUrl,
                            durationMs = durationMs,
                            isFullLength = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun extractSaavnArtist(item: JSONObject): String {
        val primaryArtists = item.optJSONObject("artists")?.optJSONArray("primary")
        if (primaryArtists != null && primaryArtists.length() > 0) {
            val names = buildList {
                for (j in 0 until minOf(primaryArtists.length(), 2)) {
                    val n = primaryArtists.optJSONObject(j)?.optString("name")?.trim().orEmpty()
                    if (n.isNotBlank()) add(decodeHtmlEntities(n))
                }
            }
            if (names.isNotEmpty()) return names.joinToString(", ")
        }
        return decodeHtmlEntities(item.optString("primaryArtists").trim())
    }

    private fun pickBestQualityUrl(arr: JSONArray?): String {
        if (arr == null || arr.length() == 0) return ""
        var bestUrl = ""
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val candidate = obj.optString("url").ifBlank { obj.optString("link") }.trim()
            if (candidate.isNotBlank()) bestUrl = candidate
        }
        return bestUrl
    }

    internal fun parsePipedSearchJson(jsonBody: String): List<MusicTrackResult> {
        if (jsonBody.isBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(jsonBody)
            val items = root.optJSONArray("items") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    val relUrl = item.optString("url").trim()
                    val videoId = relUrl.substringAfter("v=", "").substringBefore("&").ifBlank {
                        relUrl.substringAfterLast("/")
                    }
                    if (title.isBlank() || videoId.isBlank()) continue
                    val artist = item.optString("uploaderName").trim()
                    val durationSec = item.optLong("duration", 0L).coerceAtLeast(0L)
                    if (durationSec <= 0L) continue
                    val thumb = item.optString("thumbnail").trim()
                    add(
                        MusicTrackResult(
                            id = "yt-$videoId",
                            title = title,
                            artist = artist,
                            album = "Full Track",
                            artworkUrl = thumb,
                            previewUrl = "",
                            durationMs = durationSec * 1000L,
                            streamVideoId = videoId,
                            isFullLength = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    internal fun parsePipedStreamsJson(jsonBody: String): ResolvedAudioStream? {
        if (jsonBody.isBlank()) return null
        return runCatching {
            val root = JSONObject(jsonBody)
            val streams = root.optJSONArray("audioStreams") ?: return@runCatching null
            var bestUrl = ""
            var bestScore = -1
            for (i in 0 until streams.length()) {
                val s = streams.optJSONObject(i) ?: continue
                val url = s.optString("url").trim()
                if (url.isBlank()) continue
                val mime = s.optString("mimeType").lowercase()
                val bitrate = s.optInt("bitrate", 0)
                val containerBonus = when {
                    mime.contains("mp4") || mime.contains("m4a") -> 1_000_000
                    mime.contains("opus") || mime.contains("webm") -> 500_000
                    else -> 0
                }
                val score = containerBonus + bitrate
                if (score > bestScore) {
                    bestScore = score
                    bestUrl = url
                }
            }
            if (bestUrl.isBlank()) return@runCatching null
            val durationMs = root.optLong("duration", 0L).coerceAtLeast(0L) * 1000L
            val art = root.optString("thumbnailUrl").trim()
            ResolvedAudioStream(
                streamUrl = bestUrl,
                durationMs = durationMs,
                artworkUrl = art,
                isFullLength = true
            )
        }.getOrNull()
    }

    internal fun parseInvidiousSearchJson(jsonBody: String): List<MusicTrackResult> {
        if (jsonBody.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(jsonBody)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val videoId = item.optString("videoId").trim()
                    val title = item.optString("title").trim()
                    val durationSec = item.optLong("lengthSeconds", 0L).coerceAtLeast(0L)
                    if (videoId.isBlank() || title.isBlank() || durationSec <= 0L) continue
                    val artist = item.optString("author").trim()
                    val thumbs = item.optJSONArray("videoThumbnails")
                    val bestThumb = pickBestInvidiousThumbnail(thumbs)
                    add(
                        MusicTrackResult(
                            id = "inv-$videoId",
                            title = title,
                            artist = artist,
                            album = "Full Track",
                            artworkUrl = bestThumb,
                            durationMs = durationSec * 1000L,
                            streamVideoId = videoId,
                            isFullLength = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    internal fun parseInvidiousVideoJson(jsonBody: String): ResolvedAudioStream? {
        if (jsonBody.isBlank()) return null
        return runCatching {
            val root = JSONObject(jsonBody)
            val formats = root.optJSONArray("adaptiveFormats") ?: return@runCatching null
            var bestUrl = ""
            var bestScore = -1
            for (i in 0 until formats.length()) {
                val f = formats.optJSONObject(i) ?: continue
                val type = f.optString("type").lowercase()
                if (!type.startsWith("audio/")) continue
                val url = f.optString("url").trim()
                if (url.isBlank()) continue
                val bitrate = f.optString("bitrate").toIntOrNull() ?: 0
                val containerBonus = if (type.contains("mp4") || type.contains("m4a")) 1_000_000 else 500_000
                val score = containerBonus + bitrate
                if (score > bestScore) {
                    bestScore = score
                    bestUrl = url
                }
            }
            if (bestUrl.isBlank()) return@runCatching null
            val durationMs = root.optLong("lengthSeconds", 0L).coerceAtLeast(0L) * 1000L
            ResolvedAudioStream(
                streamUrl = bestUrl,
                durationMs = durationMs,
                isFullLength = true
            )
        }.getOrNull()
    }

    private fun pickBestInvidiousThumbnail(arr: JSONArray?): String {
        if (arr == null || arr.length() == 0) return ""
        var best = ""
        var maxWidth = -1
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val u = obj.optString("url").trim()
            val w = obj.optInt("width", 0)
            if (u.isNotBlank() && w >= maxWidth) {
                maxWidth = w
                best = u
            }
        }
        return best
    }

    internal fun parseItunesTracksJson(jsonBody: String): List<MusicTrackResult> {
        if (jsonBody.isBlank()) return emptyList()
        return runCatching {
            val root = JSONObject(jsonBody)
            val results = root.optJSONArray("results") ?: return@runCatching emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val title = item.optString("trackName").trim()
                    val artist = item.optString("artistName").trim()
                    if (title.isBlank()) continue
                    val trackId = item.optLong("trackId", i.toLong()).toString()
                    val album = item.optString("collectionName").trim()
                    val rawArt = item.optString("artworkUrl100").trim().ifBlank {
                        item.optString("artworkUrl60").trim()
                    }
                    val highResArt = rawArt
                        .replace("100x100bb", "1000x1000bb")
                        .replace("60x60bb", "600x600bb")
                    val preview = item.optString("previewUrl").trim()
                    val trackTimeMs = item.optLong("trackTimeMillis", 0L).coerceAtLeast(0L)
                    val durationMs = if (trackTimeMs > 0L) trackTimeMs else 30_000L
                    add(
                        MusicTrackResult(
                            id = trackId,
                            title = title,
                            artist = artist,
                            album = album,
                            artworkUrl = highResArt,
                            previewUrl = preview,
                            previewFallbackUrl = preview,
                            durationMs = durationMs,
                            isFullLength = false,
                            isCuratedFallback = false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun decodeHtmlEntities(input: String): String =
        input.replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace("&#039;", "'")
            .replace("&apos;", "'")
}
