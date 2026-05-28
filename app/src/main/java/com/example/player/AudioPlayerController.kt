package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log
import com.example.services.PlayedTrack
import com.example.services.TrackDao
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AudioPlayerController(
    private val context: Context,
    private val trackDao: TrackDao
) {
    private var mediaPlayer: MediaPlayer? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressTrackingJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private var currentPlaylist: List<Track> = emptyList()
    private var originalPlaylist: List<Track> = emptyList()

    init {
        setupMediaPlayer()
    }

    private fun setupMediaPlayer() {
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { mp ->
                mp.start()
                _playbackState.update { it.copy(isPlaying = true) }
                startTrackingProgress()
            }
            setOnCompletionListener {
                handlePlaybackCompletion()
            }
            setOnErrorListener { _, what, extra ->
                Log.e("AudioPlayer", "MediaPlayer Error: what = $what, extra = $extra")
                _playbackState.update { it.copy(isPlaying = false) }
                stopTrackingProgress()
                false
            }
        }
    }

    fun setPlaylist(tracks: List<Track>) {
        originalPlaylist = tracks
        currentPlaylist = if (_playbackState.value.isShuffle) tracks.shuffled() else tracks
    }

    fun playTrack(track: Track) {
        coroutineScope.launch {
            try {
                // Record history
                val played = PlayedTrack(
                    id = track.id,
                    title = track.title,
                    artist = track.artist,
                    album = track.album,
                    durationMs = track.durationMs,
                    audioUrl = track.audioUrl,
                    coverUrl = track.coverUrl
                )
                withContext(Dispatchers.IO) {
                    trackDao.insertHistory(played)
                }
                
                _playbackState.update { 
                    it.copy(
                        currentTrack = track, 
                        progressMs = 0L,
                        isPlaying = false
                    )
                }
                
                stopTrackingProgress()
                
                mediaPlayer?.apply {
                    reset()
                    setDataSource(track.audioUrl)
                    prepareAsync() // Asynchronous preparation so it doesn't block the UI thread!
                }
            } catch (e: Exception) {
                Log.e("AudioPlayer", "Failed to play track: ${e.message}", e)
            }
        }
    }

    fun togglePlayPause() {
        val playing = _playbackState.value.isPlaying
        val track = _playbackState.value.currentTrack
        
        if (track == null && originalPlaylist.isNotEmpty()) {
            playTrack(originalPlaylist.first())
            return
        }

        if (playing) {
            mediaPlayer?.pause()
            _playbackState.update { it.copy(isPlaying = false) }
            stopTrackingProgress()
        } else {
            mediaPlayer?.start()
            _playbackState.update { it.copy(isPlaying = true) }
            startTrackingProgress()
        }
    }

    fun seekTo(progressMs: Long) {
        mediaPlayer?.let { mp ->
            try {
                mp.seekTo(progressMs.toInt())
                _playbackState.update { it.copy(progressMs = progressMs) }
            } catch (e: Exception) {
                Log.e("AudioPlayer", "Seek failed: ${e.message}")
            }
        }
    }

    fun next() {
        val state = _playbackState.value
        val current = state.currentTrack ?: return
        val list = if (state.isShuffle) currentPlaylist else originalPlaylist
        val currentIndex = list.indexOfFirst { it.id == current.id }
        
        if (currentIndex != -1 && currentIndex < list.size - 1) {
            playTrack(list[currentIndex + 1])
        } else if (state.isRepeat && list.isNotEmpty()) {
            playTrack(list.first())
        } else if (list.isNotEmpty()) {
            // Circle back
            playTrack(list.first())
        }
    }

    fun previous() {
        val state = _playbackState.value
        val current = state.currentTrack ?: return
        val list = if (state.isShuffle) currentPlaylist else originalPlaylist
        val currentIndex = list.indexOfFirst { it.id == current.id }
        
        if (currentIndex > 0) {
            playTrack(list[currentIndex - 1])
        } else if (list.isNotEmpty()) {
            // Go to the last track
            playTrack(list.last())
        }
    }

    fun toggleShuffle() {
        _playbackState.update { state ->
            val newValue = !state.isShuffle
            currentPlaylist = if (newValue) originalPlaylist.shuffled() else originalPlaylist
            state.copy(isShuffle = newValue)
        }
    }

    fun toggleRepeat() {
        _playbackState.update { state ->
            state.copy(isRepeat = !state.isRepeat)
        }
    }

    fun setVolume(volume: Float) {
        mediaPlayer?.setVolume(volume, volume)
        _playbackState.update { state ->
            state.copy(volume = volume, isMuted = volume == 0f)
        }
    }

    fun toggleMute() {
        _playbackState.update { state ->
            val nowMuted = !state.isMuted
            val targetVolume = if (nowMuted) 0f else state.volume
            mediaPlayer?.setVolume(targetVolume, targetVolume)
            state.copy(isMuted = nowMuted)
        }
    }

    private fun handlePlaybackCompletion() {
        val state = _playbackState.value
        if (state.isRepeat) {
            // Loop current track
            state.currentTrack?.let { playTrack(it) }
        } else {
            // Autoplay next track
            next()
        }
    }

    private fun startTrackingProgress() {
        progressTrackingJob?.cancel()
        progressTrackingJob = coroutineScope.launch {
            while (isActive) {
                mediaPlayer?.let { mp ->
                    if (mp.isPlaying) {
                        val pos = mp.currentPosition.toLong()
                        _playbackState.update { it.copy(progressMs = pos) }
                    }
                }
                delay(200)
            }
        }
    }

    private fun stopTrackingProgress() {
        progressTrackingJob?.cancel()
        progressTrackingJob = null
    }

    fun updateFavorites(favoriteIds: Set<String>) {
        _playbackState.update { it.copy(favorites = favoriteIds) }
    }

    fun release() {
        stopTrackingProgress()
        coroutineScope.cancel()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
