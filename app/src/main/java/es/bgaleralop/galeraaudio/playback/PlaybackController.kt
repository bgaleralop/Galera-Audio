package es.bgaleralop.galeraaudio.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import dagger.hilt.android.qualifiers.ApplicationContext
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import es.bgaleralop.galeraaudio.domain.model.PlaybackSession
import es.bgaleralop.galeraaudio.domain.usecase.ComputeSeekPositionUseCase
import es.bgaleralop.galeraaudio.domain.usecase.SavePlaybackSessionUseCase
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
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

/**
 * Controlador encargado de gestionar la reproducción de la cancion.
 */
@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val computeSeekPosition: ComputeSeekPositionUseCase,
    private val savePlaybackSession: SavePlaybackSessionUseCase
) {
    companion object {
        private const val SAVE_INTERVAL_MS = 5_000L
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var currentQueue: List<AudioTrack> = emptyList()

    private var progressJob: Job? = null
    private var periodicSaveJob: Job? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    /** Listener de los eventos lanzados por el Player de media3 */
    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            syncFromPlayer(player)
            if (events.contains(Player.EVENT_IS_PLAYING_CHANGED)) {
                if (player.isPlaying) {
                    startLoops()
                } else {
                    stopLoops()
                    persistCurrentSession(player)
                }
            }
            if (events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)) {
                persistCurrentSession(player)
            }
        }
    }

    /**
     * Se conecta al servicio de PlaybackService
     */
    fun connect() {
        if (controllerFuture != null) return

        val sessionToken = SessionToken(
            context,
            ComponentName(context, PlaybackService::class.java)
        )

        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener({
            runCatching {
                val mc = future.get()
                controller = mc
                mc.addListener(playerListener)
                _state.update { it.copy(isConnected = true) }
                syncFromPlayer(mc)
                if (mc.isPlaying) startLoops()
            }
        }, MoreExecutors.directExecutor())
    }

    /**
     * Establece la cola de reproduccion e inicia la reproduccion
     */
    fun setQueueAndPlay(
        tracks: List<AudioTrack>,
        startIndex: Int,
        startPositionMs: Long = 0L,
        autoPlay: Boolean = true
    ) {
        if (tracks.isEmpty() || startIndex !in tracks.indices) return
        currentQueue = tracks

        val mc = controller ?: return
        val mediaItems = tracks.map { it.toMediaItem() }

        mc.setMediaItems(mediaItems, startIndex, startPositionMs.coerceAtLeast(0L))
        mc.prepare()
        mc.playWhenReady = autoPlay
        syncFromPlayer(mc)
    }

    /**
     * Preparala la ultima sesión guardada sin forzar autoplay
     */
    fun prepareSession(tracks: List<AudioTrack>, session: PlaybackSession) {
        val trackId = session.trackId ?: return
        val index = tracks.indexOfFirst { it.id == trackId }
        if (index < 0) return

        val mc = controller ?: return
        if (mc.mediaItemCount > 0 && mc.currentMediaItem?.mediaId == trackId) return

        currentQueue = tracks
        mc.setMediaItems(
            tracks.map { it.toMediaItem() },
            index,
            session.positionMs.coerceAtLeast(0L)
        )
        mc.prepare()
        mc.playWhenReady = false
        syncFromPlayer(mc)
    }

    /**
     * Cambia estado de reproduccion entre play y pause
     */
    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.isPlaying) {
            mc.pause()
        } else {
            mc.play()
        }
    }

    /**
     * Cambia el momento actual de reproducción.
     */
    fun seekTo(positionMs: Long) {
        val mc = controller ?: return
        val duration = mc.duration.coerceAtLeast(0L)
        val clamped =
            if (duration > 0) positionMs.coerceIn(0L, duration) else positionMs.coerceAtLeast(0L)
        mc.seekTo(clamped)
        _state.update { it.copy(currentPositionMs = clamped) }
        persistCurrentSession(mc)
    }

    /**
     * Avanza la reproducción 30 segundos
     */
    fun skipForward30s() {
        val mc = controller ?: return
        val target = computeSeekPosition(
            currentPositionMs = mc.currentPosition.coerceAtLeast(0L),
            deltaMs = ComputeSeekPositionUseCase.SKIP_INTERVAL_MS,
            durationMs = mc.duration.coerceAtLeast(0L)
        )
        mc.seekTo(target)
        _state.update { it.copy(currentPositionMs = target) }
        persistCurrentSession(mc)
    }

    /**
     * Retrasa la reproducción 30 segundos
     */
    fun skipBackward30s() {
        val mc = controller ?: return
        val target = computeSeekPosition(
            currentPositionMs = mc.currentPosition.coerceAtLeast(0L),
            deltaMs = -ComputeSeekPositionUseCase.SKIP_INTERVAL_MS,
            durationMs = mc.duration.coerceAtLeast(0L)
        )
        mc.seekTo(target)
        _state.update { it.copy(currentPositionMs = target) }
        persistCurrentSession(mc)
    }

    /**
     * Salta a la siguiente cancion, si existe
     */
    fun skipNext() {
        val mc = controller ?: return
        if (mc.hasNextMediaItem()) {
            mc.seekToNextMediaItem()
            persistCurrentSession(mc)
        }
    }

    /**
     * Salta a la cancion previa, si existe
     */
    fun skipPrevious() {
        val mc = controller ?: return
        if (mc.hasPreviousMediaItem()) {
            mc.seekToPreviousMediaItem()
            persistCurrentSession(mc)
        }
    }

    /**
     * Libera los recursos del reproductor y establece su estado a default
     */
    fun release() {
        stopLoops()
        controller?.let { mc ->
            persistCurrentSession(mc)
            mc.removeListener(playerListener)
        }
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
        controllerFuture = null
        _state.update { PlaybackState() }
    }

    /**
     * Sincroniza el estado con el del Player de media3
     */
    private fun syncFromPlayer(player: Player) {
        val mediaId = player.currentMediaItem?.mediaId
        val track = currentQueue.firstOrNull() { it.id == mediaId }
        val duration = player.duration.takeIf { it > 0L } ?: track?.durationMs ?: 0L

        _state.update {
            it.copy(
                isPlaying = player.isPlaying,
                currentTrack = track ?: it.currentTrack,
                currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = duration,
                hasNext = player.hasNextMediaItem(),
                hasPrevious = player.hasPreviousMediaItem()
            )
        }
    }

    private fun startLoops() {
        if (progressJob?.isActive != true) {
            progressJob = scope.launch {
                while (isActive) {
                    controller?.let { mc ->
                        _state.update {
                            it.copy(
                                currentPositionMs = mc.currentPosition.coerceAtLeast(0L),
                                isPlaying = mc.isPlaying
                            )
                        }
                    }

                    delay(500L.milliseconds)
                }
            }
        }

        if (periodicSaveJob?.isActive != true) {
            periodicSaveJob = scope.launch {
                while (isActive) {
                    delay(SAVE_INTERVAL_MS.milliseconds)
                    controller?.let { mc ->
                        if (mc.isPlaying) persistCurrentSession(mc)
                    }
                }
            }
        }
    }

    private fun stopLoops() {
        progressJob?.cancel()
        progressJob = null
        periodicSaveJob?.cancel()
        periodicSaveJob = null
    }

    private fun persistCurrentSession(player: Player) {
        val mediaId = player.currentMediaItem?.mediaId ?: return
        val uriString = player.currentMediaItem?.localConfiguration?.uri?.toString()
        val pos = player.currentPosition.coerceAtLeast(0L)

        scope.launch(Dispatchers.IO) {
            savePlaybackSession(
                PlaybackSession(
                    trackId = mediaId,
                    uriString = uriString,
                    positionMs = pos
                )
            )
        }
    }

    /**
     * Función de extension para mapear un AudioTrack a un MediaItem de media3
     */
    private fun AudioTrack.toMediaItem(): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setArtworkUri(artWorkUriString?.toUri())
            .build()

        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(uriString.toUri())
            .setMediaMetadata(metadata)
            .build()
    }
}