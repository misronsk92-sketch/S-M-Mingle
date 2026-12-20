package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.ObsidianBlack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class VideoMetadataInfo(
    val thumbnail: Bitmap? = null,
    val durationLabel: String = "0:15",
    val durationSeconds: Long = 15L
)

object MediaHelper {

    fun createTempVideoUri(context: Context): Uri? = runCatching {
        val videoDir = File(context.cacheDir, "videos").apply { mkdirs() }
        val file = File(videoDir, "reel_${System.currentTimeMillis()}.mp4")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }.getOrNull()

    fun isVideoUri(context: Context, uri: Uri): Boolean {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        if (mime.startsWith("video/")) return true
        val path = uri.toString().lowercase()
        return path.endsWith(".mp4") || path.endsWith(".mov") || path.endsWith(".mkv") || path.contains("/video")
    }

    suspend fun extractVideoMetadata(context: Context, uri: Uri): VideoMetadataInfo =
        withContext(Dispatchers.IO) {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val durationMs = retriever
                    .extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull() ?: 15_000L
                val totalSeconds = (durationMs / 1000L).coerceAtLeast(1L)
                val mins = totalSeconds / 60L
                val secs = totalSeconds % 60L
                val label = "$mins:${secs.toString().padStart(2, '0')}"
                val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                VideoMetadataInfo(thumbnail = frame, durationLabel = label, durationSeconds = totalSeconds)
            } catch (_: Exception) {
                VideoMetadataInfo(thumbnail = null, durationLabel = "0:15", durationSeconds = 15L)
            } finally {
                runCatching { retriever.release() }
            }
        }
}

@Composable
fun MingleMediaContent(
    mediaUri: String?,
    @DrawableRes fallbackResId: Int?,
    isVideo: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    if (mediaUri != null && isVideo) {
        val videoInfoState = produceState<VideoMetadataInfo?>(initialValue = null, key1 = mediaUri) {
            value = MediaHelper.extractVideoMetadata(context, Uri.parse(mediaUri))
        }
        val thumb = videoInfoState.value?.thumbnail
        if (thumb != null) {
            Image(
                bitmap = thumb.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        } else if (fallbackResId != null) {
            Image(
                painter = painterResource(id = fallbackResId),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        } else {
            Box(
                modifier = modifier.background(
                    Brush.linearGradient(listOf(DeepCobaltContainer, ObsidianBlack))
                ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MovieCreation,
                    contentDescription = contentDescription,
                    tint = LuminousCyan,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    } else if (mediaUri != null) {
        AsyncImage(
            model = Uri.parse(mediaUri),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else if (fallbackResId != null) {
        Image(
            painter = painterResource(id = fallbackResId),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
