package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.PlaylistWithCount
import com.example.data.local.SongEntity
import com.example.data.model.CoverSourceType
import com.example.ui.theme.FlagBlack
import com.example.ui.theme.FlagBlue
import com.example.ui.theme.FlagGreen
import com.example.ui.theme.FlagRed
import com.example.ui.theme.FlagWhite
import com.example.ui.theme.FlagYellow
import com.example.ui.theme.GoldBright
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SacredGold
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SouthSudanFlag(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
    ) {
        val w = size.width
        val h = size.height
        val stripeH = h * 0.28f
        val fimbH = h * 0.08f

        // Black top stripe
        drawRect(FlagBlack, Offset.Zero, Size(w, stripeH))
        // White fimbriation
        drawRect(FlagWhite, Offset(0f, stripeH), Size(w, fimbH))
        // Red center stripe
        drawRect(FlagRed, Offset(0f, stripeH + fimbH), Size(w, stripeH))
        // White fimbriation
        drawRect(FlagWhite, Offset(0f, stripeH * 2f + fimbH), Size(w, fimbH))
        // Green bottom stripe
        drawRect(FlagGreen, Offset(0f, stripeH * 2f + fimbH * 2f), Size(w, h - (stripeH * 2f + fimbH * 2f)))

        // Blue chevron triangle on hoist
        val triangle = Path().apply {
            moveTo(0f, 0f)
            lineTo(w * 0.45f, h * 0.5f)
            lineTo(0f, h)
            close()
        }
        drawPath(triangle, FlagBlue)

        // Gold 5-pointed star inside blue triangle
        val cx = w * 0.16f
        val cy = h * 0.5f
        val outerR = h * 0.19f
        val innerR = outerR * 0.42f
        val starPath = Path()
        for (i in 0 until 10) {
            val angle = Math.toRadians(-90.0 + i * 36.0)
            val r = if (i % 2 == 0) outerR else innerR
            val px = cx + (r * cos(angle)).toFloat()
            val py = cy + (r * sin(angle)).toFloat()
            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
        }
        starPath.close()
        drawPath(starPath, FlagYellow)
    }
}

@Composable
fun KetLogoEmblem(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(RoyalBlue, RoyalBlueDark)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize(0.76f)) {
            val w = size.width
            val h = size.height
            // Golden shield / arch ring
            drawCircle(
                color = GoldBright,
                radius = w * 0.46f,
                style = Stroke(width = w * 0.06f)
            )
            // Cross vertical & horizontal
            drawLine(
                color = GoldBright,
                start = Offset(w * 0.5f, h * 0.18f),
                end = Offset(w * 0.5f, h * 0.82f),
                strokeWidth = w * 0.08f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = GoldBright,
                start = Offset(w * 0.28f, h * 0.40f),
                end = Offset(w * 0.72f, h * 0.40f),
                strokeWidth = w * 0.08f,
                cap = StrokeCap.Round
            )
            // Subtle musical note accent on bottom right
            drawCircle(
                color = Color.White,
                radius = w * 0.08f,
                center = Offset(w * 0.67f, h * 0.69f)
            )
        }
    }
}

@Composable
fun SongCoverImage(
    song: SongEntity,
    modifier: Modifier = Modifier,
    contentDescription: String? = song.title
) {
    if (song.coverSourceType == CoverSourceType.LOCAL_FILE && File(song.coverPath).exists()) {
        AsyncImage(
            model = File(song.coverPath),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val drawableRes = when (song.coverPath) {
            "2" -> R.drawable.img_cover_worship
            "3" -> R.drawable.img_cover_hymns
            else -> R.drawable.bg_ket_ku_diet_jot
        }
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun SongRowItem(
    song: SongEntity,
    isPlayingNow: Boolean,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onDownloadOffline: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("song_item_${song.songNumber}")
            .clickable(onClick = onPlayClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlayingNow) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)
            }
        ),
        border = if (isPlayingNow) {
            BorderStroke(1.2.dp, SacredGold)
        } else {
            BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPlayingNow) 3.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                SongCoverImage(
                    song = song,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = "${song.title} cover"
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .background(NavyDeep.copy(alpha = 0.82f), RoundedCornerShape(topEnd = 8.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "#${song.songNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isPlayingNow) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(NavyDeep.copy(alpha = 0.45f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = "Reading",
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${song.artistName} • ${song.choirName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = song.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (song.isDownloadedOffline) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Available offline",
                            tint = RoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = if (song.hasAudio) "Written + Audio" else "Written",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_btn_${song.songNumber}")
            ) {
                Icon(
                    imageVector = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (song.isFavorite) "Remove from favourites" else "Add to favourites",
                    tint = if (song.isFavorite) Color(0xFFD92D20) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("song_menu_${song.songNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Song options"
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Read Song") },
                        leadingIcon = { Icon(Icons.Rounded.AutoStories, null) },
                        onClick = {
                            menuExpanded = false
                            onPlayClick()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Add to Playlist") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, null) },
                        onClick = {
                            menuExpanded = false
                            onAddToPlaylist()
                        }
                    )
                    if (!song.isDownloadedOffline && onDownloadOffline != null) {
                        DropdownMenuItem(
                            text = { Text("Download Offline") },
                            leadingIcon = { Icon(Icons.Rounded.CloudDownload, null) },
                            onClick = {
                                menuExpanded = false
                                onDownloadOffline()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    song: SongEntity?,
    radioTitle: String,
    isOnlineRadio: Boolean,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (song == null && !isOnlineRadio) return

    val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("mini_player_bar")
            .clickable(onClick = onOpenNowPlaying),
        shape = RoundedCornerShape(18.dp),
        color = NavyDeep,
        contentColor = Color.White,
        tonalElevation = 8.dp,
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.55f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (song != null) {
                    SongCoverImage(
                        song = song,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentDescription = song.title
                    )
                } else {
                    KetLogoEmblem(modifier = Modifier.size(44.dp))
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOnlineRadio) radioTitle else "${song?.songNumber}. ${song?.title.orEmpty()}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isOnlineRadio) {
                            "Live Online Adventist Stream"
                        } else {
                            "${song?.artistName.orEmpty()} • ${song?.choirName.orEmpty()}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("mini_play_pause_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = NavyDeep,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (!isOnlineRadio) {
                    IconButton(
                        onClick = onSkipNext,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mini_next_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next song",
                            tint = Color.White
                        )
                    }
                }
            }

            if (!isOnlineRadio) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = GoldBright,
                    trackColor = RoyalBlueDark
                )
            }
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    song: SongEntity,
    playlists: List<PlaylistWithCount>,
    onSelectPlaylist: (Long) -> Unit,
    onCreateAndAdd: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showQuickCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add to Playlist",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "#${song.songNumber} ${song.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (playlists.isEmpty() || showQuickCreate) {
                    androidx.compose.material3.OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("New playlist name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(210.dp)) {
                        items(playlists, key = { it.playlist.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectPlaylist(item.playlist.id) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.playlist.name,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${item.songCount} songs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = { showQuickCreate = true }) {
                        Text("+ Create New Playlist")
                    }
                }
            }
        },
        confirmButton = {
            if (playlists.isEmpty() || showQuickCreate) {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreateAndAdd(newName.trim())
                        }
                    }
                ) {
                    Text("Create & Add")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ShareAppDialog(
    savedDownloadLink: String,
    onSaveDownloadLink: (String) -> Boolean,
    onShareDownloadLink: (String) -> Unit,
    onCopyDownloadLink: (String) -> Unit,
    onShareOfflineApk: () -> Unit,
    onDismiss: () -> Unit
) {
    var linkDraft by remember(savedDownloadLink) { mutableStateOf(savedDownloadLink) }
    var copiedFeedback by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Share Ket Ku Diɛt Jöt",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Share this offline gospel library with friends and choir members:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = {
                        onShareOfflineApk()
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_apk_offline_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlue,
                        contentColor = GoldBright
                    )
                ) {
                    Icon(Icons.Rounded.InstallMobile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send App Installer (APK • Offline)", fontWeight = FontWeight.Bold)
                }

                HorizontalDivider()

                Text(
                    text = "Or share your direct download link (Google Drive / GitHub Releases / Website):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                androidx.compose.material3.OutlinedTextField(
                    value = linkDraft,
                    onValueChange = {
                        linkDraft = it
                        copiedFeedback = false
                    },
                    label = { Text("App Download URL") },
                    placeholder = { Text("https://...") },
                    leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_link_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            if (linkDraft.isNotBlank() && onSaveDownloadLink(linkDraft)) {
                                onCopyDownloadLink(linkDraft.trim())
                                copiedFeedback = true
                            }
                        },
                        enabled = linkDraft.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (copiedFeedback) "Copied" else "Copy")
                    }

                    Button(
                        onClick = {
                            if (linkDraft.isNotBlank() && onSaveDownloadLink(linkDraft)) {
                                onShareDownloadLink(linkDraft.trim())
                                onDismiss()
                            }
                        },
                        enabled = linkDraft.isNotBlank(),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_link_send_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldBright,
                            contentColor = NavyDeep
                        )
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Share Link", fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        confirmButton = {
            if (linkDraft.trim() != savedDownloadLink && linkDraft.isNotBlank()) {
                TextButton(
                    onClick = {
                        if (onSaveDownloadLink(linkDraft)) {
                            onDismiss()
                        }
                    }
                ) {
                    Text("Save Link")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%d:%02d".format(mins, secs)
}
