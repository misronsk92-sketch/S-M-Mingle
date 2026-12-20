package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class FsUserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val handle: String = "",
    val bio: String = "",
    val city: String = "",
    val initials: String = "SS",
    val avatarColorHex: Long = 0xFF2563EB,
    val dpUri: String? = null,
    val privacyMode: String = "PUBLIC",
    val viralBadgeAwarded: Boolean = false,
    val isAdmin: Boolean = false,
    val isOwner: Boolean = false,
    val friendsCount: Long = 0L,
    val postsCount: Long = 0L,
    val reelsCount: Long = 0L,
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val storyViewsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsFriendRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val friendUid: String = "",
    val name: String = "",
    val handle: String = "",
    val bio: String = "",
    val initials: String = "",
    val avatarColorHex: Long = 0xFF1D4ED8,
    val presence: String = "ONLINE",
    val mutualFriends: Long = 0L,
    val distanceLabel: String = "",
    val supportsNearbyMesh: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsFriendRequestRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val peerUid: String = "",
    val peerName: String = "",
    val peerHandle: String = "",
    val peerBio: String = "",
    val peerInitials: String = "",
    val avatarColorHex: Long = 0xFF1D4ED8,
    val direction: String = "INCOMING",
    val note: String = "",
    val supportsNearbyMesh: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsBlockedUserRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blockedUid: String = "",
    val blockedName: String = "",
    val blockedHandle: String = "",
    val blockedInitials: String = "",
    val avatarColorHex: Long = 0xFF2563EB,
    @ServerTimestamp val blockedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsSocialPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorHandle: String = "",
    val authorInitials: String = "",
    val avatarColorHex: Long = 0xFF2563EB,
    val transportTag: String = "Online Cloud",
    val content: String = "",
    val mediaUri: String? = null,
    val mediaResName: String? = null,
    val videoFlag: Boolean = false,
    val postType: String = "POST",
    val reelAudioLabel: String? = null,
    val reelDurationLabel: String? = null,
    val visibility: String = "PUBLIC",
    val friendViewerUids: List<String> = emptyList(),
    val likeCount: Long = 0L,
    val viewCount: Long = 0L,
    val commentCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsPostComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorInitials: String = "",
    val postAuthorId: String = "",
    val postVisibility: String = "PUBLIC",
    val friendViewerUids: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsStoryRecord(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorInitials: String = "",
    val avatarColorHex: Long = 0xFF2563EB,
    val caption: String = "",
    val mediaUri: String? = null,
    val mediaResName: String? = null,
    val videoFlag: Boolean = false,
    val visibility: String = "PUBLIC",
    val friendViewerUids: List<String> = emptyList(),
    val viewCount: Long = 0L,
    val createdAtMillis: Long = 0L,
    val expiresAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsStoryViewer(
    @DocumentId val id: String = "",
    val viewerUid: String = "",
    val viewerName: String = "",
    val viewerInitials: String = "",
    val storyAuthorId: String = "",
    val storyVisibility: String = "PUBLIC",
    val friendViewerUids: List<String> = emptyList(),
    @ServerTimestamp val viewedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsChatThread(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val peerUid: String = "",
    val participantUids: List<String> = emptyList(),
    val peerName: String = "",
    val peerHandle: String = "",
    val peerInitials: String = "",
    val peerAvatarColorHex: Long = 0xFF1D4ED8,
    val peerPresence: String = "ONLINE",
    val supportsNearbyMesh: Boolean = false,
    val threadStatus: String = "ACTIVE",
    val blockedByUid: String? = null,
    val unreadCount: Long = 0L,
    val lastMessageText: String = "",
    val lastMessageTimeLabel: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    val channel: String = "ONLINE_CLOUD_RELAY",
    val sentAtMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
