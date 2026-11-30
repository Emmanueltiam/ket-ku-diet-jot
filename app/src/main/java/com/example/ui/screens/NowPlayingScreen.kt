package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SongEntity
import com.example.media.PlayerUiState
import com.example.ui.SongReaderState
import com.example.ui.components.SouthSudanFlag
import com.example.ui.components.formatDuration
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.KetSerifFont
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SacredGold

@Composable
fun SongReaderScreen(
    readerState: SongReaderState,
    playerState: PlayerUiState,
    onClose: () -> Unit,
    onPreviousSong: () -> Unit,
    onNextSong: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onPlayCustomAudio: (SongEntity) -> Unit,
    onPlayPauseAudio: () -> Unit,
    onSeekAudio: (Long) -> Unit
) {
    BackHandler(onBack = onClose)

    val context = LocalContext.current
    val song = readerState.currentSong
    val scrollState = rememberScrollState()

    LaunchedEffect(song?.id) {
        scrollState.scrollTo(0)
    }

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyDeep)
            .testTag("song_reader_screen")
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_ket_ku_diet_jot),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            NavyDeep.copy(alpha = 0.72f),
                            RoyalBlueDark.copy(alpha = 0.74f),
                            NavyDeep.copy(alpha = 0.88f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("reader_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Close song reader",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "KET KU DIƐT JÖT",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (playerState.isOnlineRadioActive && song == null) {
                            "Online Adventist Radio"
                        } else {
                            song?.category ?: "SDA Gospel Song"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (song != null) {
                        IconButton(onClick = onDecreaseFont) {
                            Icon(
                                imageVector = Icons.Rounded.TextDecrease,
                                contentDescription = "Decrease lyrics font size",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = onIncreaseFont) {
                            Icon(
                                imageVector = Icons.Rounded.TextIncrease,
                                contentDescription = "Increase lyrics font size",
                                tint = GoldBright
                            )
                        }
                    } else {
                        SouthSudanFlag(modifier = Modifier.size(width = 34.dp, height = 21.dp))
                    }
                }
            }

            // Scrollable Written Song Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (song != null) {
                    // Song Number & Title Header
                    Surface(
                        color = GoldBright,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = "DIƐT #${song.songNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyDeep,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${song.artistName} • ${song.choirName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = GoldBright,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${song.albumName} • ${song.language}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "Available offline",
                            tint = GoldBright,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Action Row: Favourite / Add to Playlist / Share Written Lyrics
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        IconButton(
                            onClick = { onToggleFavorite(song.id) },
                            modifier = Modifier.testTag("reader_fav_btn")
                        ) {
                            Icon(
                                imageVector = if (song.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Toggle favourite",
                                tint = if (song.isFavorite) Color(0xFFFF6B6B) else Color.White
                            )
                        }
                        IconButton(
                            onClick = { onAddToPlaylist(song) },
                            modifier = Modifier.testTag("reader_playlist_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                contentDescription = "Add to playlist",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                val shareText = buildString {
                                    append("Ket Ku Diɛt Jöt – SDA Gospel Songs\n")
                                    append("${song.songNumber}. ${song.title}\n")
                                    append("${song.artistName} (${song.choirName})\n")
                                    if (song.bibleVerse.isNotBlank()) {
                                        append("\n${song.bibleVerse}\n")
                                    }
                                    if (song.lyrics.isNotBlank()) {
                                        append("\n${song.lyrics}\n")
                                    }
                                    append("\nShared via Ket Ku Diɛt Jöt by Emma Studio")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${song.title} – Ket Ku Diɛt Jöt")
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Dinka Gospel Song"))
                            },
                            modifier = Modifier.testTag("reader_share_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share written song",
                                tint = Color.White
                            )
                        }
                    }

                    // Optional Audio Player ONLY if Emma Studio Admin uploaded an actual audio file for this song
                    if (song.hasAudio) {
                        val isThisAudioActive = playerState.currentSong?.id == song.id && !playerState.isOnlineRadioActive
                        val dur = (if (isThisAudioActive) playerState.durationMs else song.durationMs).coerceAtLeast(1L)
                        val pos = if (isThisAudioActive) playerState.positionMs else 0L
                        val fraction = if (isDragging) dragFraction else (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)

                        Spacer(modifier = Modifier.height(10.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = NavyCard),
                            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        onClick = {
                                            if (isThisAudioActive) onPlayPauseAudio() else onPlayCustomAudio(song)
                                        },
                                        shape = CircleShape,
                                        color = GoldBright,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isThisAudioActive && playerState.isPlaying) {
                                                    Icons.Rounded.Pause
                                                } else {
                                                    Icons.Rounded.PlayArrow
                                                },
                                                contentDescription = "Play uploaded audio",
                                                tint = NavyDeep
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Uploaded Audio Recording",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${formatDuration(pos)} / ${formatDuration(dur)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright
                                        )
                                    }
                                }
                                if (isThisAudioActive) {
                                    Slider(
                                        value = fraction,
                                        onValueChange = {
                                            isDragging = true
                                            dragFraction = it
                                        },
                                        onValueChangeFinished = {
                                            onSeekAudio((dragFraction * dur).toLong())
                                            isDragging = false
                                        },
                                        colors = SliderDefaults.colors(
                                            thumbColor = GoldBright,
                                            activeTrackColor = GoldBright,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Scripture Verse Callout
                    if (song.bibleVerse.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = RoyalBlue.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoStories,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = song.bibleVerse,
                                    fontFamily = KetSerifFont,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = (readerState.fontSizeSp - 1.5f).sp,
                                    lineHeight = (readerState.fontSizeSp + 4.5f).sp,
                                    color = GoldSoft
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Written Song Lyrics Card (Stanzas & Choruses)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard.copy(alpha = 0.86f)),
                        border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (song.lyrics.isNotBlank()) {
                                val paragraphs = remember(song.lyrics) {
                                    song.lyrics.split(Regex("\n\\s*\n")).filter { it.isNotBlank() }
                                }
                                paragraphs.forEach { block ->
                                    val trimmed = block.trim()
                                    val isStanza = Regex("^\\d+\\.").containsMatchIn(trimmed)
                                    if (isStanza) {
                                        Text(
                                            text = trimmed,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = readerState.fontSizeSp.sp,
                                                lineHeight = (readerState.fontSizeSp * 1.5f).sp
                                            ),
                                            color = Color.White.copy(alpha = 0.96f)
                                        )
                                    } else {
                                        // Chorus / Refrain block subtly accented
                                        Surface(
                                            color = RoyalBlue.copy(alpha = 0.38f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(0.6.dp, GoldBright.copy(alpha = 0.35f))
                                        ) {
                                            Text(
                                                text = trimmed,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontSize = readerState.fontSizeSp.sp,
                                                    lineHeight = (readerState.fontSizeSp * 1.5f).sp,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = GoldSoft,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Written lyrics are not yet available for this song.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                } else if (playerState.isOnlineRadioActive) {
                    Spacer(modifier = Modifier.height(32.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = playerState.radioStationTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Emma Studio • Live Online Gospel Stream",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GoldBright
                            )
                            Surface(
                                onClick = onPlayPauseAudio,
                                shape = CircleShape,
                                color = GoldBright,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play or pause radio",
                                        tint = NavyDeep,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Hymnbook Page Navigation (Previous / Song # / Next)
            if (song != null && readerState.queue.size > 1) {
                Surface(
                    color = NavyDeep.copy(alpha = 0.95f),
                    border = BorderStroke(0.6.dp, SacredGold.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPreviousSong,
                            border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.6f)),
                            modifier = Modifier.testTag("reader_prev_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Prev", color = Color.White)
                        }

                        val idx = readerState.queue.indexOfFirst { it.id == song.id }
                        Text(
                            text = if (idx >= 0) "${idx + 1} / ${readerState.queue.size}" else "#${song.songNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldBright
                        )

                        FilledTonalButton(
                            onClick = onNextSong,
                            colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                containerColor = GoldBright,
                                contentColor = NavyDeep
                            ),
                            modifier = Modifier.testTag("reader_next_btn")
                        ) {
                            Text("Next", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}
