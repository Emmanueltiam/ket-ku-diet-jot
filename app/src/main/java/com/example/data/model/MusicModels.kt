package com.example.data.model

import kotlinx.serialization.Serializable

const val UNIFIED_SONG_FOLDER = "Ket Ku Diɛt Jöt"

enum class SongCategory(val displayName: String, val shortName: String) {
    DINKA_SDA_GOSPEL(UNIFIED_SONG_FOLDER, "All Songs"),
    SOUTH_SUDANESE_CHOIRS("South Sudanese Adventist Choirs", "SS Choirs"),
    SOLO_GOSPEL("Solo Gospel Songs", "Solo"),
    CHURCH_CHOIR("Church Choir Songs", "Church Choir"),
    YOUTH_GOSPEL("Youth Gospel Songs", "Youth"),
    WORSHIP_PRAISE("Worship and Praise", "Worship"),
    SPECIAL_MUSIC("Special Music", "Special"),
    TRADITIONAL_HYMNS("Traditional Dinka Hymns", "Traditional");

    companion object {
        val allDisplayNames: List<String> = entries.map { it.displayName }

        fun fromDisplayName(name: String): SongCategory =
            entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: DINKA_SDA_GOSPEL
    }
}

object AudioSourceType {
    const val NONE = "NONE"
    const val BUNDLED_RAW = "BUNDLED_RAW"
    const val LOCAL_FILE = "LOCAL_FILE"
    const val REMOTE_URL = "REMOTE_URL"
}

object CoverSourceType {
    const val BUNDLED_DRAWABLE = "BUNDLED_DRAWABLE"
    const val LOCAL_FILE = "LOCAL_FILE"
}

enum class RepeatModeOption {
    OFF,
    ALL,
    ONE
}

enum class SortOption(val label: String) {
    NUMBER("Number (1–179)"),
    ALPHABETICAL("A–Z (Dinka)"),
    POPULAR("Most Played"),
    RECENT("Recently Added")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Daylight"),
    DARK("Night")
}

@Serializable
data class SeedSongDto(
    val songNumber: Int,
    val title: String,
    val bibleVerse: String = "",
    val artistName: String,
    val choirName: String,
    val albumName: String,
    val category: String,
    val language: String = "Dinka",
    val lyrics: String,
    val audioTrackIndex: Int = 1,
    val coverIndex: Int = 1,
    val durationMs: Long = 210_000L,
    val isFeatured: Boolean = false,
    val playCount: Int = 0
)

data class ChoirProfile(
    val name: String,
    val songCount: Int,
    val leadArtists: List<String>,
    val primaryCategory: String
)

data class StorageStats(
    val importedAudioFiles: Int,
    val importedCoverFiles: Int,
    val totalBytesUsed: Long
)

data class RemoteCatalogItem(
    val id: String,
    val songNumber: Int,
    val title: String,
    val artistName: String,
    val choirName: String,
    val category: String,
    val bibleVerse: String,
    val lyrics: String,
    val audioUrl: String,
    val language: String = "Dinka"
)
