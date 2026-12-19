package com.astra.app.media

data class MusicTrackResult(
    val id: String,
    val title: String,
    val artist: String = "",
    val album: String = "",
    val artworkUrl: String = "",
    val durationMs: Long = 0L,
    val isCuratedFallback: Boolean = false
) {
    val playbackQuery: String
        get() = if (artist.isNotBlank() && artist != "Workout Search") "$title $artist" else title
}

/**
 * Provides clean on-device workout music search suggestions for external handoff to
 * Spotify or YouTube Music via [ProviderLauncher] with zero third-party scraping or remote streams.
 */
object MusicSearchClient {

    private val workoutSearchSuggestions: List<MusicTrackResult> = listOf(
        MusicTrackResult(
            id = "workout-high-energy",
            title = "High Energy Workout",
            artist = "Workout Search",
            album = "Power & Tempo",
            isCuratedFallback = true
        ),
        MusicTrackResult(
            id = "workout-heavy-lifting",
            title = "Heavy Lifting",
            artist = "Workout Search",
            album = "Strength & PRs",
            isCuratedFallback = true
        ),
        MusicTrackResult(
            id = "workout-cardio-140bpm",
            title = "Cardio 140 BPM",
            artist = "Workout Search",
            album = "Running & Conditioning",
            isCuratedFallback = true
        ),
        MusicTrackResult(
            id = "workout-warmup-lofi",
            title = "Warm-Up Lo-Fi",
            artist = "Workout Search",
            album = "Mobility & Prep",
            isCuratedFallback = true
        ),
        MusicTrackResult(
            id = "workout-cooldown-stretch",
            title = "Cooldown Stretch",
            artist = "Workout Search",
            album = "Recovery & Breath",
            isCuratedFallback = true
        ),
        MusicTrackResult(
            id = "workout-hiit-intervals",
            title = "HIIT Intervals",
            artist = "Workout Search",
            album = "Sprint & Conditioning",
            isCuratedFallback = true
        )
    )

    fun defaultWorkoutSuggestions(): List<MusicTrackResult> = workoutSearchSuggestions

    suspend fun searchTracks(rawQuery: String): List<MusicTrackResult> =
        searchWorkoutSuggestions(rawQuery)

    internal fun searchWorkoutSuggestions(rawQuery: String): List<MusicTrackResult> {
        val clean = rawQuery.trim()
        if (clean.isBlank()) return workoutSearchSuggestions

        val lower = clean.lowercase()
        val matchingSuggestions = workoutSearchSuggestions.filter {
            it.title.lowercase().contains(lower) ||
                it.album.lowercase().contains(lower)
        }
        val exactMatch = matchingSuggestions.any { it.title.equals(clean, ignoreCase = true) }
        val customEntry = if (!exactMatch) {
            listOf(
                MusicTrackResult(
                    id = "query-$lower",
                    title = clean,
                    artist = "Workout Search",
                    album = "Open in Spotify or YT Music",
                    isCuratedFallback = true
                )
            )
        } else {
            emptyList()
        }

        val combined = customEntry + matchingSuggestions
        return if (combined.isNotEmpty()) combined else customEntry
    }
}
