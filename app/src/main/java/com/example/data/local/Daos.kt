package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT COUNT(*) FROM songs")
    suspend fun getSongCount(): Int

    @Query("SELECT COALESCE(MAX(songNumber), 0) FROM songs")
    suspend fun getMaxSongNumber(): Int

    @Query("SELECT * FROM songs WHERE isPublished = 1 ORDER BY songNumber ASC, id ASC")
    fun observePublishedSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY songNumber ASC, id ASC")
    fun observeAllSongsAdmin(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE isPublished = 1 AND isFavorite = 1 ORDER BY songNumber ASC")
    fun observeFavoriteSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE isPublished = 1 AND isFeatured = 1 ORDER BY songNumber ASC")
    fun observeFeaturedSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE isPublished = 1 ORDER BY addedAt DESC, id DESC LIMIT 20")
    fun observeRecentlyAddedSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE isPublished = 1 ORDER BY playCount DESC, songNumber ASC LIMIT 20")
    fun observePopularSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs WHERE id = :songId LIMIT 1")
    suspend fun getSongById(songId: Long): SongEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<SongEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSong(song: SongEntity): Long

    @Update
    suspend fun updateSong(song: SongEntity)

    @Query("DELETE FROM songs WHERE id = :songId")
    suspend fun deleteSongById(songId: Long)

    @Query("UPDATE songs SET isFavorite = NOT isFavorite WHERE id = :songId")
    suspend fun toggleFavorite(songId: Long)

    @Query("UPDATE songs SET isFeatured = NOT isFeatured WHERE id = :songId")
    suspend fun toggleFeatured(songId: Long)

    @Query("UPDATE songs SET isPublished = NOT isPublished WHERE id = :songId")
    suspend fun togglePublished(songId: Long)

    @Query("UPDATE songs SET playCount = playCount + 1 WHERE id = :songId")
    suspend fun incrementPlayCount(songId: Long)

    @Query("UPDATE songs SET audioSourceType = :sourceType, audioPath = :audioPath, isDownloadedOffline = :downloaded, durationMs = :durationMs WHERE id = :songId")
    suspend fun updateAudioSource(
        songId: Long,
        sourceType: String,
        audioPath: String,
        downloaded: Boolean,
        durationMs: Long
    )
}

@Dao
interface PlaylistDao {
    @Query(
        """
        SELECT p.*, COUNT(ps.songId) AS songCount
        FROM playlists p
        LEFT JOIN playlist_songs ps ON p.id = ps.playlistId
        GROUP BY p.id
        ORDER BY p.createdAt DESC
        """
    )
    fun observePlaylistsWithCount(): Flow<List<PlaylistWithCount>>

    @Query(
        """
        SELECT s.* FROM songs s
        INNER JOIN playlist_songs ps ON s.id = ps.songId
        WHERE ps.playlistId = :playlistId
        ORDER BY ps.position ASC, ps.addedAt ASC
        """
    )
    fun observeSongsInPlaylist(playlistId: Long): Flow<List<SongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("UPDATE playlists SET name = :name, description = :description WHERE id = :playlistId")
    suspend fun updatePlaylist(playlistId: Long, name: String, description: String)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    @Query("SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun getNextPosition(playlistId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecentPlay(recentPlay: RecentPlayEntity)

    @Query(
        """
        SELECT s.* FROM songs s
        INNER JOIN recent_plays rp ON s.id = rp.songId
        WHERE s.isPublished = 1
        ORDER BY rp.playedAt DESC
        LIMIT 30
        """
    )
    fun observeRecentlyPlayedSongs(): Flow<List<SongEntity>>

    @Query("DELETE FROM recent_plays")
    suspend fun clearRecentPlays()
}
