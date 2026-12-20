package com.example.model

import androidx.annotation.DrawableRes
import kotlinx.serialization.Serializable

enum class PresenceStatus(val label: String) {
    ONLINE("Online"),
    NEARBY("Nearby P2P"),
    OFFLINE("Offline")
}

enum class ConnectionMode(val title: String, val subtitle: String) {
    AUTO_ONLINE_CLOUD(
        title = "Online Cloud",
        subtitle = "Distant relay active via Internet"
    ),
    AUTO_NEARBY_P2P(
        title = "Nearby P2P",
        subtitle = "Offline mesh via Google Nearby Connections"
    ),
    OFFLINE_QUEUED(
        title = "Offline Queue",
        subtitle = "No Internet or nearby peer — messages queued"
    )
}

enum class NetworkOverrideMode(val label: String) {
    AUTO_DETECT("Auto Switch"),
    FORCE_ONLINE("Simulate Online"),
    FORCE_OFFLINE_NEARBY("Simulate Offline")
}

enum class MessageDeliveryChannel(val badgeText: String) {
    ONLINE_CLOUD_RELAY("Online Cloud"),
    GOOGLE_NEARBY_P2P("Nearby P2P"),
    QUEUED_OUTBOX("Queued")
}

enum class RequestDirection {
    INCOMING,
    OUTGOING
}

enum class IntegrationTier(val label: String) {
    IMPLEMENTED_PROTOTYPE("Implemented in App"),
    REQUIRES_BACKEND("Requires Cloud Backend"),
    REQUIRES_DEVICE_RADIO("Requires 2+ Physical Devices")
}

enum class PrivacyMode(val bengaliTitle: String, val englishTitle: String) {
    PRIVATE("প্রাইভেট (শুধু বন্ধু)", "Private"),
    PUBLIC("পাবলিক (সবার জন্য উন্মুক্ত)", "Public")
}

enum class ChatThreadStatus {
    ACTIVE,
    MESSAGE_REQUEST,
    BLOCKED
}

data class IntegrationCapabilityItem(
    val id: String,
    val title: String,
    val description: String,
    val tier: IntegrationTier
)

data class UserProfile(
    val id: String,
    val name: String,
    val handle: String,
    val bio: String,
    val city: String,
    val initials: String,
    val avatarSeedHue: Long,
    @DrawableRes val bannerResId: Int,
    val dpUri: String? = null,
    val privacyMode: PrivacyMode = PrivacyMode.PUBLIC,
    val viralBadgeAwarded: Boolean = false,
    val isAdmin: Boolean = false,
    val isOwner: Boolean = false
)

data class FriendUser(
    val id: String,
    val name: String,
    val handle: String,
    val bio: String,
    val initials: String,
    val avatarColorHex: Long,
    val presence: PresenceStatus,
    val mutualFriends: Int,
    val distanceLabel: String,
    val supportsNearbyMesh: Boolean
)

data class FriendRequest(
    val id: String,
    val user: FriendUser,
    val direction: RequestDirection,
    val sentTimeLabel: String,
    val note: String
)

data class BlockedUser(
    val uid: String,
    val name: String,
    val handle: String,
    val initials: String,
    val avatarColorHex: Long,
    val blockedTimeLabel: String
)

data class StoryViewer(
    val uid: String,
    val name: String,
    val initials: String,
    val viewedTimeLabel: String
)

data class Story(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorInitials: String,
    val avatarColorHex: Long,
    val caption: String,
    @DrawableRes val mediaResId: Int? = null,
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val createdAtMillis: Long,
    val expiresAtMillis: Long = createdAtMillis + TWENTY_FOUR_HOURS_MS,
    val isViewed: Boolean = false,
    val viewCount: Int = 0,
    val viewers: List<StoryViewer> = emptyList(),
    val visibility: PrivacyMode = PrivacyMode.PUBLIC
) {
    fun isExpired(nowMillis: Long): Boolean = nowMillis >= expiresAtMillis

    fun progressFraction(nowMillis: Long): Float {
        val total = (expiresAtMillis - createdAtMillis).coerceAtLeast(1L)
        val elapsed = (nowMillis - createdAtMillis).coerceIn(0L, total)
        return 1f - (elapsed.toFloat() / total.toFloat())
    }

    fun remainingTimeLabel(nowMillis: Long): String {
        val remaining = expiresAtMillis - nowMillis
        if (remaining <= 0L) return "Expired"
        val totalMinutes = remaining / 60_000L
        val hours = totalMinutes / 60L
        val minutes = totalMinutes % 60L
        return when {
            hours > 0L -> "${hours}h ${minutes}m left"
            minutes > 0L -> "${minutes}m left"
            else -> "<1m left"
        }
    }

    companion object {
        const val TWENTY_FOUR_HOURS_MS = 24L * 60L * 60L * 1000L
    }
}

data class PostComment(
    val id: String,
    val authorName: String,
    val authorInitials: String,
    val text: String,
    val timeLabel: String
)

enum class PostType {
    POST,
    REEL
}

data class Post(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val authorInitials: String,
    val avatarColorHex: Long,
    val timeLabel: String,
    val transportTag: String,
    val content: String,
    @DrawableRes val imageResId: Int? = null,
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val likeCount: Int,
    val viewCount: Int = 0,
    val isLiked: Boolean,
    val isViewedByMe: Boolean = false,
    val comments: List<PostComment>,
    val postType: PostType = PostType.POST,
    val reelAudioLabel: String? = null,
    val reelDurationLabel: String? = null,
    val visibility: PrivacyMode = PrivacyMode.PUBLIC
)

@Serializable
data class WireChatEnvelope(
    val messageId: String,
    val threadId: String,
    val senderId: String,
    val senderName: String,
    val body: String,
    val sentAtMillis: Long,
    val channelTag: String
)

data class ChatMessage(
    val id: String,
    val senderId: String,
    val isFromMe: Boolean,
    val text: String,
    val timestampLabel: String,
    val sentAtMillis: Long,
    val channel: MessageDeliveryChannel
)

data class ChatThread(
    val id: String,
    val friend: FriendUser,
    val messages: List<ChatMessage>,
    val unreadCount: Int = 0,
    val threadStatus: ChatThreadStatus = ChatThreadStatus.ACTIVE,
    val blockedByUid: String? = null,
    val isNonFriend: Boolean = false
)

data class LiveStatistics(
    val totalFriends: Int = 0,
    val totalPosts: Int = 0,
    val totalViews: Int = 0,
    val totalLikes: Int = 0,
    val totalComments: Int = 0,
    val totalReels: Int = 0,
    val totalStoryViews: Int = 0
)

data class LevelChallengeMetric(
    val key: String,
    val bengaliLabel: String,
    val englishLabel: String,
    val currentCount: Int,
    val targetCount: Int
) {
    val isCompleted: Boolean
        get() = currentCount >= targetCount

    val progressFraction: Float
        get() = if (targetCount <= 0) 0f else (currentCount.toFloat() / targetCount.toFloat()).coerceIn(0f, 1f)
}

data class CreatorLevelStatus(
    val levelNumber: Int,
    val bengaliTitle: String,
    val isUnlocked: Boolean,
    val metrics: List<LevelChallengeMetric>
) {
    val isCompleted: Boolean
        get() = metrics.all { it.isCompleted }

    val completedCount: Int
        get() = metrics.count { it.isCompleted }

    val overallProgress: Float
        get() = if (metrics.isEmpty()) 0f else metrics.map { it.progressFraction }.average().toFloat()
}

data class NearbyPeerInfo(
    val endpointId: String,
    val displayName: String,
    val handle: String,
    val isConnected: Boolean,
    val isSimulated: Boolean,
    val signalStrengthLabel: String
)

enum class CallStage(val label: String) {
    DIALING("Dialing securely..."),
    RINGING("Ringing..."),
    CONNECTED("Connected")
}

data class VoiceCallSession(
    val friend: FriendUser,
    val stage: CallStage,
    val durationSeconds: Int,
    val isMuted: Boolean,
    val isSpeakerOn: Boolean,
    val transportChannel: MessageDeliveryChannel,
    val hasMicPermission: Boolean
)
