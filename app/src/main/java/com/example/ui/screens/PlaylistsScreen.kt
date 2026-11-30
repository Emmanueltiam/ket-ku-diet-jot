package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistWithCount
import com.example.data.local.SongEntity
import com.example.ui.components.SongRowItem
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import kotlinx.coroutines.flow.Flow

@Composable
fun PlaylistsScreen(
    playlists: List<PlaylistWithCount>,
    favoriteSongs: List<SongEntity>,
    recentlyPlayedSongs: List<SongEntity>,
    currentPlayingSongId: Long?,
    observePlaylistSongs: (Long) -> Flow<List<SongEntity>>,
    onCreatePlaylist: (String, String) -> Unit,
    onRenamePlaylist: (Long, String, String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onRemoveSongFromPlaylist: (Long, Long) -> Unit,
    onClearRecentHistory: () -> Unit,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }

    if (selectedPlaylist != null) {
        BackHandler { selectedPlaylist = null }
        val playlist = selectedPlaylist!!
        val playlistSongs by observePlaylistSongs(playlist.id).collectAsStateWithLifecycle(initialValue = emptyList())
        PlaylistDetailView(
            playlist = playlist,
            songs = playlistSongs,
            currentPlayingSongId = currentPlayingSongId,
            onBack = { selectedPlaylist = null },
            onPlaySong = onPlaySong,
            onRemoveSong = { songId -> onRemoveSongFromPlaylist(playlist.id, songId) },
            onToggleFavorite = onToggleFavorite,
            onAddToPlaylist = onAddToPlaylist,
            modifier = modifier
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("playlists_screen")
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("My Collection", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Offline playlists, favourites & listening history",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (selectedTab == 0) {
                        Button(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.testTag("create_playlist_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoyalBlue,
                                contentColor = GoldBright
                            )
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New")
                        }
                    }
                }

                val tabs = listOf("Playlists (${playlists.size})", "Favourites (${favoriteSongs.size})", "Recent (${recentlyPlayedSongs.size})")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    tabs.forEachIndexed { idx, label ->
                        SegmentedButton(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = tabs.size)
                        ) {
                            Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                if (playlists.isEmpty()) {
                    EmptyCollectionMessage(
                        title = "No personal playlists yet",
                        subtitle = "Create an offline playlist for Sabbath worship or choir practice."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(playlists, key = { it.playlist.id }) { item ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("playlist_card_${item.playlist.id}")
                                    .clickable { selectedPlaylist = item.playlist },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.91f)),
                                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = RoyalBlue,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.size(50.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.QueueMusic,
                                                contentDescription = null,
                                                tint = GoldBright,
                                                modifier = Modifier.size(26.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.playlist.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (item.playlist.description.isNotBlank()) {
                                            Text(
                                                text = item.playlist.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${item.songCount} offline songs",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { editingPlaylist = item.playlist }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Rename playlist")
                                    }
                                    IconButton(onClick = { onDeletePlaylist(item.playlist.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist")
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(100.dp)) }
                    }
                }
            }
            1 -> {
                if (favoriteSongs.isEmpty()) {
                    EmptyCollectionMessage(
                        title = "No favourite songs yet",
                        subtitle = "Tap the heart icon on any Dinka gospel song to save it here."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onPlaySong(favoriteSongs.first(), favoriteSongs) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue, contentColor = GoldBright)
                                ) {
                                    Icon(Icons.Rounded.AutoStories, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Read All")
                                }
                                OutlinedButton(
                                    onClick = {
                                        val s = favoriteSongs.shuffled()
                                        onPlaySong(s.first(), s)
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.AutoStories, null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Random")
                                }
                            }
                        }
                        items(favoriteSongs, key = { it.id }) { song ->
                            SongRowItem(
                                song = song,
                                isPlayingNow = song.id == currentPlayingSongId,
                                onPlayClick = { onPlaySong(song, favoriteSongs) },
                                onToggleFavorite = { onToggleFavorite(song.id) },
                                onAddToPlaylist = { onAddToPlaylist(song) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(100.dp)) }
                    }
                }
            }
            else -> {
                if (recentlyPlayedSongs.isEmpty()) {
                    EmptyCollectionMessage(
                        title = "No recently played songs",
                        subtitle = "Songs you listen to will automatically be recorded here offline."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.History, null, tint = GoldBright)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Recently Read Songs", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                                TextButton(onClick = onClearRecentHistory) {
                                    Icon(Icons.Rounded.DeleteSweep, null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Clear", color = GoldBright)
                                }
                            }
                        }
                        items(recentlyPlayedSongs, key = { it.id }) { song ->
                            SongRowItem(
                                song = song,
                                isPlayingNow = song.id == currentPlayingSongId,
                                onPlayClick = { onPlaySong(song, recentlyPlayedSongs) },
                                onToggleFavorite = { onToggleFavorite(song.id) },
                                onAddToPlaylist = { onAddToPlaylist(song) }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(100.dp)) }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        PlaylistFormDialog(
            title = "Create Playlist",
            initialName = "",
            initialDescription = "",
            onConfirm = { n, d ->
                onCreatePlaylist(n, d)
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false }
        )
    }

    editingPlaylist?.let { pl ->
        PlaylistFormDialog(
            title = "Edit Playlist",
            initialName = pl.name,
            initialDescription = pl.description,
            onConfirm = { n, d ->
                onRenamePlaylist(pl.id, n, d)
                editingPlaylist = null
            },
            onDismiss = { editingPlaylist = null }
        )
    }
}

@Composable
private fun PlaylistDetailView(
    playlist: PlaylistEntity,
    songs: List<SongEntity>,
    currentPlayingSongId: Long?,
    onBack: () -> Unit,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onRemoveSong: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Surface(color = RoyalBlue.copy(alpha = 0.88f), contentColor = Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = GoldBright)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playlist.name, style = MaterialTheme.typography.titleLarge, color = androidx.compose.ui.graphics.Color.White)
                        if (playlist.description.isNotBlank()) {
                            Text(playlist.description, style = MaterialTheme.typography.bodySmall, color = GoldBright)
                        }
                    }
                }
                if (songs.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilledTonalButton(
                            onClick = { onPlaySong(songs.first(), songs) },
                            colors = ButtonDefaults.filledTonalButtonColors(containerColor = GoldBright, contentColor = NavyDeep)
                        ) {
                            Icon(Icons.Rounded.AutoStories, null)
                            Spacer(Modifier.width(4.dp))
                            Text("Read All (${songs.size})", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val s = songs.shuffled()
                                onPlaySong(s.first(), s)
                            },
                            border = BorderStroke(1.dp, GoldBright),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                        ) {
                            Icon(Icons.Rounded.AutoStories, null)
                            Spacer(Modifier.width(4.dp))
                            Text("Random")
                        }
                    }
                }
            }
        }

        if (songs.isEmpty()) {
            EmptyCollectionMessage(
                title = "Playlist is empty",
                subtitle = "Use the three-dot menu on any song in the Library to add it here."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(songs, key = { it.id }) { song ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SongRowItem(
                            song = song,
                            isPlayingNow = song.id == currentPlayingSongId,
                            onPlayClick = { onPlaySong(song, songs) },
                            onToggleFavorite = { onToggleFavorite(song.id) },
                            onAddToPlaylist = { onAddToPlaylist(song) },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onRemoveSong(song.id) }) {
                            Icon(
                                Icons.Rounded.RemoveCircleOutline,
                                contentDescription = "Remove from playlist",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
private fun PlaylistFormDialog(
    title: String,
    initialName: String,
    initialDescription: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var description by remember { mutableStateOf(initialDescription) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Playlist Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onConfirm(name, description) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun EmptyCollectionMessage(title: String, subtitle: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Rounded.Favorite,
                contentDescription = null,
                tint = GoldBright.copy(alpha = 0.75f),
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GoldSoft.copy(alpha = 0.88f)
            )
        }
    }
}
