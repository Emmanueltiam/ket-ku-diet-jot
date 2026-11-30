package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SongEntity
import com.example.data.model.SortOption
import com.example.data.model.UNIFIED_SONG_FOLDER
import com.example.ui.LibraryFilterState
import com.example.ui.components.SongRowItem
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue

private val DINKA_ALPHABET = listOf(
    "A", "B", "C", "D", "E", "Ɛ", "G", "Ɣ", "J", "K", "L", "M", "N", "Ŋ", "O", "Ɔ", "P", "R", "T", "W", "Y"
)

@Composable
fun LibraryScreen(
    songs: List<SongEntity>,
    availableCategories: List<String> = listOf(UNIFIED_SONG_FOLDER),
    filterState: LibraryFilterState,
    currentPlayingSongId: Long?,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String?) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onToggleOfflineOnly: () -> Unit,
    onSelectLetter: (String?) -> Unit,
    onClearFilters: () -> Unit,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onShuffleFiltered: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onDownloadOffline: (SongEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_screen")
    ) {
        // Header + Search Box
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = UNIFIED_SONG_FOLDER,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "All ${songs.size} written songs • Single Offline Folder",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (songs.isNotEmpty()) {
                        Surface(
                            color = RoyalBlue,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .testTag("library_shuffle_btn")
                                .clickable(onClick = onShuffleFiltered)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Random", style = MaterialTheme.typography.labelLarge, color = androidx.compose.ui.graphics.Color.White)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = filterState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input"),
                    placeholder = { Text("Search title, singer, choir, lyrics, verse…") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (filterState.query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )

                // Sort & Offline Chips
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(SortOption.entries) { option ->
                        val selected = filterState.sortOption == option
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectSort(option) },
                            label = { Text(option.label) },
                            leadingIcon = if (option == SortOption.ALPHABETICAL) {
                                { Icon(Icons.Rounded.SortByAlpha, null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = GoldBright
                            )
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterState.offlineOnly,
                            onClick = onToggleOfflineOnly,
                            label = { Text("Offline Only") },
                            leadingIcon = { Icon(Icons.Rounded.OfflinePin, null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }

                // Unified Folder Badge (or dynamic category chips if Admin creates extra folders)
                if (availableCategories.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = filterState.selectedCategory == null,
                                onClick = { onSelectCategory(null) },
                                label = { Text("All Songs") }
                            )
                        }
                        items(availableCategories) { catName ->
                            FilterChip(
                                selected = filterState.selectedCategory == catName,
                                onClick = {
                                    onSelectCategory(
                                        if (filterState.selectedCategory == catName) null else catName
                                    )
                                },
                                label = { Text(catName) }
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Folder: $UNIFIED_SONG_FOLDER (${songs.size} songs)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Dinka Alphabetical Index Jump Strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(DINKA_ALPHABET) { letter ->
                        val selected = filterState.selectedLetter == letter
                        Surface(
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("alpha_btn_$letter")
                                .clickable { onSelectLetter(letter) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) GoldBright else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                0.8.dp,
                                if (selected) NavyDeep else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = letter,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) NavyDeep else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Song Results List
        if (songs.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No matching gospel songs found",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Try clearing your search or letter filter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldSoft.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    TextButton(onClick = onClearFilters) {
                        Text("Reset Filters", color = GoldBright, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(songs, key = { it.id }) { song ->
                    SongRowItem(
                        song = song,
                        isPlayingNow = song.id == currentPlayingSongId,
                        onPlayClick = { onPlaySong(song, songs) },
                        onToggleFavorite = { onToggleFavorite(song.id) },
                        onAddToPlaylist = { onAddToPlaylist(song) },
                        onDownloadOffline = { onDownloadOffline(song) }
                    )
                }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}
