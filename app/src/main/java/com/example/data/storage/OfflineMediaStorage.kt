package com.example.data.storage

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import com.example.data.local.SongEntity
import com.example.data.model.AudioSourceType
import com.example.data.model.StorageStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ImportedAudioResult(
    val localPath: String,
    val durationMs: Long
)

class OfflineMediaStorage(private val context: Context) {

    private val audioDir: File by lazy {
        File(context.filesDir, "audio").apply { mkdirs() }
    }

    private val coverDir: File by lazy {
        File(context.filesDir, "covers").apply { mkdirs() }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    fun resolveAudioUri(song: SongEntity): Uri? {
        return when (song.audioSourceType) {
            AudioSourceType.LOCAL_FILE -> {
                val file = File(song.audioPath)
                if (file.exists()) Uri.fromFile(file) else null
            }
            AudioSourceType.REMOTE_URL -> song.audioPath.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
            else -> null
        }
    }

    suspend fun importAudioFromUri(uri: Uri): Result<ImportedAudioResult> = withContext(Dispatchers.IO) {
        runCatching {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val ext = when {
                mime.contains("mpeg") || mime.contains("mp3") -> "mp3"
                mime.contains("wav") -> "wav"
                mime.contains("mp4") || mime.contains("m4a") || mime.contains("aac") -> "m4a"
                mime.contains("ogg") -> "ogg"
                else -> "mp3"
            }
            val destFile = File(audioDir, "song_${UUID.randomUUID()}.$ext")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected audio file")

            val durationMs = extractAudioDurationMs(destFile.absolutePath) ?: 180_000L
            ImportedAudioResult(destFile.absolutePath, durationMs)
        }
    }

    suspend fun importCoverFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val destFile = File(coverDir, "cover_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected cover image")
            destFile.absolutePath
        }
    }

    suspend fun downloadRemoteAudio(url: String, songNumber: Int): Result<ImportedAudioResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request = Request.Builder().url(url).build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Download failed with HTTP ${response.code}")
                    }
                    val body = response.body ?: error("Empty download response")
                    val ext = when {
                        url.endsWith(".wav", ignoreCase = true) -> "wav"
                        url.endsWith(".m4a", ignoreCase = true) -> "m4a"
                        else -> "mp3"
                    }
                    val destFile = File(audioDir, "remote_${songNumber}_${System.currentTimeMillis()}.$ext")
                    body.byteStream().use { input ->
                        FileOutputStream(destFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                    val durationMs = extractAudioDurationMs(destFile.absolutePath) ?: 210_000L
                    ImportedAudioResult(destFile.absolutePath, durationMs)
                }
            }
        }

    fun deleteLocalFileIfOwned(path: String) {
        if (path.startsWith(context.filesDir.absolutePath)) {
            runCatching { File(path).delete() }
        }
    }

    suspend fun getStorageStats(): StorageStats = withContext(Dispatchers.IO) {
        val audioFiles = audioDir.listFiles()?.toList().orEmpty()
        val coverFiles = coverDir.listFiles()?.toList().orEmpty()
        val totalBytes = audioFiles.sumOf { it.length() } + coverFiles.sumOf { it.length() }
        StorageStats(
            importedAudioFiles = audioFiles.size,
            importedCoverFiles = coverFiles.size,
            totalBytesUsed = totalBytes
        )
    }

    private fun extractAudioDurationMs(path: String): Long? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}
