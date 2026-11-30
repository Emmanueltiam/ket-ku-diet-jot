package com.example

import com.example.data.model.SeedSongDto
import com.example.data.model.SongCategory
import com.example.ui.components.formatDuration
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun seedJsonContainsAll179DinkaSongsAndDinkaUnicode() {
        val candidates = listOf(
            File("src/main/assets/songs_seed.json"),
            File("app/src/main/assets/songs_seed.json")
        )
        val seedFile = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate songs_seed.json from ${File(".").absolutePath}")

        val dtos = json.decodeFromString<List<SeedSongDto>>(seedFile.readText(Charsets.UTF_8))

        assertEquals(179, dtos.size)
        assertEquals((1..179).toList(), dtos.map { it.songNumber })
        assertTrue(dtos.all { it.title.isNotBlank() && it.lyrics.isNotBlank() && it.artistName.isNotBlank() })

        // Verify Dinka Unicode characters are preserved cleanly
        val combinedText = dtos.joinToString(" ") { "${it.title} ${it.lyrics}" }
        assertTrue(combinedText.contains('ɛ'))
        assertTrue(combinedText.contains('ɔ'))
        assertTrue(combinedText.contains('ŋ'))
        assertTrue(combinedText.contains('ɣ'))
    }

    @Test
    fun unifiedFolderAndWrittenDefaultsAreConfigured() {
        assertEquals("Ket Ku Diɛt Jöt", com.example.data.model.UNIFIED_SONG_FOLDER)
        val written = com.example.data.local.SongEntity(
            songNumber = 1,
            title = "Test",
            artistName = "Choir",
            choirName = "Jonglei",
            albumName = com.example.data.model.UNIFIED_SONG_FOLDER,
            category = com.example.data.model.UNIFIED_SONG_FOLDER,
            lyrics = "1. Aleluya"
        )
        assertEquals(com.example.data.model.AudioSourceType.NONE, written.audioSourceType)
        assertEquals(false, written.hasAudio)
        assertEquals("0:05", formatDuration(5_000L))
    }

    @Test
    fun offlineAssetsAndFontsAreBundledLocally() {
        val baseDir = if (File("src/main").exists()) File("src/main") else File("app/src/main")
        assertTrue(File(baseDir, "assets/songs_seed.json").exists())
        assertTrue(File(baseDir, "res/drawable/bg_ket_ku_diet_jot.jpg").exists())
        assertTrue(File(baseDir, "res/font/noto_sans.ttf").exists())
        assertTrue(File(baseDir, "res/font/noto_serif.ttf").exists())
    }

    @Test
    fun downloadLinkNormalizationAndValidationWorks() {
        val normalized = com.example.data.storage.AppShareHelper.normalizeDownloadLink("drive.google.com/file/d/abc/view")
        assertEquals("https://drive.google.com/file/d/abc/view", normalized)
        assertTrue(com.example.data.storage.AppShareHelper.isValidWebUrl(normalized))
        assertTrue(!com.example.data.storage.AppShareHelper.isValidWebUrl("not a url"))
        val msg = com.example.data.storage.AppShareHelper.buildDownloadShareText(normalized)
        assertTrue(msg.contains("Ket Ku Diɛt Jöt"))
        assertTrue(msg.contains(normalized))
    }
}
