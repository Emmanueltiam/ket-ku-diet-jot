package com.example.media

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.R
import com.example.data.local.SongEntity
import com.example.data.model.CoverSourceType
import com.example.data.model.RepeatModeOption
import com.example.data.storage.OfflineMediaStorage
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

data class PlayerUiState(
    val currentSong: SongEntity? = null,
    val queue: List<SongEntity> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeOption = RepeatModeOption.OFF,
    val isOnlineRadioActive: Boolean = false,
    val radioStationTitle: String = "",
    val errorMessage: String? = null
)

class MusicController(
    private val context: Context,
    private val storage: OfflineMediaStorage,
    private val onSongStarted: suspend (Long) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var tickerJob: Job? = null
    private var pendingAction: ((MediaController) -> Unit)? = null
    private var lastRecordedSongId: Long? = null

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startTicker() else stopTicker()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncCurrentMediaItem(mediaItem)
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _state.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            val mapped = when (repeatMode) {
                Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
                Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
                else -> RepeatModeOption.OFF
            }
            _state.update { it.copy(repeatMode = mapped) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val c = controller ?: return
            val dur = c.duration.takeIf { it > 0L } ?: _state.value.currentSong?.durationMs ?: 0L
            _state.update { it.copy(durationMs = dur, positionMs = c.currentPosition.coerceAtLeast(0L)) }
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }
                    .onSuccess { mc ->
                        controller = mc
                        mc.addListener(playerListener)
                        pendingAction?.let { action ->
                            pendingAction = null
                            action(mc)
                        }
                        syncFromController(mc)
                    }
                    .onFailure { err ->
                        _state.update { it.copy(errorMessage = err.message) }
                    }
            },
            MoreExecutors.directExecutor()
        )
    }

    private fun syncFromController(mc: MediaController) {
        val current = mc.currentMediaItem
        if (current != null) {
            syncCurrentMediaItem(current)
        }
        _state.update {
            it.copy(
                isPlaying = mc.isPlaying,
                shuffleEnabled = mc.shuffleModeEnabled,
                repeatMode = when (mc.repeatMode) {
                    Player.REPEAT_MODE_ALL -> RepeatModeOption.ALL
                    Player.REPEAT_MODE_ONE -> RepeatModeOption.ONE
                    else -> RepeatModeOption.OFF
                },
                positionMs = mc.currentPosition.coerceAtLeast(0L),
                durationMs = mc.duration.takeIf { d -> d > 0L } ?: it.durationMs
            )
        }
        if (mc.isPlaying) startTicker()
    }

    private fun syncCurrentMediaItem(mediaItem: MediaItem?) {
        val id = mediaItem?.mediaId?.toLongOrNull()
        val found = id?.let { songId -> _state.value.queue.firstOrNull { it.id == songId } }
        val c = controller
        val dur = c?.duration?.takeIf { it > 0L } ?: found?.durationMs ?: 0L
        _state.update {
            it.copy(
                currentSong = found ?: it.currentSong,
                durationMs = dur,
                positionMs = c?.currentPosition?.coerceAtLeast(0L) ?: 0L
            )
        }
        if (found != null && found.id != lastRecordedSongId) {
            lastRecordedSongId = found.id
            scope.launch { onSongStarted(found.id) }
        }
    }

    fun playSong(song: SongEntity, queue: List<SongEntity>) {
        if (!song.hasAudio) {
            stopPlayback()
            return
        }
        val playableQueue = queue.filter { it.hasAudio }
        val safeQueue = if (playableQueue.any { it.id == song.id }) playableQueue else listOf(song)
        val startIdx = safeQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        _state.update {
            it.copy(
                currentSong = song,
                queue = safeQueue,
                isOnlineRadioActive = false,
                radioStationTitle = "",
                durationMs = song.durationMs,
                positionMs = 0L,
                errorMessage = null
            )
        }

        val action: (MediaController) -> Unit = { mc ->
            val items = safeQueue.mapNotNull { buildMediaItem(it) }
            if (items.isNotEmpty()) {
                mc.setMediaItems(items, startIdx.coerceIn(0, items.lastIndex), 0L)
                mc.prepare()
                mc.play()
            }
        }
        val mc = controller
        if (mc != null) {
            action(mc)
        } else {
            pendingAction = action
            connect()
        }
    }

    fun stopPlayback() {
        controller?.let {
            it.stop()
            it.clearMediaItems()
        }
        stopTicker()
        _state.value = PlayerUiState()
    }

    fun playOnlineRadio(url: String, stationName: String) {
        _state.update {
            it.copy(
                isOnlineRadioActive = true,
                radioStationTitle = stationName,
                currentSong = null,
                positionMs = 0L,
                durationMs = 0L,
                errorMessage = null
            )
        }
        val action: (MediaController) -> Unit = { mc ->
            val metadata = MediaMetadata.Builder()
                .setTitle(stationName)
                .setArtist("Emma Studio • Online Adventist Radio")
                .build()
            val item = MediaItem.Builder()
                .setMediaId("radio_stream")
                .setUri(Uri.parse(url))
                .setMediaMetadata(metadata)
                .build()
            mc.setMediaItem(item)
            mc.prepare()
            mc.play()
        }
        val mc = controller
        if (mc != null) {
            action(mc)
        } else {
            pendingAction = action
            connect()
        }
    }

    fun updateQueueSongMetadata(updatedSongs: List<SongEntity>) {
        val byId = updatedSongs.associateBy { it.id }
        _state.update { state ->
            val refreshedQueue = state.queue.map { byId[it.id] ?: it }
            val refreshedCurrent = state.currentSong?.let { byId[it.id] ?: it }
            state.copy(queue = refreshedQueue, currentSong = refreshedCurrent)
        }
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) {
            mc.pause()
        } else {
            if (mc.playbackState == Player.STATE_IDLE && _state.value.currentSong != null) {
                playSong(_state.value.currentSong!!, _state.value.queue)
            } else {
                mc.play()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val mc = controller ?: return
        mc.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun skipNext() {
        val mc = controller ?: return
        if (mc.hasNextMediaItem()) {
            mc.seekToNextMediaItem()
        } else if (_state.value.queue.isNotEmpty()) {
            mc.seekTo(0, 0L)
        }
    }

    fun skipPrevious() {
        val mc = controller ?: return
        if (mc.currentPosition > 3500L) {
            mc.seekTo(0L)
        } else if (mc.hasPreviousMediaItem()) {
            mc.seekToPreviousMediaItem()
        } else {
            mc.seekTo(0L)
        }
    }

    fun toggleShuffle() {
        val mc = controller ?: return
        mc.shuffleModeEnabled = !mc.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val mc = controller ?: return
        mc.repeatMode = when (mc.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun dismissError() {
        _state.update { it.copy(errorMessage = null) }
    }

    private fun buildMediaItem(song: SongEntity): MediaItem? {
        val audioUri = storage.resolveAudioUri(song) ?: return null
        val artworkUri = when (song.coverSourceType) {
            CoverSourceType.LOCAL_FILE -> {
                val f = File(song.coverPath)
                if (f.exists()) Uri.fromFile(f) else bundledArtworkUri(song.coverPath)
            }
            else -> bundledArtworkUri(song.coverPath)
        }
        val extras = Bundle().apply {
            putInt("songNumber", song.songNumber)
            putString("category", song.category)
        }
        val metadata = MediaMetadata.Builder()
            .setTitle("${song.songNumber}. ${song.title}")
            .setArtist("${song.artistName} • ${song.choirName}")
            .setAlbumTitle(song.albumName)
            .setArtworkUri(artworkUri)
            .setExtras(extras)
            .build()

        return MediaItem.Builder()
            .setMediaId(song.id.toString())
            .setUri(audioUri)
            .setMediaMetadata(metadata)
            .build()
    }

    private fun bundledArtworkUri(coverIndex: String): Uri {
        val resId = when (coverIndex) {
            "2" -> R.drawable.img_cover_worship
            "3" -> R.drawable.img_cover_hymns
            else -> R.drawable.bg_ket_ku_diet_jot
        }
        return Uri.parse("android.resource://${context.packageName}/$resId")
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = scope.launch {
            while (isActive) {
                val mc = controller
                if (mc != null) {
                    val dur = mc.duration.takeIf { it > 0L } ?: _state.value.durationMs
                    _state.update {
                        it.copy(
                            positionMs = mc.currentPosition.coerceAtLeast(0L),
                            durationMs = dur
                        )
                    }
                }
                delay(350L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    fun release() {
        stopTicker()
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        controllerFuture = null
    }
}
