package com.example.data.storage

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object AppShareHelper {

    fun normalizeDownloadLink(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun isValidWebUrl(url: String): Boolean {
        if (url.isBlank()) return false
        val parsed = runCatching { java.net.URI(url.trim()) }.getOrNull() ?: return false
        val scheme = parsed.scheme?.lowercase() ?: return false
        return (scheme == "https" || scheme == "http") && !parsed.host.isNullOrBlank()
    }

    fun buildDownloadShareText(downloadLink: String): String {
        return buildString {
            append("Ket Ku Diɛt Jöt – SDA Gospel Songs (By Emma Studio)\n")
            append("179 written Dinka Seventh-day Adventist gospel songs that work 100% offline.\n\n")
            if (downloadLink.isNotBlank()) {
                append("Download APK:\n")
                append(downloadLink)
            }
        }
    }

    fun copyDownloadLink(context: Context, link: String): Boolean {
        if (link.isBlank()) return false
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return false
        clipboard.setPrimaryClip(ClipData.newPlainText("Ket Ku Diɛt Jöt Download Link", link))
        return true
    }

    fun shareDownloadLink(context: Context, link: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Download Ket Ku Diɛt Jöt – SDA Gospel Songs")
            putExtra(Intent.EXTRA_TEXT, buildDownloadShareText(link))
        }
        context.startActivity(Intent.createChooser(intent, "Share App Download Link"))
    }

    fun openDownloadLinkInBrowser(context: Context, link: String): Boolean {
        if (!isValidWebUrl(link)) return false
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
        context.startActivity(intent)
        return true
    }

    suspend fun prepareShareableApkUri(context: Context): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val sourcePath = context.applicationInfo.sourceDir
                ?: error("App package file unavailable")
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists()) error("Installed APK file not found")

            val shareDir = File(context.cacheDir, "shared_apk").apply { mkdirs() }
            val destApk = File(shareDir, "Ket_Ku_Diet_Jot.apk")
            sourceFile.inputStream().use { input ->
                destApk.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destApk
            )
        }
    }

    fun shareApkUri(context: Context, apkUri: Uri) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, apkUri)
            putExtra(Intent.EXTRA_SUBJECT, "Ket Ku Diɛt Jöt – SDA Gospel Songs (APK)")
            putExtra(
                Intent.EXTRA_TEXT,
                "Install Ket Ku Diɛt Jöt – SDA Gospel Songs (offline Dinka gospel hymnbook by Emma Studio)."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Send App Installer (APK)"))
    }
}
