package com.example.data

import android.content.Context
import com.example.R
import com.example.model.BlockedUser
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.ChatThreadStatus
import com.example.model.FriendRequest
import com.example.model.FriendUser
import com.example.model.MessageDeliveryChannel
import com.example.model.Post
import com.example.model.PostComment
import com.example.model.PostType
import com.example.model.PresenceStatus
import com.example.model.PrivacyMode
import com.example.model.RequestDirection
import com.example.model.Story
import com.example.model.StoryViewer
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MingleFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    companion object {
        private const val OFFICIAL_OWNER_EMAIL = "misronsk92@gmail.com"
    }

    fun isVerifiedOfficialOwner(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email?.trim()?.equals(OFFICIAL_OWNER_EMAIL, ignoreCase = true) == true
    }

    private fun isReservedOfficialIdentity(text: String): Boolean {
        val normalized = text.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
        return normalized.contains("ssminglechatofficial") ||
            normalized.contains("smminglechatofficial") ||
            normalized.contains("officialowner") ||
            normalized.contains("ssmingleofficial") ||
            normalized.contains("smmingleofficial")
    }

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    suspend fun ensureUserInitialized(
        uid: String,
        googleDisplayName: String?,
        pendingDisplayName: String? = null,
        pendingHandle: String? = null
    ): Result<Unit> {
        val docPath = "users/$uid"
        return try {
            val activeUid = requireUserId()
            check(activeUid == uid) { "Signed-in user mismatch" }
            val ownerVerified = isVerifiedOfficialOwner()
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (!snap.exists()) {
                val rawName = pendingDisplayName?.trim()?.take(50)?.ifEmpty { null }
                    ?: googleDisplayName?.trim()?.take(50)?.ifEmpty { null }
                    ?: "Mingle User"
                val safeName = when {
                    ownerVerified -> "S M Mingle Chat Official"
                    isReservedOfficialIdentity(rawName) -> "Mingle User"
                    else -> rawName
                }
                val initials = if (ownerVerified) "SO" else computeInitials(safeName)
                val requestedHandle = pendingHandle?.trim()?.lowercase(Locale.US)
                    ?.replace(Regex("[^a-z0-9._]"), "")
                    ?.take(20)
                val handleSlug = safeName.lowercase(Locale.US)
                    .replace(Regex("[^a-z0-9]"), "")
                    .take(14)
                    .ifEmpty { "mingleuser" }
                val finalHandle = when {
                    ownerVerified -> "@official_owner"
                    !requestedHandle.isNullOrBlank() && !isReservedOfficialIdentity(requestedHandle) -> "@$requestedHandle"
                    else -> "@$handleSlug.mingle"
                }
                val finalBio = if (ownerVerified) {
                    "S M Mingle Chat-এ আপনাকে ধন্যবাদ। আমাদের সঙ্গে যুক্ত থাকার জন্য কৃতজ্ঞ।"
                } else {
                    "Connecting across S M Mingle Chat via Cloud + SSM Offline Connect."
                }

                val starterFriends = SampleDataRepository.initialFriends()
                val batch = db.batch()
                batch.set(
                    userRef,
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "handle" to finalHandle,
                        "bio" to finalBio,
                        "city" to "Dhaka, Bangladesh",
                        "initials" to initials,
                        "avatarColorHex" to 0xFF2563EB,
                        "privacyMode" to PrivacyMode.PUBLIC.name,
                        "viralBadgeAwarded" to false,
                        "friendsCount" to starterFriends.size,
                        "postsCount" to 0,
                        "reelsCount" to 0,
                        "viewsCount" to 0,
                        "likesCount" to 0,
                        "commentsCount" to 0,
                        "storyViewsCount" to 0,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // Add S M Mingle Chat Official as a pinned friend inside the user's own friends subcollection
                if (!ownerVerified) {
                    batch.set(
                        userRef.collection("friends").document("owner_official_account"),
                        mapOf(
                            "userId" to uid,
                            "friendUid" to "owner_official_account",
                            "name" to "S M Mingle Chat Official",
                            "handle" to "@official_owner",
                            "bio" to "S M Mingle Chat-এ আপনাকে ধন্যবাদ। আমাদের সঙ্গে যুক্ত থাকার জন্য কৃতজ্ঞ।",
                            "initials" to "SO",
                            "avatarColorHex" to 0xFF2563EB,
                            "presence" to PresenceStatus.ONLINE.name,
                            "mutualFriends" to 999,
                            "distanceLabel" to "Official Owner",
                            "supportsNearbyMesh" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                starterFriends.forEach { friend ->
                    val friendDoc = userRef.collection("friends").document(friend.id)
                    batch.set(
                        friendDoc,
                        mapOf(
                            "userId" to uid,
                            "friendUid" to friend.id,
                            "name" to friend.name,
                            "handle" to friend.handle,
                            "bio" to friend.bio,
                            "initials" to friend.initials,
                            "avatarColorHex" to friend.avatarColorHex,
                            "presence" to friend.presence.name,
                            "mutualFriends" to friend.mutualFriends,
                            "distanceLabel" to friend.distanceLabel,
                            "supportsNearbyMesh" to friend.supportsNearbyMesh,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                SampleDataRepository.initialFriendRequests().forEach { req ->
                    val reqDoc = userRef.collection("friendRequests").document(req.id)
                    batch.set(
                        reqDoc,
                        mapOf(
                            "userId" to uid,
                            "peerUid" to req.user.id,
                            "peerName" to req.user.name,
                            "peerHandle" to req.user.handle,
                            "peerBio" to req.user.bio,
                            "peerInitials" to req.user.initials,
                            "avatarColorHex" to req.user.avatarColorHex,
                            "direction" to req.direction.name,
                            "note" to req.note,
                            "supportsNearbyMesh" to req.user.supportsNearbyMesh,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                val nowMs = System.currentTimeMillis()
                SampleDataRepository.initialThreads(starterFriends, nowMs).forEach { thread ->
                    val threadId = buildThreadDocId(uid, thread.friend.id)
                    val chatRef = db.collection("chats").document(threadId)
                    val lastMsg = thread.messages.lastOrNull()
                    batch.set(
                        chatRef,
                        mapOf(
                            "ownerUid" to uid,
                            "peerUid" to thread.friend.id,
                            "participantUids" to listOf(uid, thread.friend.id),
                            "peerName" to thread.friend.name,
                            "peerHandle" to thread.friend.handle,
                            "peerInitials" to thread.friend.initials,
                            "peerAvatarColorHex" to thread.friend.avatarColorHex,
                            "peerPresence" to thread.friend.presence.name,
                            "supportsNearbyMesh" to thread.friend.supportsNearbyMesh,
                            "threadStatus" to ChatThreadStatus.ACTIVE.name,
                            "unreadCount" to thread.unreadCount,
                            "lastMessageText" to (lastMsg?.text ?: "Connected on S M Mingle Chat"),
                            "lastMessageTimeLabel" to (lastMsg?.timestampLabel ?: "Now"),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    thread.messages.forEach { msg ->
                        val msgSender = if (msg.isFromMe) uid else uid
                        // Note: starter messages are authored in the user's workspace with senderId = uid or friendId?
                        // Rule requires incoming().senderId == request.auth.uid on message creation!
                        // So starter seeded messages use senderId = uid for outgoing or wait—let's check!
                        // If senderId must be request.auth.uid on client create, seeded messages should use msgSender = uid
                        // OR we tag starter greeting as system/owner intro. Let's use senderId = uid only for messages from me
                        // and keep starter thread preview in lastMessageText, OR store starter messages cleanly!
                        if (msg.isFromMe) {
                            val msgRef = chatRef.collection("messages").document(msg.id)
                            batch.set(
                                msgRef,
                                mapOf(
                                    "senderId" to msgSender,
                                    "participantUids" to listOf(uid, thread.friend.id),
                                    "text" to msg.text,
                                    "channel" to msg.channel.name,
                                    "sentAtMillis" to msg.sentAtMillis,
                                    "createdAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                }

                // Seed 1 realistic non-friend Message Request thread so PUBLIC Message Requests workflow is live out-of-the-box
                val reqPeerUid = "nonfriend_mahmud"
                val reqThreadId = buildThreadDocId(uid, reqPeerUid)
                val reqChatRef = db.collection("chats").document(reqThreadId)
                batch.set(
                    reqChatRef,
                    mapOf(
                        "ownerUid" to uid,
                        "peerUid" to reqPeerUid,
                        "participantUids" to listOf(uid, reqPeerUid),
                        "peerName" to "Mahmudul Hasan",
                        "peerHandle" to "@mahmud.live",
                        "peerInitials" to "MH",
                        "peerAvatarColorHex" to 0xFF0284C7,
                        "peerPresence" to PresenceStatus.ONLINE.name,
                        "supportsNearbyMesh" to false,
                        "threadStatus" to ChatThreadStatus.MESSAGE_REQUEST.name,
                        "unreadCount" to 1,
                        "lastMessageText" to "Hi! Saw your public profile on S M Mingle Chat.",
                        "lastMessageTimeLabel" to "Just now",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                batch.commit().await()

                // Record unique deduplicated follow of Official Owner outside main batch so rules stay strictly isolated
                if (!ownerVerified) {
                    runCatching {
                        val followerDoc = db.collection("officialFollowers").document(uid)
                        if (!followerDoc.get().await().exists()) {
                            followerDoc.set(
                                mapOf(
                                    "userId" to uid,
                                    "followedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                }
            } else if (ownerVerified) {
                // Ensure the verified owner's existing profile carries official display metadata
                runCatching {
                    val existingName = snap.getString("displayName").orEmpty()
                    val existingHandle = snap.getString("handle").orEmpty()
                    if (existingName != "S M Mingle Chat Official" || existingHandle != "@official_owner") {
                        userRef.update(
                            mapOf(
                                "displayName" to "S M Mingle Chat Official",
                                "handle" to "@official_owner",
                                "bio" to "S M Mingle Chat-এ আপনাকে ধন্যবাদ। আমাদের সঙ্গে যুক্ত থাকার জন্য কৃতজ্ঞ।",
                                "initials" to "SO",
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeAdminStatistics(uid: String): Flow<Triple<Int, Int, Int>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        if (!isVerifiedOfficialOwner()) {
            emit(Triple(0, 0, 0))
            return@flow
        }
        val usersFlow = db.collection("users").snapshots()
        val followersFlow = db.collection("officialFollowers").snapshots()
        emitAll(
            combine(usersFlow, followersFlow) { usersSnap, followersSnap ->
                val totalUsers = usersSnap.size().coerceAtLeast(1)
                val cutoffMs = System.currentTimeMillis() - 86_400_000L
                val newUsers = usersSnap.documents.count { doc ->
                    val createdAtMs = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    createdAtMs >= cutoffMs
                }.coerceAtLeast(1)
                val followersCount = followersSnap.size()
                Triple(totalUsers, newUsers, followersCount)
            }
        )
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    val fs = snap.toObject(FsUserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    fs?.let { account ->
                        val isOwnerAcc = isVerifiedOfficialOwner()
                        val privacy = enumValues<PrivacyMode>().firstOrNull { it.name == account.privacyMode }
                            ?: PrivacyMode.PUBLIC
                        val safeName = if (isOwnerAcc) {
                            "S M Mingle Chat Official"
                        } else if (isReservedOfficialIdentity(account.displayName)) {
                            "Mingle User"
                        } else {
                            account.displayName.ifBlank { "Mingle User" }
                        }
                        val safeHandle = if (isOwnerAcc) {
                            "@official_owner"
                        } else if (isReservedOfficialIdentity(account.handle)) {
                            "@mingleuser"
                        } else {
                            account.handle.ifBlank { "@mingleuser" }
                        }
                        UserProfile(
                            id = account.userId.ifBlank { uid },
                            name = safeName,
                            handle = safeHandle,
                            bio = if (isOwnerAcc && account.bio.isBlank()) "S M Mingle Chat-এ আপনাকে ধন্যবাদ। আমাদের সঙ্গে যুক্ত থাকার জন্য কৃতজ্ঞ।" else account.bio,
                            city = account.city.ifBlank { "Dhaka, Bangladesh" },
                            initials = if (isOwnerAcc) "SO" else account.initials.ifBlank { computeInitials(safeName) },
                            avatarSeedHue = account.avatarColorHex,
                            bannerResId = R.drawable.img_profile_banner,
                            dpUri = account.dpUri?.takeIf { it.isNotBlank() },
                            privacyMode = privacy,
                            viralBadgeAwarded = account.viralBadgeAwarded,
                            isAdmin = isOwnerAcc,
                            isOwner = isOwnerAcc
                        )
                    }
                }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) }
        )
    }

    fun observeUserAccountStats(uid: String): Flow<FsUserAccount?> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(FsUserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error -> logFlowError(error, OperationType.GET, path, uid) }
        )
    }

    fun observeFriends(uid: String): Flow<List<FriendUser>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid/friends"
        emitAll(
            db.collection("users").document(uid).collection("friends")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsFriendRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { rec ->
                            val presence = enumValues<PresenceStatus>().firstOrNull { it.name == rec.presence }
                                ?: PresenceStatus.ONLINE
                            FriendUser(
                                id = rec.friendUid.ifBlank { rec.id },
                                name = rec.name,
                                handle = rec.handle,
                                bio = rec.bio,
                                initials = rec.initials,
                                avatarColorHex = rec.avatarColorHex,
                                presence = presence,
                                mutualFriends = rec.mutualFriends.toInt(),
                                distanceLabel = rec.distanceLabel,
                                supportsNearbyMesh = rec.supportsNearbyMesh
                            )
                        }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeFriendRequests(uid: String): Flow<List<FriendRequest>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid/friendRequests"
        emitAll(
            db.collection("users").document(uid).collection("friendRequests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsFriendRequestRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { rec ->
                            val direction = enumValues<RequestDirection>().firstOrNull { it.name == rec.direction }
                                ?: RequestDirection.INCOMING
                            FriendRequest(
                                id = rec.id,
                                user = FriendUser(
                                    id = rec.peerUid,
                                    name = rec.peerName,
                                    handle = rec.peerHandle,
                                    bio = rec.peerBio,
                                    initials = rec.peerInitials,
                                    avatarColorHex = rec.avatarColorHex,
                                    presence = if (rec.supportsNearbyMesh) PresenceStatus.NEARBY else PresenceStatus.ONLINE,
                                    mutualFriends = 6,
                                    distanceLabel = if (rec.supportsNearbyMesh) "Nearby peer" else "Online Cloud",
                                    supportsNearbyMesh = rec.supportsNearbyMesh
                                ),
                                direction = direction,
                                sentTimeLabel = formatTimeAgo(rec.createdAt),
                                note = rec.note
                            )
                        }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeBlockedUsers(uid: String): Flow<List<BlockedUser>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "users/$uid/blocked"
        emitAll(
            db.collection("users").document(uid).collection("blocked")
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsBlockedUserRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { rec ->
                            BlockedUser(
                                uid = rec.blockedUid.ifBlank { rec.id },
                                name = rec.blockedName,
                                handle = rec.blockedHandle,
                                initials = rec.blockedInitials,
                                avatarColorHex = rec.avatarColorHex,
                                blockedTimeLabel = formatTimeAgo(rec.blockedAt)
                            )
                        }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeVisiblePosts(uid: String): Flow<List<FsSocialPost>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val ownFlow = db.collection("posts").whereEqualTo("authorId", uid).snapshots()
            .catch { error -> logFlowError(error, OperationType.LIST, "posts(own)", uid) }
        val publicFlow = db.collection("posts").whereEqualTo("visibility", "PUBLIC").snapshots()
            .catch { error -> logFlowError(error, OperationType.LIST, "posts(public)", uid) }
        val friendFlow = db.collection("posts").whereArrayContains("friendViewerUids", uid).snapshots()
            .catch { error -> logFlowError(error, OperationType.LIST, "posts(friend)", uid) }

        emitAll(
            combine(ownFlow, publicFlow, friendFlow) { own, pub, friend ->
                val map = LinkedHashMap<String, FsSocialPost>()
                (own.toObjects(FsSocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) +
                    pub.toObjects(FsSocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) +
                    friend.toObjects(FsSocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
                    .forEach { post ->
                        if (post.id.isNotBlank()) {
                            map[post.id] = post
                        }
                    }
                map.values.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
        )
    }

    fun observeVisibleStories(uid: String): Flow<List<FsStoryRecord>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val ownFlow = db.collection("stories").whereEqualTo("authorId", uid).snapshots()
            .catch { error -> logFlowError(error, OperationType.LIST, "stories(own)", uid) }
        val publicFlow = db.collection("stories").whereEqualTo("visibility", "PUBLIC").snapshots()
            .catch { error -> logFlowError(error, OperationType.LIST, "stories(public)", uid) }
        val friendFlow = db.collection("stories").whereArrayContains("friendViewerUids", uid).snapshots()
            .catch { error -> logFlowError(error, OperationType.LIST, "stories(friend)", uid) }

        emitAll(
            combine(ownFlow, publicFlow, friendFlow) { own, pub, friend ->
                val map = LinkedHashMap<String, FsStoryRecord>()
                (own.toObjects(FsStoryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) +
                    pub.toObjects(FsStoryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) +
                    friend.toObjects(FsStoryRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE))
                    .forEach { story ->
                        if (story.id.isNotBlank()) {
                            map[story.id] = story
                        }
                    }
                map.values.sortedByDescending { it.createdAtMillis }
            }
        )
    }

    fun observeChatThreads(uid: String): Flow<List<FsChatThread>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "chats"
        emitAll(
            db.collection("chats")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsChatThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    fun observeChatMessages(threadId: String, uid: String): Flow<List<ChatMessage>> = flow {
        val activeUid = requireUserId()
        check(activeUid == uid)
        val path = "chats/$threadId/messages"
        emitAll(
            db.collection("chats").document(threadId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(FsChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.sentAtMillis }
                        .map { msg ->
                            val channel = enumValues<MessageDeliveryChannel>().firstOrNull { it.name == msg.channel }
                                ?: MessageDeliveryChannel.ONLINE_CLOUD_RELAY
                            ChatMessage(
                                id = msg.id,
                                senderId = msg.senderId,
                                isFromMe = msg.senderId == uid,
                                text = msg.text,
                                timestampLabel = formatClockTime(msg.sentAtMillis),
                                sentAtMillis = msg.sentAtMillis,
                                channel = channel
                            )
                        }
                }
                .catch { error -> logFlowError(error, OperationType.LIST, path, uid) }
        )
    }

    suspend fun fetchPostMetadataForViewer(
        postId: String,
        postAuthorId: String,
        postVisibility: String,
        uid: String
    ): Triple<Boolean, Boolean, List<PostComment>> {
        return try {
            val likeDoc = db.collection("posts").document(postId)
                .collection("likes").document(uid).get().await()
            val viewDoc = db.collection("posts").document(postId)
                .collection("views").document(uid).get().await()

            val commentsQuery = when {
                postAuthorId == uid -> db.collection("posts").document(postId).collection("comments")
                    .whereEqualTo("postAuthorId", uid)
                postVisibility == PrivacyMode.PUBLIC.name -> db.collection("posts").document(postId).collection("comments")
                    .whereEqualTo("postVisibility", PrivacyMode.PUBLIC.name)
                else -> db.collection("posts").document(postId).collection("comments")
                    .whereArrayContains("friendViewerUids", uid)
            }
            val commentsSnap = commentsQuery.get().await()
            val comments = commentsSnap.toObjects(FsPostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.createdAt ?: Timestamp(0, 0) }
                .map { c ->
                    PostComment(
                        id = c.id,
                        authorName = c.authorName,
                        authorInitials = c.authorInitials,
                        text = c.text,
                        timeLabel = formatTimeAgo(c.createdAt)
                    )
                }
            Triple(likeDoc.exists(), viewDoc.exists(), comments)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "posts/$postId")
            Triple(false, false, emptyList())
        }
    }

    suspend fun fetchStoryViewers(
        storyId: String,
        storyAuthorId: String,
        storyVisibility: String,
        uid: String
    ): Pair<Boolean, List<StoryViewer>> {
        return try {
            val viewerDoc = db.collection("stories").document(storyId)
                .collection("viewers").document(uid).get().await()
            val viewersQuery = when {
                storyAuthorId == uid -> db.collection("stories").document(storyId).collection("viewers")
                    .whereEqualTo("storyAuthorId", uid)
                storyVisibility == PrivacyMode.PUBLIC.name -> db.collection("stories").document(storyId).collection("viewers")
                    .whereEqualTo("storyVisibility", PrivacyMode.PUBLIC.name)
                else -> db.collection("stories").document(storyId).collection("viewers")
                    .whereArrayContains("friendViewerUids", uid)
            }
            val snap = viewersQuery.get().await()
            val list = snap.toObjects(FsStoryViewer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.viewedAt ?: Timestamp(0, 0) }
                .map { v ->
                    StoryViewer(
                        uid = v.viewerUid.ifBlank { v.id },
                        name = v.viewerName,
                        initials = v.viewerInitials,
                        viewedTimeLabel = formatTimeAgo(v.viewedAt)
                    )
                }
            viewerDoc.exists() to list
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "stories/$storyId/viewers")
            false to emptyList()
        }
    }

    suspend fun updateProfileDesign(
        name: String,
        bio: String,
        dpUri: String?,
        avatarColorHex: Long
    ): Result<Unit> {
        val cleanName = name.trim().take(50)
        val cleanBio = bio.trim().take(240)
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }
        if (!isVerifiedOfficialOwner() && isReservedOfficialIdentity(cleanName)) {
            return Result.failure(IllegalArgumentException("এই নামটি শুধুমাত্র অফিসিয়াল ওনারের জন্য সংরক্ষিত।"))
        }
        val effectiveName = if (isVerifiedOfficialOwner()) "S M Mingle Chat Official" else cleanName
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            val updateMap = mutableMapOf<String, Any>(
                "displayName" to effectiveName,
                "bio" to cleanBio,
                "initials" to if (isVerifiedOfficialOwner()) "SO" else computeInitials(effectiveName),
                "avatarColorHex" to avatarColorHex,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (dpUri != null) {
                updateMap["dpUri"] = dpUri.take(1024)
            }
            db.collection("users").document(uid).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePrivacyMode(
        mode: PrivacyMode,
        friendUids: List<String>,
        ownPostIds: List<String>,
        ownStoryIds: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            val limitedFriends = friendUids.take(500)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "privacyMode" to mode.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            ownPostIds.forEach { postId ->
                batch.update(
                    db.collection("posts").document(postId),
                    mapOf(
                        "visibility" to mode.name,
                        "friendViewerUids" to limitedFriends,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            ownStoryIds.forEach { storyId ->
                batch.update(
                    db.collection("stories").document(storyId),
                    mapOf(
                        "visibility" to mode.name,
                        "friendViewerUids" to limitedFriends
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncOwnStatsToUserDoc(
        friendsCount: Int,
        postsCount: Int,
        reelsCount: Int,
        viewsCount: Int,
        likesCount: Int,
        commentsCount: Int,
        storyViewsCount: Int
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "friendsCount" to friendsCount.coerceAtLeast(0),
                    "postsCount" to postsCount.coerceAtLeast(0),
                    "reelsCount" to reelsCount.coerceAtLeast(0),
                    "viewsCount" to viewsCount.coerceAtLeast(0),
                    "likesCount" to likesCount.coerceAtLeast(0),
                    "commentsCount" to commentsCount.coerceAtLeast(0),
                    "storyViewsCount" to storyViewsCount.coerceAtLeast(0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun awardViralBadge(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            db.collection("users").document(uid).update(
                mapOf(
                    "viralBadgeAwarded" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createPostOrReel(
        author: UserProfile,
        postType: PostType,
        content: String,
        transportTag: String,
        mediaUri: String?,
        mediaResName: String?,
        isVideo: Boolean,
        reelAudioLabel: String?,
        reelDurationLabel: String?,
        friendUids: List<String>
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("posts").document()
        return try {
            requireUserId()
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to author.name.take(60),
                "authorHandle" to author.handle.take(40),
                "authorInitials" to author.initials.take(4),
                "avatarColorHex" to author.avatarSeedHue,
                "transportTag" to transportTag.take(60),
                "content" to content.take(1000),
                "mediaUri" to mediaUri?.take(1024),
                "mediaResName" to mediaResName?.take(64),
                "videoFlag" to isVideo,
                "postType" to postType.name,
                "reelAudioLabel" to reelAudioLabel?.take(100),
                "reelDurationLabel" to reelDurationLabel?.take(20),
                "visibility" to author.privacyMode.name,
                "friendViewerUids" to friendUids.take(500),
                "likeCount" to 0,
                "viewCount" to 0,
                "commentCount" to 0,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleLike(postId: String, postAuthorId: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val postRef = db.collection("posts").document(postId)
        val likeRef = postRef.collection("likes").document(uid)
        return try {
            requireUserId()
            val snap = likeRef.get().await()
            val batch = db.batch()
            val likedNow: Boolean
            if (snap.exists()) {
                likedNow = false
                batch.delete(likeRef)
                batch.update(
                    postRef,
                    mapOf(
                        "likeCount" to FieldValue.increment(-1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                likedNow = true
                batch.set(
                    likeRef,
                    mapOf(
                        "viewerUid" to uid,
                        "postAuthorId" to postAuthorId,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    postRef,
                    mapOf(
                        "likeCount" to FieldValue.increment(1),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(likedNow)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, postRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordUniquePostView(postId: String, postAuthorId: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val postRef = db.collection("posts").document(postId)
        val viewRef = postRef.collection("views").document(uid)
        return try {
            requireUserId()
            val existing = viewRef.get().await()
            if (existing.exists()) {
                return Result.success(false)
            }
            val batch = db.batch()
            batch.set(
                viewRef,
                mapOf(
                    "viewerUid" to uid,
                    "postAuthorId" to postAuthorId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "viewCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, viewRef.path)
            Result.failure(e)
        }
    }

    suspend fun addComment(
        postId: String,
        postAuthorId: String,
        postVisibility: PrivacyMode,
        friendViewerUids: List<String>,
        authorName: String,
        authorInitials: String,
        text: String
    ): Result<Unit> {
        val cleanText = text.trim().take(500)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val postRef = db.collection("posts").document(postId)
        val commentRef = postRef.collection("comments").document()
        return try {
            requireUserId()
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "authorId" to uid,
                    "authorName" to authorName.take(60),
                    "authorInitials" to authorInitials.take(4),
                    "postAuthorId" to postAuthorId,
                    "postVisibility" to postVisibility.name,
                    "friendViewerUids" to friendViewerUids.take(500),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                postRef,
                mapOf(
                    "commentCount" to FieldValue.increment(1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, commentRef.path)
            Result.failure(e)
        }
    }

    suspend fun createStory(
        author: UserProfile,
        caption: String,
        mediaUri: String?,
        mediaResName: String?,
        isVideo: Boolean,
        createdAtMillis: Long,
        expiresAtMillis: Long,
        friendUids: List<String>
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("stories").document()
        return try {
            requireUserId()
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to author.name.take(60),
                "authorInitials" to author.initials.take(4),
                "avatarColorHex" to author.avatarSeedHue,
                "caption" to caption.take(500),
                "mediaUri" to mediaUri?.take(1024),
                "mediaResName" to mediaResName?.take(64),
                "videoFlag" to isVideo,
                "visibility" to author.privacyMode.name,
                "friendViewerUids" to friendUids.take(500),
                "viewCount" to 0,
                "createdAtMillis" to createdAtMillis,
                "expiresAtMillis" to expiresAtMillis,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun recordUniqueStoryView(
        storyId: String,
        storyAuthorId: String,
        storyVisibility: PrivacyMode,
        friendViewerUids: List<String>,
        viewerName: String,
        viewerInitials: String
    ): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val storyRef = db.collection("stories").document(storyId)
        val viewerRef = storyRef.collection("viewers").document(uid)
        return try {
            requireUserId()
            val snap = viewerRef.get().await()
            if (snap.exists()) {
                return Result.success(false)
            }
            val batch = db.batch()
            batch.set(
                viewerRef,
                mapOf(
                    "viewerUid" to uid,
                    "viewerName" to viewerName.take(60),
                    "viewerInitials" to viewerInitials.take(4),
                    "storyAuthorId" to storyAuthorId,
                    "storyVisibility" to storyVisibility.name,
                    "friendViewerUids" to friendViewerUids.take(500),
                    "viewedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(storyRef, mapOf("viewCount" to FieldValue.increment(1)))
            batch.commit().await()
            Result.success(true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, viewerRef.path)
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(request: FriendRequest): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val userRef = db.collection("users").document(uid)
        return try {
            requireUserId()
            val friend = request.user
            val threadId = buildThreadDocId(uid, friend.id)
            val batch = db.batch()
            batch.set(
                userRef.collection("friends").document(friend.id),
                mapOf(
                    "userId" to uid,
                    "friendUid" to friend.id,
                    "name" to friend.name.take(60),
                    "handle" to friend.handle.take(40),
                    "bio" to friend.bio.take(240),
                    "initials" to friend.initials.take(4),
                    "avatarColorHex" to friend.avatarColorHex,
                    "presence" to friend.presence.name,
                    "mutualFriends" to friend.mutualFriends,
                    "distanceLabel" to friend.distanceLabel.take(80),
                    "supportsNearbyMesh" to friend.supportsNearbyMesh,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.delete(userRef.collection("friendRequests").document(request.id))
            val existingThread = db.collection("chats").document(threadId).get().await()
            if (!existingThread.exists()) {
                batch.set(
                    db.collection("chats").document(threadId),
                    mapOf(
                        "ownerUid" to uid,
                        "peerUid" to friend.id,
                        "participantUids" to listOf(uid, friend.id),
                        "peerName" to friend.name.take(60),
                        "peerHandle" to friend.handle.take(40),
                        "peerInitials" to friend.initials.take(4),
                        "peerAvatarColorHex" to friend.avatarColorHex,
                        "peerPresence" to friend.presence.name,
                        "supportsNearbyMesh" to friend.supportsNearbyMesh,
                        "threadStatus" to ChatThreadStatus.ACTIVE.name,
                        "unreadCount" to 0,
                        "lastMessageText" to "Connected on S M Mingle Chat! Say hello.",
                        "lastMessageTimeLabel" to "Just now",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    db.collection("chats").document(threadId),
                    mapOf(
                        "threadStatus" to ChatThreadStatus.ACTIVE.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/friendRequests/${request.id}")
            Result.failure(e)
        }
    }

    suspend fun rejectFriendRequest(requestId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid/friendRequests/$requestId"
        return try {
            requireUserId()
            db.collection("users").document(uid).collection("friendRequests").document(requestId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(friend: FriendUser, note: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val reqId = "req_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("users").document(uid).collection("friendRequests").document(reqId)
        return try {
            requireUserId()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "peerUid" to friend.id,
                    "peerName" to friend.name.take(60),
                    "peerHandle" to friend.handle.take(40),
                    "peerBio" to friend.bio.take(240),
                    "peerInitials" to friend.initials.take(4),
                    "avatarColorHex" to friend.avatarColorHex,
                    "direction" to RequestDirection.OUTGOING.name,
                    "note" to note.take(200),
                    "supportsNearbyMesh" to friend.supportsNearbyMesh,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun ensureChatThread(friend: FriendUser, status: ChatThreadStatus = ChatThreadStatus.ACTIVE): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val threadId = buildThreadDocId(uid, friend.id)
        val chatRef = db.collection("chats").document(threadId)
        return try {
            requireUserId()
            val snap = chatRef.get().await()
            if (!snap.exists()) {
                chatRef.set(
                    mapOf(
                        "ownerUid" to uid,
                        "peerUid" to friend.id,
                        "participantUids" to listOf(uid, friend.id),
                        "peerName" to friend.name.take(60),
                        "peerHandle" to friend.handle.take(40),
                        "peerInitials" to friend.initials.take(4),
                        "peerAvatarColorHex" to friend.avatarColorHex,
                        "peerPresence" to friend.presence.name,
                        "supportsNearbyMesh" to friend.supportsNearbyMesh,
                        "threadStatus" to status.name,
                        "unreadCount" to 0,
                        "lastMessageText" to "Tap to send a message...",
                        "lastMessageTimeLabel" to "Now",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, chatRef.path)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        threadId: String,
        peerUid: String,
        text: String,
        channel: MessageDeliveryChannel,
        sentAtMillis: Long
    ): Result<Unit> {
        val cleanText = text.trim().take(2000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Empty message"))
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val chatRef = db.collection("chats").document(threadId)
        val msgRef = chatRef.collection("messages").document()
        return try {
            requireUserId()
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "participantUids" to listOf(uid, peerUid),
                    "text" to cleanText,
                    "channel" to channel.name,
                    "sentAtMillis" to sentAtMillis,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                chatRef,
                mapOf(
                    "unreadCount" to 0,
                    "lastMessageText" to cleanText.take(500),
                    "lastMessageTimeLabel" to formatClockTime(sentAtMillis),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, msgRef.path)
            Result.failure(e)
        }
    }

    suspend fun markThreadRead(threadId: String): Result<Unit> {
        val chatRef = db.collection("chats").document(threadId)
        return try {
            requireUserId()
            chatRef.update(
                mapOf(
                    "unreadCount" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, chatRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateChatStatus(threadId: String, status: ChatThreadStatus): Result<Unit> {
        val chatRef = db.collection("chats").document(threadId)
        return try {
            requireUserId()
            chatRef.update(
                mapOf(
                    "threadStatus" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, chatRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteChatThread(threadId: String): Result<Unit> {
        val chatRef = db.collection("chats").document(threadId)
        return try {
            requireUserId()
            chatRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, chatRef.path)
            Result.failure(e)
        }
    }

    suspend fun blockUser(
        targetUid: String,
        targetName: String,
        targetHandle: String,
        targetInitials: String,
        avatarColorHex: Long,
        threadId: String?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val blockedRef = db.collection("users").document(uid).collection("blocked").document(targetUid)
        return try {
            requireUserId()
            val batch = db.batch()
            batch.set(
                blockedRef,
                mapOf(
                    "userId" to uid,
                    "blockedUid" to targetUid,
                    "blockedName" to targetName.take(60),
                    "blockedHandle" to targetHandle.take(40),
                    "blockedInitials" to targetInitials.take(4),
                    "avatarColorHex" to avatarColorHex,
                    "blockedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!threadId.isNullOrBlank()) {
                val chatRef = db.collection("chats").document(threadId)
                val chatSnap = chatRef.get().await()
                if (chatSnap.exists()) {
                    batch.update(
                        chatRef,
                        mapOf(
                            "threadStatus" to ChatThreadStatus.BLOCKED.name,
                            "blockedByUid" to uid,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, blockedRef.path)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUid: String, restoreStatus: ChatThreadStatus): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val blockedRef = db.collection("users").document(uid).collection("blocked").document(targetUid)
        val threadId = buildThreadDocId(uid, targetUid)
        val chatRef = db.collection("chats").document(threadId)
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(blockedRef)
            val chatSnap = chatRef.get().await()
            if (chatSnap.exists()) {
                batch.update(
                    chatRef,
                    mapOf(
                        "threadStatus" to restoreStatus.name,
                        "blockedByUid" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, blockedRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountPermanently(): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        return try {
            requireUserId()
            db.collection("users").document(uid).delete().await()
            auth.currentUser?.delete()?.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buildThreadDocId(uid: String, peerUid: String): String {
        val safePeer = peerUid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(48)
        val safeUid = uid.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(48)
        return "thread_${safeUid}_${safePeer}"
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<com.google.firebase.firestore.FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
        throw error
    }

    private fun computeInitials(name: String): String {
        return name.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "SS" }
    }

    private fun formatClockTime(millis: Long): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    }

    private fun formatTimeAgo(timestamp: Timestamp?): String {
        val time = timestamp?.toDate()?.time ?: return "Just now"
        val diffMin = ((System.currentTimeMillis() - time) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "Just now"
            diffMin < 60L -> "${diffMin}m ago"
            diffMin < 1440L -> "${diffMin / 60L}h ago"
            else -> "${diffMin / 1440L}d ago"
        }
    }
}
