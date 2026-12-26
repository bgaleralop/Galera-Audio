package es.bgaleralop.galeraaudio.data.local.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.Size
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArtworkCacheDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cacheDir: File by lazy {
        File(context.cacheDir, "artwork").apply { mkdirs() }
    }

    suspend fun getOrExtractArtWork(
        trackId: String,
        uriString: String,
        isLocalFile: Boolean
    ): String? = withContext(Dispatchers.IO) {
        val safeName = trackId.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outFile = File(cacheDir, "$safeName.jpg")
        if (outFile.exists() && outFile.length() > 0L) {
            return@withContext Uri.fromFile(outFile).toString()
        }

        val bitmap: Bitmap? = if (!isLocalFile && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                context.contentResolver.loadThumbnail(
                    uriString.toUri(),
                    Size(512, 512),
                    null
                )
            }.getOrNull()
        } else {
            extractEmbeddedBitmap(uriString)
        }

        bitmap?.let { bmp ->
            runCatching {
                FileOutputStream(outFile).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                if (!bmp.isRecycled) bmp.recycle()
                Uri.fromFile(outFile).toString()
            }.getOrNull()
        }
    }

    private fun extractEmbeddedBitmap(uriString: String): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            val uri = uriString.toUri()
            if (uri.scheme == "file") {
                val path = uri.path ?: return null
                retriever.setDataSource(path)
            } else {
                retriever.setDataSource(context, uri)
            }

            val bytes = retriever.embeddedPicture ?: return null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }
}