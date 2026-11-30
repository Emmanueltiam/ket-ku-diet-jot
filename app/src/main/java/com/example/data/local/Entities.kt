package com.example.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.AudioSourceType
import com.example.data.model.CoverSourceType

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val songNumber: Int,
    val title: String,
    val bibleVerse: String = "",
    val artistName: String,
    val choirName: String,
    val albumName: String,
    val category: String,
    val language: String = "Dinka",
    val lyrics: String = "",
    val audioSourceType: String = AudioSourceType.NONE,
    val audioPath: String = "",
    val coverSourceType: String = CoverSourceType.BUNDLED_DRAWABLE,
    val coverPath: String = "1",
    val durationMs: Long = 0L,
    val isFavorite: Boolean = false,
    val isFeatured: Boolean = false,
    val isPublished: Boolean = true,
    val playCount: Int = 0,
    val addedAt: Long = System.currentTimeMillis(),
    val isDownloadedOffline: Boolean = true
) {
    val hasAudio: Boolean
        get() = audioSourceType != AudioSourceType.NONE && audioPath.isNotBlank()
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("songId")]
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long,
    val position: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "recent_plays",
    foreignKeys = [
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("songId")]
)
data class RecentPlayEntity(
    @PrimaryKey
    val songId: Long,
    val playedAt: Long = System.currentTimeMillis()
)

data class PlaylistWithCount(
    @Embedded val playlist: PlaylistEntity,
    val songCount: Int
)
