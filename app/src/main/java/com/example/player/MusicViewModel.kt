package com.example.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.services.FavoriteTrack
import com.example.services.TrackDao
import com.example.supabase.SupabaseService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface MusicUiState {
    object Loading : MusicUiState
    data class Success(
        val catalog: List<Track>,
        val searchResults: List<Track>,
        val favorites: List<Track>,
        val history: List<Track>
    ) : MusicUiState
}

class MusicViewModel(
    private val supabaseService: SupabaseService,
    private val trackDao: TrackDao,
    private val audioController: AudioPlayerController
) : ViewModel() {

    private val _catalog = MutableStateFlow<List<Track>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Expose natural player states from controller reactively to the Compose UI block
    val playbackState: StateFlow<PlaybackState> = audioController.playbackState

    val uiState: StateFlow<MusicUiState> = combine(
        _catalog,
        _searchQuery,
        trackDao.getFavorites(),
        trackDao.getHistory()
    ) { catalog, query, favEntities, histEntities ->
        val favorites = favEntities.map { entity ->
            Track(
                id = entity.id,
                title = entity.title,
                artist = entity.artist,
                album = entity.album,
                durationMs = entity.durationMs,
                audioUrl = entity.audioUrl,
                coverUrl = entity.coverUrl
            )
        }

        val history = histEntities.map { entity ->
            Track(
                id = entity.id,
                title = entity.title,
                artist = entity.artist,
                album = entity.album,
                durationMs = entity.durationMs,
                audioUrl = entity.audioUrl,
                coverUrl = entity.coverUrl
            )
        }

        val filteredCatalog = if (query.isBlank()) {
            catalog
        } else {
            catalog.filter { 
                it.title.contains(query, ignoreCase = true) || 
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true)
            }
        }

        // Notify active set of favorite IDs inside playback state
        val favoriteIds = favEntities.map { it.id }.toSet()
        audioController.updateFavorites(favoriteIds)

        MusicUiState.Success(
            catalog = catalog,
            searchResults = filteredCatalog,
            favorites = favorites,
            history = history
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MusicUiState.Loading
    )

    init {
        loadMusicCatalog()
    }

    private fun loadMusicCatalog() {
        viewModelScope.launch {
            try {
                val list = supabaseService.fetchCatalogue()
                _catalog.value = list
                audioController.setPlaylist(list)
            } catch (e: Exception) {
                _catalog.value = emptyList()
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun selectTrack(track: Track, customList: List<Track>? = null) {
        val activeList = customList ?: _catalog.value
        audioController.setPlaylist(activeList)
        audioController.playTrack(track)
    }

    fun togglePlayPause() {
        audioController.togglePlayPause()
    }

    fun seekTo(progressMs: Long) {
        audioController.seekTo(progressMs)
    }

    fun skipToNext() {
        audioController.next()
    }

    fun skipToPrevious() {
        audioController.previous()
    }

    fun toggleShuffle() {
        audioController.toggleShuffle()
    }

    fun toggleRepeat() {
        audioController.toggleRepeat()
    }

    fun setVolume(volume: Float) {
        audioController.setVolume(volume)
    }

    fun toggleMute() {
        audioController.toggleMute()
    }

    // Direct Room Database transactional operations
    fun toggleFavorite(track: Track) {
        viewModelScope.launch(Dispatchers.IO) {
            val favs = trackDao.getFavorites().first()
            val isFav = favs.any { it.id == track.id }
            if (isFav) {
                trackDao.deleteFavoriteById(track.id)
            } else {
                trackDao.insertFavorite(
                    FavoriteTrack(
                        id = track.id,
                        title = track.title,
                        artist = track.artist,
                        album = track.album,
                        durationMs = track.durationMs,
                        audioUrl = track.audioUrl,
                        coverUrl = track.coverUrl
                    )
                )
            }
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            trackDao.clearHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioController.release()
    }
}
