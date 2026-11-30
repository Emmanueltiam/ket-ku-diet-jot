package com.example.data.local

import android.content.Context
import com.example.data.model.AudioSourceType
import com.example.data.model.CoverSourceType
import com.example.data.model.SeedSongDto
import com.example.data.model.UNIFIED_SONG_FOLDER
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

object SeedLoader {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ensureSeeded(context: Context, db: KetDatabase) = withContext(Dispatchers.IO) {
        val songDao = db.songDao()
        if (songDao.getSongCount() > 0) return@withContext

        val rawJson = context.assets.open("songs_seed.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }

        val dtos = json.decodeFromString<List<SeedSongDto>>(rawJson)
        val baseTime = System.currentTimeMillis() - (dtos.size * 60_000L)

        val entities = dtos.mapIndexed { idx, dto ->
            SongEntity(
                songNumber = dto.songNumber,
                title = dto.title,
                bibleVerse = dto.bibleVerse,
                artistName = dto.artistName,
                choirName = dto.choirName,
                albumName = UNIFIED_SONG_FOLDER,
                category = UNIFIED_SONG_FOLDER,
                language = dto.language,
                lyrics = dto.lyrics,
                audioSourceType = AudioSourceType.NONE,
                audioPath = "",
                coverSourceType = CoverSourceType.BUNDLED_DRAWABLE,
                coverPath = "1",
                durationMs = 0L,
                isFavorite = dto.songNumber in setOf(1, 6, 14, 78, 91),
                isFeatured = dto.isFeatured,
                isPublished = true,
                playCount = dto.playCount,
                addedAt = baseTime + (idx * 60_000L),
                isDownloadedOffline = true
            )
        }
        val insertedIds = songDao.insertSongs(entities)

        // Place all 179 songs together under one unified songbook folder
        val playlistDao = db.playlistDao()
        val mainFolderId = playlistDao.insertPlaylist(
            PlaylistEntity(
                name = UNIFIED_SONG_FOLDER,
                description = "All 179 Dinka Seventh-day Adventist Gospel Songs in written form."
            )
        )
        insertedIds.forEachIndexed { idx, songId ->
            playlistDao.addSongToPlaylist(
                PlaylistSongCrossRef(
                    playlistId = mainFolderId,
                    songId = songId,
                    position = idx
                )
            )
        }
    }
}
