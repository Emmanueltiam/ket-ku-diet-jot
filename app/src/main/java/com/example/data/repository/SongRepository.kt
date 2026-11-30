package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import com.example.data.local.KetDatabase
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.PlaylistWithCount
import com.example.data.local.RecentPlayEntity
import com.example.data.local.SeedLoader
import com.example.data.local.SongEntity
import com.example.data.model.AudioSourceType
import com.example.data.model.CoverSourceType
import com.example.data.model.RemoteCatalogItem
import com.example.data.model.StorageStats
import com.example.data.storage.ImportedAudioResult
import com.example.data.storage.OfflineMediaStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class SongRepository(private val context: Context) {
    private val db = KetDatabase.getInstance(context)
    private val songDao = db.songDao()
    private val playlistDao = db.playlistDao()
    val mediaStorage = OfflineMediaStorage(context)

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    val publishedSongs: Flow<List<SongEntity>> = songDao.observePublishedSongs()
    val allSongsAdmin: Flow<List<SongEntity>> = songDao.observeAllSongsAdmin()
    val favoriteSongs: Flow<List<SongEntity>> = songDao.observeFavoriteSongs()
    val featuredSongs: Flow<List<SongEntity>> = songDao.observeFeaturedSongs()
    val recentlyAddedSongs: Flow<List<SongEntity>> = songDao.observeRecentlyAddedSongs()
    val popularSongs: Flow<List<SongEntity>> = songDao.observePopularSongs()
    val recentlyPlayedSongs: Flow<List<SongEntity>> = playlistDao.observeRecentlyPlayedSongs()
    val playlists: Flow<List<PlaylistWithCount>> = playlistDao.observePlaylistsWithCount()

    suspend fun initializeLibrary() {
        SeedLoader.ensureSeeded(context, db)
    }

    fun observePlaylistSongs(playlistId: Long): Flow<List<SongEntity>> =
        playlistDao.observeSongsInPlaylist(playlistId)

    suspend fun getSongById(songId: Long): SongEntity? = songDao.getSongById(songId)

    suspend fun getNextSongNumber(): Int = songDao.getMaxSongNumber() + 1

    suspend fun toggleFavorite(songId: Long) {
        songDao.toggleFavorite(songId)
    }

    suspend fun toggleFeatured(songId: Long) {
        songDao.toggleFeatured(songId)
    }

    suspend fun togglePublished(songId: Long) {
        songDao.togglePublished(songId)
    }

    suspend fun recordSongPlayed(songId: Long) {
        songDao.incrementPlayCount(songId)
        playlistDao.upsertRecentPlay(RecentPlayEntity(songId = songId, playedAt = System.currentTimeMillis()))
    }

    suspend fun saveSong(song: SongEntity): Long {
        return if (song.id == 0L) {
            songDao.insertSong(song)
        } else {
            songDao.updateSong(song)
            song.id
        }
    }

    suspend fun deleteSong(song: SongEntity) {
        if (song.audioSourceType == AudioSourceType.LOCAL_FILE) {
            mediaStorage.deleteLocalFileIfOwned(song.audioPath)
        }
        if (song.coverSourceType == CoverSourceType.LOCAL_FILE) {
            mediaStorage.deleteLocalFileIfOwned(song.coverPath)
        }
        songDao.deleteSongById(song.id)
    }

    suspend fun importAudioFile(uri: Uri): Result<ImportedAudioResult> =
        mediaStorage.importAudioFromUri(uri)

    suspend fun importCoverImage(uri: Uri): Result<String> =
        mediaStorage.importCoverFromUri(uri)

    suspend fun downloadRemoteAudioForSong(song: SongEntity): Result<Unit> {
        if (song.audioSourceType != AudioSourceType.REMOTE_URL) {
            return Result.success(Unit)
        }
        if (!isOnline()) {
            return Result.failure(IllegalStateException("No internet connection. Connect online to download this audio file."))
        }
        return mediaStorage.downloadRemoteAudio(song.audioPath, song.songNumber).map { imported ->
            songDao.updateAudioSource(
                songId = song.id,
                sourceType = AudioSourceType.LOCAL_FILE,
                audioPath = imported.localPath,
                downloaded = true,
                durationMs = imported.durationMs
            )
        }
    }

    suspend fun createPlaylist(name: String, description: String): Long {
        return playlistDao.insertPlaylist(
            PlaylistEntity(name = name.trim(), description = description.trim())
        )
    }

    suspend fun renamePlaylist(playlistId: Long, name: String, description: String) {
        playlistDao.updatePlaylist(playlistId, name.trim(), description.trim())
    }

    suspend fun deletePlaylist(playlistId: Long) {
        playlistDao.deletePlaylistById(playlistId)
    }

    suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
        val pos = playlistDao.getNextPosition(playlistId)
        playlistDao.addSongToPlaylist(
            PlaylistSongCrossRef(
                playlistId = playlistId,
                songId = songId,
                position = pos
            )
        )
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        playlistDao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun clearRecentHistory() {
        playlistDao.clearRecentPlays()
    }

    suspend fun getStorageStats(): StorageStats = mediaStorage.getStorageStats()

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observeOnlineStatus(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        trySend(isOnline())
        if (cm == null) {
            close()
            return@callbackFlow
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(isOnline())
            }

            override fun onLost(network: Network) {
                trySend(isOnline())
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }
        val registered = runCatching { cm.registerDefaultNetworkCallback(callback) }.isSuccess
        awaitClose {
            if (registered) {
                runCatching { cm.unregisterNetworkCallback(callback) }
            }
        }
    }.distinctUntilChanged()

    suspend fun syncCatalogFromManifestUrl(manifestUrl: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            if (!isOnline()) {
                error("No internet connection. Your local song library remains 100% available offline.")
            }
            val req = Request.Builder().url(manifestUrl).build()
            val bodyStr = okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Catalog sync failed: HTTP ${resp.code}")
                resp.body?.string() ?: error("Empty catalog response")
            }
            val remoteSongs = json.decodeFromString<List<RemoteCatalogItem>>(bodyStr)
            var addedCount = 0
            remoteSongs.forEach { item ->
                val newSong = SongEntity(
                    songNumber = item.songNumber,
                    title = item.title,
                    bibleVerse = item.bibleVerse,
                    artistName = item.artistName,
                    choirName = item.choirName,
                    albumName = "Emma Studio Online Library",
                    category = item.category,
                    language = item.language,
                    lyrics = item.lyrics,
                    audioSourceType = AudioSourceType.REMOTE_URL,
                    audioPath = item.audioUrl,
                    coverSourceType = CoverSourceType.BUNDLED_DRAWABLE,
                    coverPath = "2",
                    isPublished = true,
                    isDownloadedOffline = false
                )
                songDao.insertSong(newSong)
                addedCount++
            }
            addedCount
        }
    }
}
