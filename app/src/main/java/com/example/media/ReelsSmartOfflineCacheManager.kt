package com.example.media

import android.content.Context
import android.util.Log
import com.example.model.Post
import com.example.model.PostType
import com.example.model.PrivacyMode
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.net.URL

private const val TAG = "ReelsOfflineCache"
private const val CACHE_DIR_NAME = "ssmingle_reels_smart_offline"
private const val INDEX_FILE_NAME = "reels_cache_index.json"
private const val EXPIRATION_DURATION_MS = 24 * 60 * 60 * 1000L // 24 hours
private const val MAX_SINGLE_REEL_BYTES = 20L * 1024L * 1024L // 20 MB per reel
private const val MAX_TOTAL_CACHE_BYTES = 80L * 1024L * 1024L // 80 MB total cache cap

@Serializable
data class CachedReelItem(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val avatarColorHex: Long,
    val content: String,
    val localFilePath: String,
    val isVideo: Boolean,
    val likeCount: Int,
    val viewCount: Int,
    val reelAudioLabel: String?,
    val reelDurationLabel: String?,
    val cachedAtMillis: Long
) {
    fun isExpired(nowMs: Long): Boolean {
        return (nowMs - cachedAtMillis) > EXPIRATION_DURATION_MS
    }

    fun toPost(): Post = Post(
        id = id,
        authorId = authorId,
        authorName = authorName,
        authorHandle = authorHandle,
        authorInitials = authorInitials,
        avatarColorHex = avatarColorHex,
        timeLabel = "Cached (Offline Ready)",
        transportTag = "Smart Offline Reel",
        content = content,
        mediaUri = if (localFilePath.startsWith("file://") || localFilePath.startsWith("content://")) {
            localFilePath
        } else {
            android.net.Uri.fromFile(File(localFilePath)).toString()
        },
        isVideo = isVideo,
        likeCount = likeCount,
        viewCount = viewCount,
        isLiked = false,
        isViewedByMe = true,
        comments = emptyList(),
        postType = PostType.REEL,
        reelAudioLabel = reelAudioLabel,
        reelDurationLabel = reelDurationLabel,
        visibility = PrivacyMode.PUBLIC
    )
}

class ReelsSmartOfflineCacheManager(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }
    private val cacheDir = File(context.cacheDir, CACHE_DIR_NAME).apply { mkdirs() }
    private val indexFile = File(cacheDir, INDEX_FILE_NAME)

    @Synchronized
    fun getCachedReels(): List<Post> {
        val nowMs = System.currentTimeMillis()
        val index = loadIndex()
        val validItems = index.filter { !it.isExpired(nowMs) && File(it.localFilePath).exists() }
        
        // If expired items existed, clean them up
        if (validItems.size != index.size) {
            val expired = index.filter { it.isExpired(nowMs) || !File(it.localFilePath).exists() }
            expired.forEach { runCatching { File(it.localFilePath).delete() } }
            saveIndex(validItems)
        }

        return validItems.map { it.toPost() }
    }

    @Synchronized
    fun cacheEligibleReels(posts: List<Post>, isWifiConnected: Boolean) {
        if (!isWifiConnected) {
            // Never use mobile data for automatic caching
            return
        }

        val reelsToCache = posts.filter { it.postType == PostType.REEL && !it.mediaUri.isNullOrBlank() }
        if (reelsToCache.isEmpty()) return

        val nowMs = System.currentTimeMillis()
        val currentList = loadIndex().toMutableList()
        var updated = false

        for (reel in reelsToCache) {
            val uriStr = reel.mediaUri.orEmpty()
            if (uriStr.isBlank()) continue

            // Check if already cached and unexpired
            val existing = currentList.find { it.id == reel.id }
            if (existing != null && !existing.isExpired(nowMs) && File(existing.localFilePath).exists()) {
                continue
            }

            // Copy or download video file to local cache with size limit & clean timeouts
            val targetFile = File(cacheDir, "reel_${reel.id}.mp4")
            val success = try {
                if (uriStr.startsWith("content://") || uriStr.startsWith("file://")) {
                    val srcUri = android.net.Uri.parse(uriStr)
                    val copied = context.contentResolver.openInputStream(srcUri)?.use { input ->
                        copyBounded(input, targetFile, MAX_SINGLE_REEL_BYTES)
                    } ?: false
                    copied
                } else if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                    val conn = (URL(uriStr).openConnection() as java.net.HttpURLConnection).apply {
                        connectTimeout = 10_000
                        readTimeout = 15_000
                        instanceFollowRedirects = true
                    }
                    try {
                        val code = conn.responseCode
                        val contentLen = conn.contentLengthLong
                        if (code in 200..299 && (contentLen <= 0 || contentLen <= MAX_SINGLE_REEL_BYTES)) {
                            conn.inputStream.use { input ->
                                copyBounded(input, targetFile, MAX_SINGLE_REEL_BYTES)
                            }
                        } else {
                            false
                        }
                    } finally {
                        conn.disconnect()
                    }
                } else {
                    val srcFile = File(uriStr)
                    if (srcFile.exists() && srcFile.length() in 1..MAX_SINGLE_REEL_BYTES) {
                        srcFile.copyTo(targetFile, overwrite = true)
                        true
                    } else false
                }
            } catch (e: Exception) {
                runCatching { targetFile.delete() }
                Log.w(TAG, "Failed to cache reel media for ${reel.id}: ${e.message}")
                false
            }

            if (success && targetFile.exists() && targetFile.length() > 0) {
                currentList.removeAll { it.id == reel.id }
                currentList.add(
                    CachedReelItem(
                        id = reel.id,
                        authorId = reel.authorId,
                        authorName = reel.authorName,
                        authorHandle = reel.authorHandle,
                        authorInitials = reel.authorInitials,
                        avatarColorHex = reel.avatarColorHex,
                        content = reel.content,
                        localFilePath = targetFile.absolutePath,
                        isVideo = reel.isVideo,
                        likeCount = reel.likeCount,
                        viewCount = reel.viewCount,
                        reelAudioLabel = reel.reelAudioLabel,
                        reelDurationLabel = reel.reelDurationLabel,
                        cachedAtMillis = nowMs
                    )
                )
                updated = true
            } else {
                runCatching { targetFile.delete() }
            }
        }

        if (updated) {
            pruneToCacheLimit(currentList)
            saveIndex(currentList)
        }
    }

    private fun copyBounded(input: java.io.InputStream, targetFile: File, maxBytes: Long): Boolean {
        val buffer = ByteArray(8 * 1024)
        var total = 0L
        FileOutputStream(targetFile).use { output ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                total += read
                if (total > maxBytes) {
                    return false
                }
                output.write(buffer, 0, read)
            }
        }
        return total > 0L
    }

    private fun pruneToCacheLimit(items: MutableList<CachedReelItem>) {
        items.sortBy { it.cachedAtMillis } // oldest first
        var totalBytes = items.sumOf { runCatching { File(it.localFilePath).length() }.getOrDefault(0L) }
        while (totalBytes > MAX_TOTAL_CACHE_BYTES && items.isNotEmpty()) {
            val oldest = items.removeAt(0)
            val file = File(oldest.localFilePath)
            val size = runCatching { file.length() }.getOrDefault(0L)
            runCatching { file.delete() }
            totalBytes -= size
        }
    }

    private fun loadIndex(): List<CachedReelItem> {
        if (!indexFile.exists()) return emptyList()
        return runCatching {
            val text = indexFile.readText()
            json.decodeFromString<List<CachedReelItem>>(text)
        }.getOrElse { emptyList() }
    }

    private fun saveIndex(items: List<CachedReelItem>) {
        runCatching {
            val text = json.encodeToString(items)
            indexFile.writeText(text)
        }
    }
}
