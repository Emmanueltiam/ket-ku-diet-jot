package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Church
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.SongEntity
import com.example.data.model.SongCategory
import com.example.data.model.UNIFIED_SONG_FOLDER
import com.example.ui.components.KetLogoEmblem
import com.example.ui.components.SongCoverImage
import com.example.ui.components.SongRowItem
import com.example.ui.components.SouthSudanFlag
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SacredGold

@Composable
fun HomeScreen(
    allSongs: List<SongEntity>,
    featuredSongs: List<SongEntity>,
    recentlyAddedSongs: List<SongEntity>,
    popularSongs: List<SongEntity>,
    favoriteSongs: List<SongEntity>,
    recentlyPlayedSongs: List<SongEntity>,
    currentPlayingSongId: Long?,
    onPlaySong: (SongEntity, List<SongEntity>) -> Unit,
    onShuffleAll: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectCategory: (String) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onAddToPlaylist: (SongEntity) -> Unit,
    onOpenLibrary: () -> Unit,
    onShareApp: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Branded Royal Blue & Gold Header
        item {
            HomeBrandHeader(
                totalSongs = allSongs.size,
                onOpenSearch = onOpenSearch,
                onShuffleAll = onShuffleAll,
                onShareApp = onShareApp
            )
        }

        // Choir Hero Banner
        item {
            ChoirHeroBanner(
                totalSongs = allSongs.size,
                onOpenFolder = onOpenLibrary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Featured Gospel Songs Carousel
        if (featuredSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Featured Gospel Songs",
                    subtitle = "Selected Dinka SDA anthems",
                    icon = Icons.Rounded.Star,
                    actionLabel = "See All",
                    onAction = onOpenLibrary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(featuredSongs, key = { it.id }) { song ->
                        FeaturedSongCard(
                            song = song,
                            isPlaying = song.id == currentPlayingSongId,
                            onClick = { onPlaySong(song, featuredSongs) }
                        )
                    }
                }
            }
        }

        // Unified Gospel Song Folder (All 179 Songs Under One Folder)
        item {
            val distinctCategories = allSongs.map { it.category }.distinct()
            SectionHeader(
                title = "All Songs Folder",
                subtitle = "Every written song together in one place",
                icon = Icons.Rounded.Folder,
                actionLabel = "Open All",
                onAction = onOpenLibrary
            )
            Spacer(modifier = Modifier.height(8.dp))
            UnifiedFolderCard(
                folderName = UNIFIED_SONG_FOLDER,
                songCount = allSongs.size,
                onClick = onOpenLibrary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            if (distinctCategories.size > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(distinctCategories) { catName ->
                        val catEnum = SongCategory.fromDisplayName(catName)
                        val count = allSongs.count { it.category == catName }
                        CategoryTileCard(
                            category = catEnum,
                            displayTitle = catName,
                            songCount = count,
                            onClick = { onSelectCategory(catName) }
                        )
                    }
                }
            }
        }

        // Recently Read Songs (when user has history)
        if (recentlyPlayedSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recently Read",
                    subtitle = "Continue reading offline",
                    icon = Icons.Rounded.History
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyPlayedSongs.take(10), key = { "rp_${it.id}" }) { song ->
                        CompactSquareSongCard(
                            song = song,
                            onClick = { onPlaySong(song, recentlyPlayedSongs) }
                        )
                    }
                }
            }
        }

        // Favourite Songs Quick Access
        if (favoriteSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Favourite Songs",
                    subtitle = "${favoriteSongs.size} saved hymns",
                    icon = Icons.Rounded.Favorite
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favoriteSongs.take(10), key = { "fav_${it.id}" }) { song ->
                        CompactSquareSongCard(
                            song = song,
                            onClick = { onPlaySong(song, favoriteSongs) }
                        )
                    }
                }
            }
        }

        // Recently Added Songs
        if (recentlyAddedSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recently Added",
                    subtitle = "Latest releases & hymnbook entries",
                    icon = Icons.Rounded.AutoAwesome
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyAddedSongs.take(10), key = { "new_${it.id}" }) { song ->
                        CompactSquareSongCard(
                            song = song,
                            onClick = { onPlaySong(song, recentlyAddedSongs) }
                        )
                    }
                }
            }
        }

        // Popular Gospel Songs
        if (popularSongs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Popular Gospel Songs",
                    subtitle = "Most opened across congregations",
                    icon = Icons.Rounded.TrendingUp,
                    actionLabel = "All ${allSongs.size}",
                    onAction = onOpenLibrary
                )
            }
            items(popularSongs.take(8), key = { "pop_${it.id}" }) { song ->
                SongRowItem(
                    song = song,
                    isPlayingNow = song.id == currentPlayingSongId,
                    onPlayClick = { onPlaySong(song, popularSongs) },
                    onToggleFavorite = { onToggleFavorite(song.id) },
                    onAddToPlaylist = { onAddToPlaylist(song) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun HomeBrandHeader(
    totalSongs: Int,
    onOpenSearch: () -> Unit,
    onShuffleAll: () -> Unit,
    onShareApp: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NavyDeep.copy(alpha = 0.80f),
                        RoyalBlueDark.copy(alpha = 0.72f),
                        RoyalBlue.copy(alpha = 0.56f)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KetLogoEmblem(modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ket Ku Diɛt Jöt",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "SDA Gospel Songs • By Emma Studio",
                        style = MaterialTheme.typography.bodySmall,
                        color = GoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onShareApp,
                    modifier = Modifier.testTag("home_share_app_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share app or download link",
                        tint = GoldBright
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    SouthSudanFlag(modifier = Modifier.size(width = 36.dp, height = 22.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "Offline ready",
                            tint = GoldBright,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$totalSongs Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Search Shortcut Bar + Shuffle All Quick CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_search_button")
                        .clickable(onClick = onOpenSearch),
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search songs",
                            tint = GoldBright
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Search Dinka title, singer, choir…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onShuffleAll,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("home_shuffle_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                        containerColor = GoldBright,
                        contentColor = NavyDeep
                    )
                ) {
                    Icon(Icons.Rounded.AutoStories, contentDescription = "Open song", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Read", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ChoirHeroBanner(
    totalSongs: Int,
    onOpenFolder: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(166.dp)
            .testTag("choir_hero_banner")
            .clickable(onClick = onOpenFolder),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.bg_ket_ku_diet_jot),
                contentDescription = "Ket Ku Diɛt Jöt Seventh-day Adventist choir banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                NavyDeep.copy(alpha = 0.84f),
                                NavyDeep.copy(alpha = 0.48f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    color = GoldBright,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "LECKU NHIALIC • SOUTH SUDAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Column {
                    Text(
                        text = UNIFIED_SONG_FOLDER,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "All $totalSongs written songs in one offline folder",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f),
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String,
    icon: ImageVector,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = RoyalBlue.copy(alpha = 0.92f),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(0.8.dp, GoldBright.copy(alpha = 0.55f)),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = GoldSoft.copy(alpha = 0.88f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(actionLabel, color = GoldBright, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FeaturedSongCard(
    song: SongEntity,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(196.dp)
            .testTag("featured_card_${song.songNumber}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = BorderStroke(
            width = if (isPlaying) 1.5.dp else 0.8.dp,
            color = if (isPlaying) GoldBright else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                SongCoverImage(
                    song = song,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = song.title
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, NavyDeep.copy(alpha = 0.72f))
                            )
                        )
                )
                Surface(
                    color = GoldBright,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "#${song.songNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyDeep,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(GoldBright),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = "Read ${song.title}",
                        tint = NavyDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.artistName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = song.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UnifiedFolderCard(
    folderName: String,
    songCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("unified_song_folder_card")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, SacredGold.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = RoyalBlue,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folderName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$songCount Written Dinka Gospel Songs • Offline Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open folder",
                tint = RoyalBlue
            )
        }
    }
}

@Composable
private fun CategoryTileCard(
    category: SongCategory,
    displayTitle: String,
    songCount: Int,
    onClick: () -> Unit
) {
    val icon = when (category) {
        SongCategory.DINKA_SDA_GOSPEL -> Icons.Rounded.Folder
        SongCategory.SOUTH_SUDANESE_CHOIRS -> Icons.Rounded.Groups
        SongCategory.SOLO_GOSPEL -> Icons.Rounded.Mic
        SongCategory.CHURCH_CHOIR -> Icons.Rounded.Church
        SongCategory.YOUTH_GOSPEL -> Icons.Rounded.Headphones
        SongCategory.WORSHIP_PRAISE -> Icons.Rounded.AutoAwesome
        SongCategory.SPECIAL_MUSIC -> Icons.Rounded.Star
        SongCategory.TRADITIONAL_HYMNS -> Icons.Rounded.LibraryMusic
    }

    Card(
        modifier = Modifier
            .width(152.dp)
            .testTag("category_tile_${category.name}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Surface(
                color = RoyalBlue,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = displayTitle,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$songCount songs",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun CompactSquareSongCard(
    song: SongEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(142.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
            ) {
                SongCoverImage(
                    song = song,
                    modifier = Modifier.fillMaxSize(),
                    contentDescription = song.title
                )
                Surface(
                    color = NavyDeep.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(bottomEnd = 10.dp)
                ) {
                    Text(
                        text = "#${song.songNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artistName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
