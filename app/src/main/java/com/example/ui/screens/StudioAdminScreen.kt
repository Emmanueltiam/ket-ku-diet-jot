package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.AudioSourceType
import com.example.data.model.ChoirProfile
import com.example.data.model.CoverSourceType
import com.example.data.model.SongCategory
import com.example.data.model.ThemeMode
import com.example.data.model.UNIFIED_SONG_FOLDER
import com.example.ui.AdminDashboardState
import com.example.ui.components.SouthSudanFlag
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SacredGold
import kotlinx.coroutines.launch

@Composable
fun StudioAdminScreen(
    allSongsAdmin: List<SongEntity>,
    choirProfiles: List<ChoirProfile>,
    adminState: AdminDashboardState,
    currentThemeMode: ThemeMode,
    selectedLanguage: String,
    radioStreamUrl: String,
    savedDownloadLink: String = "",
    onSetThemeMode: (ThemeMode) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSaveDownloadLink: (String) -> Boolean = { true },
    onShareDownloadLink: (String) -> Unit = {},
    onCopyDownloadLink: (String) -> Unit = {},
    onShareOfflineApk: () -> Unit = {},
    onGetNextSongNumber: suspend () -> Int,
    onSaveSong: (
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
    ) -> Unit,
    onToggleFeatured: (Long) -> Unit,
    onTogglePublished: (Long) -> Unit,
    onDeleteSong: (SongEntity) -> Unit,
    onDownloadOffline: (SongEntity) -> Unit,
    onSyncOnlineCatalog: (String) -> Unit,
    onStartRadio: (String, String) -> Unit,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onFilterByCategoryAndOpenLibrary: (String) -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var editingSong by remember { mutableStateOf<SongEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }
    var showSyncDialog by remember { mutableStateOf(false) }
    var adminSearch by remember { mutableStateOf("") }
    var verseSearch by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("studio_admin_screen")
    ) {
        Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f), tonalElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Emma Studio", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Catalog Admin • Choirs • Ministry Hub",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SouthSudanFlag(modifier = Modifier.size(width = 34.dp, height = 21.dp))
                }

                val sections = listOf("Admin Studio", "Choirs & Bible", "Ministry & App")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    sections.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedSection == idx,
                            onClick = { selectedSection = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = sections.size)
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        if (adminState.isWorking) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = GoldBright
            )
        }

        adminState.statusMessage?.let { msg ->
            Surface(
                color = RoyalBlue,
                contentColor = androidx.compose.ui.graphics.Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismissStatus) {
                        Text("OK", color = GoldBright)
                    }
                }
            }
        }

        when (selectedSection) {
            // TAB 0: EMMA STUDIO ADMIN DASHBOARD
            0 -> {
                val filteredAdmin = remember(allSongsAdmin, adminSearch) {
                    val q = adminSearch.trim().lowercase()
                    if (q.isEmpty()) allSongsAdmin
                    else allSongsAdmin.filter {
                        it.title.lowercase().contains(q) ||
                            it.artistName.lowercase().contains(q) ||
                            it.songNumber.toString() == q
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // KPI Metrics Row
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AdminStatCard(
                                title = "Total Songs",
                                value = "${allSongsAdmin.size}",
                                subtitle = "${allSongsAdmin.count { it.isPublished }} published",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Featured",
                                value = "${allSongsAdmin.count { it.isFeatured }}",
                                subtitle = "Home carousel",
                                modifier = Modifier.weight(1f)
                            )
                            AdminStatCard(
                                title = "Storage",
                                value = formatBytes(adminState.storageStats.totalBytesUsed),
                                subtitle = "${adminState.storageStats.importedAudioFiles} added audio",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Primary Admin Action Buttons
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        val nextNum = onGetNextSongNumber()
                                        editingSong = SongEntity(
                                            songNumber = nextNum,
                                            title = "",
                                            artistName = "",
                                            choirName = "Lecku Nhialic Choir",
                                            albumName = UNIFIED_SONG_FOLDER,
                                            category = UNIFIED_SONG_FOLDER,
                                            language = "Dinka"
                                        )
                                        showEditorDialog = true
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_add_song_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = GoldBright)
                            ) {
                                Icon(Icons.Rounded.Add, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Gospel Song")
                            }

                            OutlinedButton(
                                onClick = { showSyncDialog = true },
                                enabled = adminState.isOnline,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("admin_sync_btn")
                            ) {
                                Icon(Icons.Rounded.CloudSync, null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (adminState.isOnline) "Online Sync" else "Offline Mode")
                            }
                        }
                    }

                    // Admin Search
                    item {
                        OutlinedTextField(
                            value = adminSearch,
                            onValueChange = { adminSearch = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Manage songs by # or title…") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    items(filteredAdmin, key = { it.id }) { song ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "#${song.songNumber} • ${song.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${song.artistName} • ${song.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (song.audioSourceType == AudioSourceType.LOCAL_FILE) {
                                            "Custom Audio + Written • ${if (song.isPublished) "Published" else "Draft"}"
                                        } else if (song.audioSourceType == AudioSourceType.REMOTE_URL) {
                                            "Remote Audio • ${if (song.isDownloadedOffline) "Offline Saved" else "Stream/Download"}"
                                        } else {
                                            "Written Song (Lyrics & Scripture) • ${if (song.isPublished) "Published" else "Draft"}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                IconButton(onClick = { onToggleFeatured(song.id) }) {
                                    Icon(
                                        imageVector = if (song.isFeatured) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "Toggle featured",
                                        tint = if (song.isFeatured) SacredGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onTogglePublished(song.id) }) {
                                    Icon(
                                        imageVector = if (song.isPublished) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = "Toggle publish"
                                    )
                                }
                                if (song.audioSourceType == AudioSourceType.REMOTE_URL && !song.isDownloadedOffline) {
                                    IconButton(onClick = { onDownloadOffline(song) }) {
                                        Icon(Icons.Rounded.CloudDownload, contentDescription = "Download offline")
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        editingSong = song
                                        showEditorDialog = true
                                    }
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit song")
                                }
                                IconButton(onClick = { onDeleteSong(song) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete song",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }

            // TAB 1: SOUTH SUDANESE ADVENTIST CHOIRS & DINKA BIBLE CONCORDANCE
            1 -> {
                val verseMatches = remember(allSongsAdmin, verseSearch) {
                    val q = verseSearch.trim().lowercase()
                    allSongsAdmin.filter {
                        it.isPublished && it.bibleVerse.isNotBlank() &&
                            (q.isEmpty() || it.bibleVerse.lowercase().contains(q) || it.title.lowercase().contains(q))
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Groups, null, tint = GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Text("Adventist Choir Profiles", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                    }

                    items(choirProfiles, key = { it.name }) { profile ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onFilterByCategoryAndOpenLibrary(profile.primaryCategory) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        profile.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(color = RoyalBlue, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "${profile.songCount} songs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "Composers & Leaders: ${profile.leadArtists.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoStories, null, tint = GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Text("Dinka Bible & Hymn Concordance", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = verseSearch,
                            onValueChange = { verseSearch = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Search scripture book (e.g., Jɔn, Mathäyo, Pilipoi)…") },
                            leadingIcon = { Icon(Icons.Rounded.Search, null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    items(verseMatches.take(25), key = { "verse_${it.id}" }) { song ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlaySong(song, verseMatches) },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "#${song.songNumber}. ${song.title}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = song.bibleVerse,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }

            // TAB 2: MINISTRY SETTINGS, LANGUAGES, ONLINE RADIO & ROADMAP
            else -> {
                var customRadioUrl by remember(radioStreamUrl) { mutableStateOf(radioStreamUrl) }
                var downloadLinkDraft by remember(savedDownloadLink) { mutableStateOf(savedDownloadLink) }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
                            border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Share, null, tint = RoyalBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Easy Download & App Sharing", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "Save your free APK download link (Google Drive, GitHub Releases, or church website) so members can copy or share it in one tap—or send the app installer directly offline.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = downloadLinkDraft,
                                    onValueChange = { downloadLinkDraft = it },
                                    label = { Text("App Download Link (URL)") },
                                    placeholder = { Text("https://drive.google.com/...") },
                                    leadingIcon = { Icon(Icons.Rounded.Link, null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_download_link_input")
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onSaveDownloadLink(downloadLinkDraft) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = GoldBright)
                                    ) {
                                        Text("Save Link")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            if (downloadLinkDraft.isNotBlank() && onSaveDownloadLink(downloadLinkDraft)) {
                                                onCopyDownloadLink(downloadLinkDraft.trim())
                                            }
                                        },
                                        enabled = downloadLinkDraft.isNotBlank()
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Copy")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            if (downloadLinkDraft.isNotBlank() && onSaveDownloadLink(downloadLinkDraft)) {
                                                onShareDownloadLink(downloadLinkDraft.trim())
                                            }
                                        },
                                        enabled = downloadLinkDraft.isNotBlank()
                                    ) {
                                        Icon(Icons.Rounded.Share, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Share")
                                    }
                                }
                                OutlinedButton(
                                    onClick = onShareOfflineApk,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_share_apk_btn")
                                ) {
                                    Icon(Icons.Rounded.InstallMobile, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Send App Installer (APK • No Internet Needed)")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Appearance Theme", style = MaterialTheme.typography.titleMedium)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ThemeMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = currentThemeMode == mode,
                                            onClick = { onSetThemeMode(mode) },
                                            label = { Text(mode.label) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Language, null, tint = RoyalBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Text("South Sudan Song Languages", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "Filter songs by language. Admin Studio can publish new English, Nuer, Bari, or Zande gospel tracks anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val langs = listOf("All Languages", "Dinka", "English", "Nuer", "Bari")
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    langs.take(3).forEach { lang ->
                                        FilterChip(
                                            selected = selectedLanguage == lang,
                                            onClick = { onSelectLanguage(lang) },
                                            label = { Text(lang) }
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    langs.drop(3).forEach { lang ->
                                        FilterChip(
                                            selected = selectedLanguage == lang,
                                            onClick = { onSelectLanguage(lang) },
                                            label = { Text(lang) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Radio, null, tint = RoyalBlue)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Online Gospel Radio Stream", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = if (adminState.isOnline) {
                                        "Internet detected. Stream live Adventist & Christian radio or return to offline songs anytime."
                                    } else {
                                        "Offline mode active — no internet needed. All 179 Dinka songs, search, favourites, and playlists work completely offline."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = customRadioUrl,
                                    onValueChange = { customRadioUrl = it },
                                    label = { Text("Stream URL (MP3/AAC)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        if (customRadioUrl.isNotBlank() && adminState.isOnline) {
                                            onStartRadio(customRadioUrl.trim(), "Emma Studio Gospel Radio")
                                        }
                                    },
                                    enabled = adminState.isOnline,
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = GoldBright)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (adminState.isOnline) "Listen Live Radio" else "Radio Requires Internet")
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = NavyDeep),
                            border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Public, null, tint = GoldBright)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "Ket Ku Diɛt Jöt • Emma Studio",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = androidx.compose.ui.graphics.Color.White
                                    )
                                }
                                Text(
                                    "Dedicated to Seventh-day Adventist Church members, choirs, and Dinka-speaking believers across South Sudan and the diaspora. Architected for Dinka Bible integration, multi-language hymnbooks, choir video releases, and offline ministry distribution.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }
        }
    }

    if (showEditorDialog && editingSong != null) {
        AdminSongEditorDialog(
            initialSong = editingSong!!,
            onDismiss = {
                showEditorDialog = false
                editingSong = null
            },
            onSave = { songNumber, title, bibleVerse, artistName, choirName, albumName, category, language, lyrics, audioUri, coverUri, remoteUrl, isFeatured, isPublished ->
                val base = editingSong!!
                onSaveSong(
                    base.id,
                    songNumber,
                    title,
                    bibleVerse,
                    artistName,
                    choirName,
                    albumName,
                    category,
                    language,
                    lyrics,
                    audioUri,
                    coverUri,
                    base.audioSourceType,
                    base.audioPath,
                    base.coverSourceType,
                    base.coverPath,
                    base.durationMs,
                    remoteUrl,
                    isFeatured,
                    isPublished,
                    base.isFavorite,
                    base.playCount
                ) {
                    showEditorDialog = false
                    editingSong = null
                }
            }
        )
    }

    if (showSyncDialog) {
        var manifestUrl by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSyncDialog = false },
            title = { Text("Sync Online Song Library") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter the Emma Studio JSON catalog endpoint URL to fetch new gospel songs when internet is available. Users can then download tracks for offline playback.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = manifestUrl,
                        onValueChange = { manifestUrl = it },
                        label = { Text("Catalog JSON URL") },
                        placeholder = { Text("https://example.org/ket-catalog.json") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSyncOnlineCatalog(manifestUrl)
                        showSyncDialog = false
                    }
                ) {
                    Text("Sync Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSyncDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminSongEditorDialog(
    initialSong: SongEntity,
    onDismiss: () -> Unit,
    onSave: (
        songNumber: Int,
        title: String,
        bibleVerse: String,
        artistName: String,
        choirName: String,
        albumName: String,
        category: String,
        language: String,
        lyrics: String,
        audioUri: Uri?,
        coverUri: Uri?,
        remoteUrl: String,
        isFeatured: Boolean,
        isPublished: Boolean
    ) -> Unit
) {
    var songNumberText by remember { mutableStateOf(initialSong.songNumber.toString()) }
    var title by remember { mutableStateOf(initialSong.title) }
    var bibleVerse by remember { mutableStateOf(initialSong.bibleVerse) }
    var artistName by remember { mutableStateOf(initialSong.artistName) }
    var choirName by remember { mutableStateOf(initialSong.choirName) }
    var albumName by remember { mutableStateOf(initialSong.albumName) }
    var category by remember { mutableStateOf(initialSong.category) }
    var language by remember { mutableStateOf(initialSong.language) }
    var lyrics by remember { mutableStateOf(initialSong.lyrics) }
    var remoteUrl by remember {
        mutableStateOf(if (initialSong.audioSourceType == AudioSourceType.REMOTE_URL) initialSong.audioPath else "")
    }
    var isFeatured by remember { mutableStateOf(initialSong.isFeatured) }
    var isPublished by remember { mutableStateOf(initialSong.isPublished) }
    var pickedAudioUri by remember { mutableStateOf<Uri?>(null) }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var categoryExpanded by remember { mutableStateOf(false) }

    // Zero-permission Photo Picker for album cover
    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pickedCoverUri = uri
    }

    // Zero-permission SAF OpenDocument for MP3/audio file
    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) pickedAudioUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialSong.id == 0L) "Add New Gospel Song" else "Edit Gospel Song")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = songNumberText,
                        onValueChange = { songNumberText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Song #") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.width(88.dp)
                    )
                    OutlinedTextField(
                        value = language,
                        onValueChange = { language = it },
                        label = { Text("Language") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Song Title (Dinka Unicode supported)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_title_input")
                )

                OutlinedTextField(
                    value = artistName,
                    onValueChange = { artistName = it },
                    label = { Text("Singer / Composer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = choirName,
                    onValueChange = { choirName = it },
                    label = { Text("Choir / Church Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = albumName,
                    onValueChange = { albumName = it },
                    label = { Text("Album Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = it }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Music Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        SongCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    category = cat.displayName
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Media Pickers: Audio MP3 + Album Cover Photo Picker
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_pick_audio_btn")
                    ) {
                        Icon(Icons.Rounded.AudioFile, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (pickedAudioUri != null) "Audio Ready" else "Upload MP3",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            coverPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_pick_cover_btn")
                    ) {
                        Icon(Icons.Rounded.Image, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (pickedCoverUri != null) "Cover Ready" else "Upload Cover",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedTextField(
                    value = remoteUrl,
                    onValueChange = { remoteUrl = it },
                    label = { Text("Or Remote Audio URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bibleVerse,
                    onValueChange = { bibleVerse = it },
                    label = { Text("Bible Verse Quote (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { lyrics = it },
                    label = { Text("Dinka Song Lyrics") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Featured on Home", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isFeatured, onCheckedChange = { isFeatured = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Published in Library", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isPublished, onCheckedChange = { isPublished = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            songNumberText.toIntOrNull() ?: initialSong.songNumber,
                            title,
                            bibleVerse,
                            artistName,
                            choirName,
                            albumName,
                            category,
                            language,
                            lyrics,
                            pickedAudioUri,
                            pickedCoverUri,
                            remoteUrl,
                            isFeatured,
                            isPublished
                        )
                    }
                },
                modifier = Modifier.testTag("admin_save_song_btn")
            ) {
                Text("Save & Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AdminStatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = RoyalBlue, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb < 0.1) "${bytes / 1024} KB" else String.format(java.util.Locale.US, "%.1f MB", mb)
}
