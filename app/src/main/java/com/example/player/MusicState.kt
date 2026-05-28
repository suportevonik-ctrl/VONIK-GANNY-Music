package com.example.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable

@Immutable
data class LyricLine(
    val timestampMs: Long,
    val text: String
)

@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val audioUrl: String,
    val coverUrl: String,
    val lyrics: List<LyricLine> = emptyList()
)

data class PlaybackState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val progressMs: Long = 0L,
    val volume: Float = 0.8f,
    val isMuted: Boolean = false,
    val isShuffle: Boolean = false,
    val isRepeat: Boolean = false,
    val favorites: Set<String> = emptySet(),
    val history: List<Track> = emptyList()
)
