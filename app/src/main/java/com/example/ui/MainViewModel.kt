package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.PlaylistWithCount
import com.example.data.local.SongEntity
import com.example.data.model.AudioSourceType
import com.example.data.model.ChoirProfile
import com.example.data.model.CoverSourceType
import com.example.data.model.SortOption
import com.example.data.model.StorageStats
import com.example.data.model.ThemeMode
import com.example.data.repository.SongRepository
import com.example.data.repository.UserPreferences
import com.example.data.repository.UserPreferencesRepository
import com.example.data.storage.AppShareHelper
import com.example.media.MusicController
import com.example.media.PlayerUiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LibraryFilterState(
    val query: String = "",
    val selectedCategory: String? = null,
    val selectedLanguage: String = "All Languages",
    val offlineOnly: Boolean = false,
    val sortOption: SortOption = SortOption.NUMBER,
    val selectedLetter: String? = null
)

data class AdminDashboardState(
    val isWorking: Boolean = false,
    val statusMessage: String? = null,
    val storageStats: StorageStats = StorageStats(0, 0, 0L),
    val isOnline: Boolean = false
)

data class SongReaderState(
    val currentSong: SongEntity? = null,
    val queue: List<SongEntity> = emptyList(),
    val fontSizeSp: Float = 17f
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SongRepository(application)
    private val preferencesRepo = UserPreferencesRepository(application)

    private val musicController = MusicController(
        context = application,
        storage = repository.mediaStorage,
        onSongStarted = { songId -> repository.recordSongPlayed(songId) }
    )

    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    private val _filterState = MutableStateFlow(LibraryFilterState())
    val filterState: StateFlow<LibraryFilterState> = _filterState.asStateFlow()

    private val _adminState = MutableStateFlow(AdminDashboardState())
    val adminState: StateFlow<AdminDashboardState> = _adminState.asStateFlow()

    private val _readerState = MutableStateFlow(SongReaderState())
    val readerState: StateFlow<SongReaderState> = _readerState.asStateFlow()

    val playerState: StateFlow<PlayerUiState> = musicController.state

    val userPreferences: StateFlow<UserPreferences> = preferencesRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val publishedSongs: StateFlow<List<SongEntity>> = repository.publishedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSongsAdmin: StateFlow<List<SongEntity>> = repository.allSongsAdmin
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredSongs: StateFlow<List<SongEntity>> = repository.featuredSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyAddedSongs: StateFlow<List<SongEntity>> = repository.recentlyAddedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val popularSongs: StateFlow<List<SongEntity>> = repository.popularSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSongs: StateFlow<List<SongEntity>> = repository.favoriteSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayedSongs: StateFlow<List<SongEntity>> = repository.recentlyPlayedSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistWithCount>> = repository.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredSongs: StateFlow<List<SongEntity>> = combine(
        publishedSongs,
        _filterState
    ) { songs, filter ->
        val q = filter.query.trim().lowercase()
        val filtered = songs.filter { song ->
            val matchesQuery = q.isEmpty() ||
                song.title.lowercase().contains(q) ||
                song.artistName.lowercase().contains(q) ||
                song.choirName.lowercase().contains(q) ||
                song.category.lowercase().contains(q) ||
                song.lyrics.lowercase().contains(q) ||
                song.bibleVerse.lowercase().contains(q) ||
                song.songNumber.toString() == q
            val matchesCategory = filter.selectedCategory == null || song.category == filter.selectedCategory
            val matchesLang = filter.selectedLanguage == "All Languages" || song.language == filter.selectedLanguage
            val matchesOffline = !filter.offlineOnly || song.isDownloadedOffline
            val matchesLetter = filter.selectedLetter == null ||
                song.title.trim().firstOrNull()?.uppercaseChar()?.toString() == filter.selectedLetter
            matchesQuery && matchesCategory && matchesLang && matchesOffline && matchesLetter
        }
        when (filter.sortOption) {
            SortOption.NUMBER -> filtered.sortedBy { it.songNumber }
            SortOption.ALPHABETICAL -> filtered.sortedBy { it.title.lowercase() }
            SortOption.POPULAR -> filtered.sortedByDescending { it.playCount }
            SortOption.RECENT -> filtered.sortedByDescending { it.addedAt }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val choirProfiles: StateFlow<List<ChoirProfile>> = publishedSongs.map { songs ->
        songs.groupBy { it.choirName }
            .map { (choirName, list) ->
                ChoirProfile(
                    name = choirName,
                    songCount = list.size,
                    leadArtists = list.map { it.artistName }.distinct().take(4),
                    primaryCategory = list.groupingBy { it.category }.eachCount()
                        .maxByOrNull { it.value }?.key ?: "Dinka SDA Gospel Songs"
                )
            }
            .sortedByDescending { it.songCount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initializeLibrary()
            _isInitialized.value = true
            refreshAdminStats()
        }
        musicController.connect()

        // Live network status observer (app works 100% offline; optional radio/sync only activate when online)
        viewModelScope.launch {
            repository.observeOnlineStatus().collect { online ->
                _adminState.update { it.copy(isOnline = online) }
            }
        }

        // Keep player and reader metadata (like favorite status or edited lyrics) synced with Room
        viewModelScope.launch {
            publishedSongs.collect { songs ->
                if (songs.isNotEmpty()) {
                    musicController.updateQueueSongMetadata(songs)
                    val byId = songs.associateBy { it.id }
                    _readerState.update { state ->
                        val refreshedQueue = state.queue.map { byId[it.id] ?: it }
                        val refreshedCurrent = state.currentSong?.let { byId[it.id] ?: it }
                        state.copy(currentSong = refreshedCurrent, queue = refreshedQueue)
                    }
                }
            }
        }
    }

    fun observePlaylistSongs(playlistId: Long): Flow<List<SongEntity>> =
        repository.observePlaylistSongs(playlistId)

    // --- Written Song Reader Navigation ---

    fun openSongReader(song: SongEntity, queue: List<SongEntity> = publishedSongs.value) {
        val safeQueue = if (queue.any { it.id == song.id }) queue else listOf(song) + queue
        _readerState.update { it.copy(currentSong = song, queue = safeQueue) }
        viewModelScope.launch {
            repository.recordSongPlayed(song.id)
        }
    }

    fun closeSongReader() {
        _readerState.update { it.copy(currentSong = null) }
    }

    fun openNextSongInReader() {
        val st = _readerState.value
        val cur = st.currentSong ?: return
        if (st.queue.isEmpty()) return
        val idx = st.queue.indexOfFirst { it.id == cur.id }
        val nextIdx = if (idx >= 0 && idx + 1 < st.queue.size) idx + 1 else 0
        openSongReader(st.queue[nextIdx], st.queue)
    }

    fun openPreviousSongInReader() {
        val st = _readerState.value
        val cur = st.currentSong ?: return
        if (st.queue.isEmpty()) return
        val idx = st.queue.indexOfFirst { it.id == cur.id }
        val prevIdx = if (idx > 0) idx - 1 else st.queue.lastIndex
        openSongReader(st.queue[prevIdx], st.queue)
    }

    fun increaseReaderFontSize() {
        _readerState.update { it.copy(fontSizeSp = (it.fontSizeSp + 1.5f).coerceAtMost(26f)) }
    }

    fun decreaseReaderFontSize() {
        _readerState.update { it.copy(fontSizeSp = (it.fontSizeSp - 1.5f).coerceAtLeast(14f)) }
    }

    // --- Optional Audio Controls (when Admin uploads an MP3 or online radio is used) ---

    fun playSong(song: SongEntity, queue: List<SongEntity> = publishedSongs.value) {
        if (song.hasAudio) {
            musicController.playSong(song, queue.ifEmpty { listOf(song) })
        }
    }

    fun stopAudioPlayback() {
        musicController.stopPlayback()
    }

    fun openRandomSongInReader(queue: List<SongEntity> = publishedSongs.value) {
        if (queue.isEmpty()) return
        val randomSong = queue.random()
        openSongReader(randomSong, queue)
    }

    fun togglePlayPause() = musicController.togglePlayPause()

    fun seekTo(positionMs: Long) = musicController.seekTo(positionMs)

    fun skipNext() = musicController.skipNext()

    fun skipPrevious() = musicController.skipPrevious()

    fun toggleShuffle() = musicController.toggleShuffle()

    fun cycleRepeatMode() = musicController.cycleRepeatMode()

    fun startOnlineRadio(url: String, stationName: String = "Adventist Gospel Radio") {
        if (!repository.isOnline()) {
            _adminState.update {
                it.copy(statusMessage = "Live radio requires internet. All 179 written songs remain available offline.")
            }
            return
        }
        musicController.playOnlineRadio(url, stationName)
    }

    // --- Filters & Search ---

    fun updateSearchQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun selectCategory(category: String?) {
        _filterState.update { it.copy(selectedCategory = category) }
    }

    fun selectSortOption(option: SortOption) {
        _filterState.update { it.copy(sortOption = option) }
    }

    fun toggleOfflineOnlyFilter() {
        _filterState.update { it.copy(offlineOnly = !it.offlineOnly) }
    }

    fun selectLanguageFilter(language: String) {
        _filterState.update { it.copy(selectedLanguage = language) }
        viewModelScope.launch { preferencesRepo.setPreferredLanguage(language) }
    }

    fun selectAlphabetLetter(letter: String?) {
        _filterState.update {
            it.copy(
                selectedLetter = if (it.selectedLetter == letter) null else letter,
                sortOption = if (letter != null) SortOption.ALPHABETICAL else it.sortOption
            )
        }
    }

    fun clearAllFilters() {
        _filterState.value = LibraryFilterState()
    }

    // --- Favorites & Playlists ---

    fun toggleFavorite(songId: Long) {
        viewModelScope.launch {
            repository.toggleFavorite(songId)
        }
    }

    fun createPlaylist(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(name, description)
        }
    }

    fun createPlaylistAndAddSong(name: String, songId: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val pid = repository.createPlaylist(name, "")
            repository.addSongToPlaylist(pid, songId)
        }
    }

    fun renamePlaylist(playlistId: Long, name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.renamePlaylist(playlistId, name, description)
        }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun clearRecentHistory() {
        viewModelScope.launch {
            repository.clearRecentHistory()
        }
    }

    // --- Theme, Download Link & Preferences ---

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesRepo.setThemeMode(mode) }
    }

    fun saveAppDownloadLink(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) {
            viewModelScope.launch {
                preferencesRepo.setAppDownloadLink("")
                _adminState.update { it.copy(statusMessage = "Cleared saved app download link.") }
            }
            return true
        }
        val normalized = AppShareHelper.normalizeDownloadLink(trimmed)
        if (!AppShareHelper.isValidWebUrl(normalized)) {
            _adminState.update { it.copy(statusMessage = "Enter a valid web link (e.g. https://drive.google.com/... or GitHub Releases link).") }
            return false
        }
        viewModelScope.launch {
            preferencesRepo.setAppDownloadLink(normalized)
            _adminState.update { it.copy(statusMessage = "Saved app download link for easy sharing.") }
        }
        return true
    }

    fun shareInstalledApk(
        onReady: (Uri) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            _adminState.update { it.copy(isWorking = true) }
            AppShareHelper.prepareShareableApkUri(getApplication())
                .onSuccess { uri ->
                    _adminState.update { it.copy(isWorking = false) }
                    onReady(uri)
                }
                .onFailure { err ->
                    val msg = err.message ?: "Unable to prepare APK file for sharing."
                    _adminState.update { it.copy(isWorking = false, statusMessage = msg) }
                    onError(msg)
                }
        }
    }

    // --- Emma Studio Admin Actions ---

    fun refreshAdminStats() {
        viewModelScope.launch {
            val stats = repository.getStorageStats()
            val online = repository.isOnline()
            _adminState.update { it.copy(storageStats = stats, isOnline = online) }
        }
    }

    suspend fun getNextSongNumber(): Int = repository.getNextSongNumber()

    fun saveAdminSong(
        existingId: Long,
        songNumber: Int,
        title: String,
        bibleVerse: String,
        artistName: String,
        choirName: String,
        albumName: String,
        category: String,
        language: String,
        lyrics: String,
        importedAudioUri: Uri?,
        importedCoverUri: Uri?,
        existingAudioType: String,
        existingAudioPath: String,
        existingCoverType: String,
        existingCoverPath: String,
        existingDurationMs: Long,
        remoteAudioUrl: String,
        isFeatured: Boolean,
        isPublished: Boolean,
        isFavorite: Boolean,
        playCount: Int,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            _adminState.update { it.copy(isWorking = true, statusMessage = null) }
            try {
                var finalAudioType = existingAudioType
                var finalAudioPath = existingAudioPath
                var finalDurationMs = existingDurationMs
                var isOffline = existingAudioType != AudioSourceType.REMOTE_URL

                if (importedAudioUri != null) {
                    val res = repository.importAudioFile(importedAudioUri)
                    res.onSuccess {
                        finalAudioType = AudioSourceType.LOCAL_FILE
                        finalAudioPath = it.localPath
                        finalDurationMs = it.durationMs
                        isOffline = true
                    }.onFailure { err ->
                        _adminState.update {
                            it.copy(isWorking = false, statusMessage = "Audio import failed: ${err.message}")
                        }
                        return@launch
                    }
                } else if (remoteAudioUrl.isNotBlank()) {
                    finalAudioType = AudioSourceType.REMOTE_URL
                    finalAudioPath = remoteAudioUrl.trim()
                    isOffline = false
                }

                var finalCoverType = existingCoverType
                var finalCoverPath = existingCoverPath
                if (importedCoverUri != null) {
                    val res = repository.importCoverImage(importedCoverUri)
                    res.onSuccess { path ->
                        finalCoverType = CoverSourceType.LOCAL_FILE
                        finalCoverPath = path
                    }.onFailure { err ->
                        _adminState.update {
                            it.copy(isWorking = false, statusMessage = "Cover import failed: ${err.message}")
                        }
                        return@launch
                    }
                }

                val entity = SongEntity(
                    id = existingId,
                    songNumber = songNumber.coerceAtLeast(1),
                    title = title.trim(),
                    bibleVerse = bibleVerse.trim(),
                    artistName = artistName.trim().ifBlank { "Emma Studio Ministry" },
                    choirName = choirName.trim().ifBlank { "South Sudan Adventist Choir" },
                    albumName = albumName.trim().ifBlank { "Ket Ku Diɛt Jöt" },
                    category = category,
                    language = language.ifBlank { "Dinka" },
                    lyrics = lyrics.trim(),
                    audioSourceType = finalAudioType,
                    audioPath = finalAudioPath,
                    coverSourceType = finalCoverType,
                    coverPath = finalCoverPath,
                    durationMs = finalDurationMs,
                    isFavorite = isFavorite,
                    isFeatured = isFeatured,
                    isPublished = isPublished,
                    playCount = playCount,
                    addedAt = System.currentTimeMillis(),
                    isDownloadedOffline = isOffline
                )
                repository.saveSong(entity)
                refreshAdminStats()
                _adminState.update {
                    it.copy(
                        isWorking = false,
                        statusMessage = if (existingId == 0L) "Published \"${entity.title}\" to library." else "Updated \"${entity.title}\"."
                    )
                }
                onComplete()
            } catch (e: Exception) {
                _adminState.update {
                    it.copy(isWorking = false, statusMessage = "Error saving song: ${e.message}")
                }
            }
        }
    }

    fun toggleFeatured(songId: Long) {
        viewModelScope.launch { repository.toggleFeatured(songId) }
    }

    fun togglePublished(songId: Long) {
        viewModelScope.launch { repository.togglePublished(songId) }
    }

    fun deleteSong(song: SongEntity) {
        viewModelScope.launch {
            repository.deleteSong(song)
            refreshAdminStats()
            _adminState.update { it.copy(statusMessage = "Removed \"${song.title}\".") }
        }
    }

    fun downloadSongForOffline(song: SongEntity) {
        viewModelScope.launch {
            _adminState.update { it.copy(isWorking = true, statusMessage = "Downloading ${song.title}...") }
            repository.downloadRemoteAudioForSong(song)
                .onSuccess {
                    refreshAdminStats()
                    _adminState.update {
                        it.copy(isWorking = false, statusMessage = "Saved \"${song.title}\" for offline listening.")
                    }
                }
                .onFailure { err ->
                    _adminState.update {
                        it.copy(isWorking = false, statusMessage = "Download failed: ${err.message}")
                    }
                }
        }
    }

    fun syncOnlineCatalog(manifestUrl: String) {
        if (manifestUrl.isBlank()) {
            _adminState.update { it.copy(statusMessage = "Enter a valid JSON catalog URL to sync.") }
            return
        }
        viewModelScope.launch {
            _adminState.update { it.copy(isWorking = true, statusMessage = "Syncing Emma Studio online library...") }
            repository.syncCatalogFromManifestUrl(manifestUrl.trim())
                .onSuccess { count ->
                    refreshAdminStats()
                    _adminState.update {
                        it.copy(isWorking = false, statusMessage = "Synced $count songs from online library.")
                    }
                }
                .onFailure { err ->
                    _adminState.update {
                        it.copy(isWorking = false, statusMessage = "Online sync failed: ${err.message}")
                    }
                }
        }
    }

    fun clearAdminStatus() {
        _adminState.update { it.copy(statusMessage = null) }
    }

    override fun onCleared() {
        musicController.release()
        super.onCleared()
    }
}
