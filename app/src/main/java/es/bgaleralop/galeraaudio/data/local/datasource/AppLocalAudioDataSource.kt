package es.bgaleralop.galeraaudio.data.local.datasource

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import dagger.hilt.android.qualifiers.ApplicationContext
import es.bgaleralop.galeraaudio.domain.model.AudioSource
import es.bgaleralop.galeraaudio.domain.model.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Busca los archivos de audio compatibles en la carpeta local de la app.
 */
class AppLocalAudioDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val supportedExtension = setOf("mp3", "m4a", "aac", "ogg", "flac", "wav", "opus")

    suspend fun scanAppLocalMusic(): List<AudioTrack> = withContext(Dispatchers.IO) {
        val dir: File = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            ?: return@withContext emptyList()
        if (!dir.exists() || !dir.isDirectory) return@withContext emptyList()

        val files = dir.walkTopDown()
            .filter { it.isFile && it.extension.lowercase() in supportedExtension }
            .sortedBy { it.nameWithoutExtension.lowercase() }
            .toList()

        val retriever = MediaMetadataRetriever()

        try {
            files.map { file ->
                var title = file.nameWithoutExtension
                var artist = "Local App"
                var durationMs = 0L

                runCatching {
                    retriever.setDataSource(file.absolutePath)
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                        ?.takeIf { it.isNotBlank() }?.let { title = it }
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                        ?.takeIf { it.isNotBlank() }?.let { artist = it }
                    retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull()?.let { durationMs = it.coerceAtLeast(0L) }
                }

                val uri = Uri.fromFile(file).toString()
                AudioTrack(
                    id = "local_${file.absolutePath.hashCode()}",
                    title = title,
                    artist = artist,
                    durationMs = durationMs,
                    uriString = uri,
                    source = AudioSource.APP_LOCAL,
                    artWorkUriString = null
                )
            }
        } finally {
            runCatching { retriever.release() }
        }
    }
}