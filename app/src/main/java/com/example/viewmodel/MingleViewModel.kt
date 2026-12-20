package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.FsChatThread
import com.example.data.FsSocialPost
import com.example.data.FsStoryRecord
import com.example.data.MingleFirestoreRepository
import com.example.data.SampleDataRepository
import com.example.model.BlockedUser
import com.example.model.CallStage
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.ChatThreadStatus
import com.example.model.ConnectionMode
import com.example.model.CreatorLevelStatus
import com.example.model.FriendRequest
import com.example.model.FriendUser
import com.example.model.IntegrationCapabilityItem
import com.example.model.LevelChallengeMetric
import com.example.model.LiveStatistics
import com.example.model.MessageDeliveryChannel
import com.example.model.NearbyPeerInfo
import com.example.model.NetworkOverrideMode
import com.example.model.Post
import com.example.model.PostComment
import com.example.model.PostType
import com.example.model.PresenceStatus
import com.example.model.PrivacyMode
import com.example.model.RequestDirection
import com.example.model.Story
import com.example.model.StoryViewer
import com.example.model.UserProfile
import com.example.model.VoiceCallSession
import com.example.model.WireChatEnvelope
import com.example.media.ReelsSmartOfflineCacheManager
import com.example.network.GoogleNearbyConnectionsGateway
import com.example.network.NearbyConnectionsGateway
import com.example.network.NearbyPermissionsHelper
import com.example.network.NetworkMonitor
import com.example.network.PrototypeNearbySimulator
import com.example.network.PrototypeOnlineRelayGateway
import com.example.ui.screens.KEY_PENDING_HANDLE
import com.example.ui.screens.KEY_PENDING_NAME
import com.example.ui.screens.ONBOARDING_PREFS_NAME
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val VM_TAG = "MingleViewModel"

data class PendingOutboxItem(
    val threadId: String,
    val messageId: String,
    val envelope: WireChatEnvelope
)

data class ConnectionArchitectureState(
    val osInternetAvailable: Boolean = true,
    val osTransportLabel: String = "Wi-Fi",
    val overrideMode: NetworkOverrideMode = NetworkOverrideMode.AUTO_DETECT,
    val activeMode: ConnectionMode = ConnectionMode.AUTO_ONLINE_CLOUD,
    val useRealNearbyHardware: Boolean = false,
    val hasNearbyPermissions: Boolean = false,
    val isNearbyScanning: Boolean = false,
    val nearbyPeers: List<NearbyPeerInfo> = emptyList(),
    val queuedOutboxCount: Int = 0,
    val lastArchitectureEvent: String = "Auto-routing ready via Online Cloud"
)

data class MingleUiState(
    val currentUser: UserProfile = SampleDataRepository.currentUser(),
    val isInitializingAccount: Boolean = true,
    val dbErrorMessage: String? = null,
    val nowMillis: Long = System.currentTimeMillis(),
    val allStories: List<Story> = emptyList(),
    val activeStories: List<Story> = emptyList(),
    val expiredStoriesCount: Int = 0,
    val posts: List<Post> = emptyList(),
    val friends: List<FriendUser> = emptyList(),
    val friendRequests: List<FriendRequest> = emptyList(),
    val blockedUsers: List<BlockedUser> = emptyList(),
    val chatThreads: List<ChatThread> = emptyList(),
    val activeVoiceCall: VoiceCallSession? = null,
    val connectionState: ConnectionArchitectureState = ConnectionArchitectureState(),
    val integrationItems: List<IntegrationCapabilityItem> = SampleDataRepository.integrationArchitectureItems(),
    val liveStatistics: LiveStatistics = LiveStatistics(),
    val creatorLevels: List<CreatorLevelStatus> = buildLevelsFromStats(LiveStatistics()),
    val isPublishingContent: Boolean = false,
    val isSavingSettings: Boolean = false,
    val publishError: String? = null,
    val statusBannerMessage: String? = null,
    val adminTotalUsers: Int = 1,
    val adminNewUsersCount: Int = 1,
    val adminOfficialFollowersCount: Int = 0
) {
    val incomingRequestsCount: Int
        get() = friendRequests.count { it.direction == RequestDirection.INCOMING }

    val messageRequestsCount: Int
        get() = chatThreads.count {
            it.threadStatus == ChatThreadStatus.MESSAGE_REQUEST &&
                currentUser.privacyMode == PrivacyMode.PUBLIC
        }

    val isViralUnlocked: Boolean
        get() = creatorLevels.lastOrNull()?.isCompleted == true
}

fun buildLevelsFromStats(stats: LiveStatistics): List<CreatorLevelStatus> {
    val level1 = CreatorLevelStatus(
        levelNumber = 1,
        bengaliTitle = "লেভেল ১",
        isUnlocked = true,
        metrics = listOf(
            LevelChallengeMetric("friends", "বন্ধু", "Friends", stats.totalFriends, 2_000),
            LevelChallengeMetric("views", "ভিউ", "Views", stats.totalViews, 10_000),
            LevelChallengeMetric("likes", "লাইক", "Likes", stats.totalLikes, 1_000),
            LevelChallengeMetric("comments", "কমেন্ট", "Comments", stats.totalComments, 500)
        )
    )
    val level2 = CreatorLevelStatus(
        levelNumber = 2,
        bengaliTitle = "লেভেল ২",
        isUnlocked = level1.isCompleted,
        metrics = listOf(
            LevelChallengeMetric("friends", "বন্ধু", "Friends", stats.totalFriends, 6_000),
            LevelChallengeMetric("views", "ভিউ", "Views", stats.totalViews, 25_000),
            LevelChallengeMetric("likes", "লাইক", "Likes", stats.totalLikes, 3_000),
            LevelChallengeMetric("comments", "কমেন্ট", "Comments", stats.totalComments, 1_000)
        )
    )
    val level3 = CreatorLevelStatus(
        levelNumber = 3,
        bengaliTitle = "লেভেল ৩",
        isUnlocked = level1.isCompleted && level2.isCompleted,
        metrics = listOf(
            LevelChallengeMetric("friends", "বন্ধু", "Friends", stats.totalFriends, 10_000),
            LevelChallengeMetric("views", "ভিউ", "Views", stats.totalViews, 50_000),
            LevelChallengeMetric("likes", "লাইক", "Likes", stats.totalLikes, 5_000),
            LevelChallengeMetric("comments", "কমেন্ট", "Comments", stats.totalComments, 2_000)
        )
    )
    return listOf(level1, level2, level3)
}

class MingleViewModel(
    private val appContext: Context,
    private val repository: MingleFirestoreRepository,
    private val currentUserId: String,
    private val initialDisplayName: String?
) : ViewModel() {

    private val networkMonitor = NetworkMonitor(appContext)
    private val onlineRelay = PrototypeOnlineRelayGateway()
    private val prototypeNearby = PrototypeNearbySimulator(viewModelScope)
    private val hardwareNearby = GoogleNearbyConnectionsGateway(appContext)
    private val reelsOfflineCacheManager = ReelsSmartOfflineCacheManager(appContext)

    private val pendingOutbox = mutableListOf<PendingOutboxItem>()
    private var callTimerJob: Job? = null
    private var activeThreadMessagesJob: Job? = null
    private var activeThreadIdObserved: String? = null
    private var reelsCacheJob: Job? = null
    private var hasAutoStartedMeshOnWifi: Boolean = false

    private val viewedSessionPostIds = mutableSetOf<String>()
    private val samplePostsState = MutableStateFlow(
        SampleDataRepository.initialPosts().filter { it.authorId != "user_me" }
    )
    private val sampleStoriesState = MutableStateFlow(
        SampleDataRepository.initialStories(System.currentTimeMillis())
    )
    private val firestorePostsRaw = MutableStateFlow<List<FsSocialPost>>(emptyList())
    private val firestoreStoriesRaw = MutableStateFlow<List<FsStoryRecord>>(emptyList())
    private val postMetaCache = MutableStateFlow<Map<String, Triple<Boolean, Boolean, List<PostComment>>>>(emptyMap())
    private val storyViewerCache = MutableStateFlow<Map<String, Pair<Boolean, List<StoryViewer>>>>(emptyMap())
    private val firestoreThreadsRaw = MutableStateFlow<List<FsChatThread>>(emptyList())
    private val threadMessagesMap = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())

    private var rawFriendsList: List<FriendUser> = emptyList()
    private var blockedUidSet: Set<String> = emptySet()
    private var lastSyncedStatsSignature: String = ""

    private val _uiState = MutableStateFlow(
        MingleUiState(
            currentUser = SampleDataRepository.currentUser().copy(
                id = currentUserId,
                name = if (repository.isVerifiedOfficialOwner()) "S M Mingle Chat Official" else (initialDisplayName?.ifBlank { "Mingle User" } ?: "Mingle User"),
                handle = if (repository.isVerifiedOfficialOwner()) "@official_owner" else "@mingleuser",
                initials = if (repository.isVerifiedOfficialOwner()) "SO" else "MU",
                isOwner = repository.isVerifiedOfficialOwner(),
                isAdmin = repository.isVerifiedOfficialOwner()
            ),
            connectionState = ConnectionArchitectureState(
                osInternetAvailable = networkMonitor.isInternetAvailable.value,
                osTransportLabel = networkMonitor.networkTypeLabel.value,
                hasNearbyPermissions = NearbyPermissionsHelper.hasAllPermissions(appContext),
                nearbyPeers = prototypeNearby.discoveredPeers.value
            )
        )
    )
    val uiState: StateFlow<MingleUiState> = _uiState.asStateFlow()

    init {
        networkMonitor.start()
        observeConnectivityAndGateways()
        startStoryExpirationTicker()
        initializeAndObserveFirestore()
    }

    private fun initializeAndObserveFirestore() {
        viewModelScope.launch {
            val prefs = appContext.getSharedPreferences(ONBOARDING_PREFS_NAME, Context.MODE_PRIVATE)
            val pendingName = prefs.getString(KEY_PENDING_NAME, null)
            val pendingHandle = prefs.getString(KEY_PENDING_HANDLE, null)
            if (pendingName != null || pendingHandle != null) {
                prefs.edit().clear().apply()
            }

            val initResult = repository.ensureUserInitialized(
                uid = currentUserId,
                googleDisplayName = initialDisplayName,
                pendingDisplayName = pendingName,
                pendingHandle = pendingHandle
            )
            initResult.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isInitializingAccount = false,
                        dbErrorMessage = error.localizedMessage ?: "Failed to connect to database"
                    )
                }
            }
            _uiState.update { it.copy(isInitializingAccount = false) }
            startFirestoreObservers()
        }
    }

    private fun startFirestoreObservers() {
        viewModelScope.launch {
            repository.observeAdminStatistics(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("adminStats", error) }
                .collect { (total, newCount, followers) ->
                    _uiState.update {
                        it.copy(
                            adminTotalUsers = total,
                            adminNewUsersCount = newCount,
                            adminOfficialFollowersCount = followers
                        )
                    }
                }
        }

        viewModelScope.launch {
            repository.observeUserProfile(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("profile", error) }
                .collect { profile ->
                    if (profile != null) {
                        _uiState.update { it.copy(currentUser = profile, dbErrorMessage = null) }
                        rebuildThreads()
                    }
                }
        }

        viewModelScope.launch {
            repository.observeFriends(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("friends", error) }
                .collect { list ->
                    rawFriendsList = list
                    rebuildFriendsAndStats()
                    rebuildThreads()
                }
        }

        viewModelScope.launch {
            repository.observeFriendRequests(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("friendRequests", error) }
                .collect { requests ->
                    val filtered = requests.filterNot { it.user.id in blockedUidSet }
                    _uiState.update { it.copy(friendRequests = filtered) }
                }
        }

        viewModelScope.launch {
            repository.observeBlockedUsers(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("blocked", error) }
                .collect { blocked ->
                    blockedUidSet = blocked.map { it.uid }.toSet()
                    _uiState.update { it.copy(blockedUsers = blocked) }
                    rebuildFriendsAndStats()
                    rebuildPosts()
                    rebuildStories()
                    rebuildThreads()
                }
        }

        viewModelScope.launch {
            repository.observeVisiblePosts(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("posts", error) }
                .collect { fsPosts ->
                    firestorePostsRaw.value = fsPosts
                    rebuildPosts()
                    refreshPostsMetadata(fsPosts)
                }
        }

        viewModelScope.launch {
            repository.observeVisibleStories(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("stories", error) }
                .collect { fsStories ->
                    firestoreStoriesRaw.value = fsStories
                    rebuildStories()
                    refreshStoriesViewers(fsStories)
                }
        }

        viewModelScope.launch {
            repository.observeChatThreads(currentUserId)
                .catch { error -> unwrapFirestoreStreamError("chats", error) }
                .collect { threads ->
                    firestoreThreadsRaw.value = threads
                    rebuildThreads()
                }
        }
    }

    private fun unwrapFirestoreStreamError(streamName: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val root = firestoreError ?: error
        Log.w(VM_TAG, "Error observing $streamName", root)
        _uiState.update { it.copy(dbErrorMessage = root.localizedMessage ?: "Firestore sync error") }
    }

    private fun refreshPostsMetadata(fsPosts: List<FsSocialPost>) {
        fsPosts.forEach { post ->
            viewModelScope.launch {
                val meta = repository.fetchPostMetadataForViewer(
                    postId = post.id,
                    postAuthorId = post.authorId,
                    postVisibility = post.visibility,
                    uid = currentUserId
                )
                postMetaCache.update { it + (post.id to meta) }
                rebuildPosts()
            }
        }
    }

    private fun refreshStoriesViewers(fsStories: List<FsStoryRecord>) {
        fsStories.forEach { story ->
            viewModelScope.launch {
                val viewerData = repository.fetchStoryViewers(
                    storyId = story.id,
                    storyAuthorId = story.authorId,
                    storyVisibility = story.visibility,
                    uid = currentUserId
                )
                storyViewerCache.update { it + (story.id to viewerData) }
                rebuildStories()
            }
        }
    }

    private fun rebuildFriendsAndStats() {
        val activeFriends = rawFriendsList.filterNot { it.id in blockedUidSet }
        _uiState.update { it.copy(friends = activeFriends) }
        recomputeLiveStatistics()
    }

    private fun rebuildPosts() {
        val fsPosts = firestorePostsRaw.value
        val metaMap = postMetaCache.value
        val mappedFsPosts = fsPosts
            .filterNot { it.authorId in blockedUidSet }
            .map { fs ->
                val meta = metaMap[fs.id]
                val visibility = enumValues<PrivacyMode>().firstOrNull { it.name == fs.visibility }
                    ?: PrivacyMode.PUBLIC
                val postType = enumValues<PostType>().firstOrNull { it.name == fs.postType }
                    ?: PostType.POST
                Post(
                    id = fs.id,
                    authorId = fs.authorId,
                    authorName = fs.authorName,
                    authorHandle = fs.authorHandle,
                    authorInitials = fs.authorInitials,
                    avatarColorHex = fs.avatarColorHex,
                    timeLabel = formatRelativeTimestamp(fs.createdAt),
                    transportTag = fs.transportTag,
                    content = fs.content,
                    imageResId = resolveDrawableRes(fs.mediaResName),
                    mediaUri = fs.mediaUri,
                    isVideo = fs.videoFlag,
                    likeCount = fs.likeCount.toInt().coerceAtLeast(0),
                    viewCount = fs.viewCount.toInt().coerceAtLeast(0),
                    isLiked = meta?.first ?: false,
                    isViewedByMe = meta?.second ?: false,
                    comments = meta?.third ?: emptyList(),
                    postType = postType,
                    reelAudioLabel = fs.reelAudioLabel,
                    reelDurationLabel = fs.reelDurationLabel,
                    visibility = visibility
                )
            }

        val visibleSamplePosts = samplePostsState.value.filterNot { it.authorId in blockedUidSet }
        val onlinePosts = mappedFsPosts + visibleSamplePosts

        val isInternetOn = networkMonitor.isInternetAvailable.value
        val isWifiOn = networkMonitor.isWifiConnected()

        if (isInternetOn) {
            _uiState.update { it.copy(posts = onlinePosts) }
            if (isWifiOn && reelsCacheJob?.isActive != true) {
                reelsCacheJob = viewModelScope.launch(Dispatchers.IO) {
                    runCatching {
                        reelsOfflineCacheManager.cacheEligibleReels(onlinePosts, isWifiConnected = true)
                    }
                }
            }
        } else {
            _uiState.update { it.copy(posts = onlinePosts) }
            viewModelScope.launch {
                val cachedReels = withContext(Dispatchers.IO) {
                    runCatching { reelsOfflineCacheManager.getCachedReels() }.getOrDefault(emptyList())
                }
                if (cachedReels.isNotEmpty() && !networkMonitor.isInternetAvailable.value) {
                    val combined = onlinePosts.filter { it.postType != PostType.REEL } + cachedReels
                    _uiState.update { it.copy(posts = combined) }
                    recomputeLiveStatistics()
                }
            }
        }
        recomputeLiveStatistics()
    }

    private fun rebuildStories() {
        val now = System.currentTimeMillis()
        val fsStories = firestoreStoriesRaw.value
        val viewerMap = storyViewerCache.value
        val mappedFsStories = fsStories
            .filterNot { it.authorId in blockedUidSet }
            .map { fs ->
                val viewerInfo = viewerMap[fs.id]
                val visibility = enumValues<PrivacyMode>().firstOrNull { it.name == fs.visibility }
                    ?: PrivacyMode.PUBLIC
                Story(
                    id = fs.id,
                    authorId = fs.authorId,
                    authorName = if (fs.authorId == currentUserId) "Your Story" else fs.authorName,
                    authorInitials = fs.authorInitials,
                    avatarColorHex = fs.avatarColorHex,
                    caption = fs.caption,
                    mediaResId = resolveDrawableRes(fs.mediaResName),
                    mediaUri = fs.mediaUri,
                    isVideo = fs.videoFlag,
                    createdAtMillis = fs.createdAtMillis,
                    expiresAtMillis = fs.expiresAtMillis,
                    isViewed = viewerInfo?.first ?: false,
                    viewCount = fs.viewCount.toInt().coerceAtLeast(0),
                    viewers = viewerInfo?.second ?: emptyList(),
                    visibility = visibility
                )
            }

        val sampleStories = sampleStoriesState.value.filterNot { it.authorId in blockedUidSet }
        val combined = mappedFsStories + sampleStories
        val active = combined.filterNot { it.isExpired(now) }
        _uiState.update {
            it.copy(
                nowMillis = now,
                allStories = combined,
                activeStories = active,
                expiredStoriesCount = combined.size - active.size
            )
        }
        recomputeLiveStatistics()
    }

    private fun rebuildThreads() {
        val raw = firestoreThreadsRaw.value
        val messagesByThread = threadMessagesMap.value
        val friendIds = rawFriendsList.map { it.id }.toSet()

        val mapped = raw.map { fs ->
            val presence = enumValues<PresenceStatus>().firstOrNull { it.name == fs.peerPresence }
                ?: PresenceStatus.ONLINE
            val baseStatus = enumValues<ChatThreadStatus>().firstOrNull { it.name == fs.threadStatus }
                ?: ChatThreadStatus.ACTIVE
            val effectiveStatus = if (fs.peerUid in blockedUidSet) ChatThreadStatus.BLOCKED else baseStatus

            val loadedMessages = messagesByThread[fs.id] ?: listOfNotNull(
                fs.lastMessageText.takeIf { it.isNotBlank() }?.let { preview ->
                    ChatMessage(
                        id = "preview_${fs.id}",
                        senderId = fs.peerUid,
                        isFromMe = false,
                        text = preview,
                        timestampLabel = fs.lastMessageTimeLabel.ifBlank { "Now" },
                        sentAtMillis = fs.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                        channel = MessageDeliveryChannel.ONLINE_CLOUD_RELAY
                    )
                }
            )

            ChatThread(
                id = fs.id,
                friend = FriendUser(
                    id = fs.peerUid,
                    name = fs.peerName,
                    handle = fs.peerHandle,
                    bio = "S M Mingle Chat member",
                    initials = fs.peerInitials,
                    avatarColorHex = fs.peerAvatarColorHex,
                    presence = presence,
                    mutualFriends = 4,
                    distanceLabel = if (fs.supportsNearbyMesh) "Nearby P2P ready" else "Online Cloud",
                    supportsNearbyMesh = fs.supportsNearbyMesh
                ),
                messages = loadedMessages,
                unreadCount = fs.unreadCount.toInt().coerceAtLeast(0),
                threadStatus = effectiveStatus,
                blockedByUid = fs.blockedByUid?.takeIf { it.isNotBlank() },
                isNonFriend = fs.peerUid !in friendIds
            )
        }
        _uiState.update { it.copy(chatThreads = mapped) }
    }

    private fun recomputeLiveStatistics() {
        val activeFriendsCount = rawFriendsList.count { it.id !in blockedUidSet }
        val ownPosts = firestorePostsRaw.value.filter { it.authorId == currentUserId }
        val ownStories = firestoreStoriesRaw.value.filter { it.authorId == currentUserId }

        val stats = LiveStatistics(
            totalFriends = activeFriendsCount,
            totalPosts = ownPosts.count { it.postType == PostType.POST.name },
            totalViews = ownPosts.sumOf { it.viewCount.toInt().coerceAtLeast(0) },
            totalLikes = ownPosts.sumOf { it.likeCount.toInt().coerceAtLeast(0) },
            totalComments = ownPosts.sumOf { it.commentCount.toInt().coerceAtLeast(0) },
            totalReels = ownPosts.count { it.postType == PostType.REEL.name },
            totalStoryViews = ownStories.sumOf { it.viewCount.toInt().coerceAtLeast(0) }
        )
        val levels = buildLevelsFromStats(stats)
        _uiState.update {
            it.copy(
                liveStatistics = stats,
                creatorLevels = levels
            )
        }

        val signature = "${stats.totalFriends}|${stats.totalPosts}|${stats.totalReels}|${stats.totalViews}|${stats.totalLikes}|${stats.totalComments}|${stats.totalStoryViews}"
        if (signature != lastSyncedStatsSignature) {
            lastSyncedStatsSignature = signature
            viewModelScope.launch {
                repository.syncOwnStatsToUserDoc(
                    friendsCount = stats.totalFriends,
                    postsCount = stats.totalPosts,
                    reelsCount = stats.totalReels,
                    viewsCount = stats.totalViews,
                    likesCount = stats.totalLikes,
                    commentsCount = stats.totalComments,
                    storyViewsCount = stats.totalStoryViews
                )
            }
        }
    }

    fun observeConversationMessages(threadId: String) {
        if (activeThreadIdObserved == threadId && activeThreadMessagesJob?.isActive == true) return
        activeThreadIdObserved = threadId
        activeThreadMessagesJob?.cancel()
        activeThreadMessagesJob = viewModelScope.launch {
            repository.observeChatMessages(threadId, currentUserId)
                .catch { error -> unwrapFirestoreStreamError("chat_messages_$threadId", error) }
                .collect { msgs ->
                    if (msgs.isNotEmpty()) {
                        threadMessagesMap.update { it + (threadId to msgs) }
                        rebuildThreads()
                    }
                }
        }
    }

    // --- Settings Actions: Profile Design, Privacy, Block List, Levels & Viral Badge ---

    fun saveProfileDesign(
        name: String,
        bio: String,
        pickedDpUri: String?,
        avatarColorHex: Long,
        onComplete: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingSettings = true) }
            val persistedDpUri = if (pickedDpUri != null && pickedDpUri.startsWith("content://")) {
                copyPickedImageToAppStorage(pickedDpUri) ?: pickedDpUri
            } else {
                pickedDpUri
            }
            val result = repository.updateProfileDesign(
                name = name,
                bio = bio,
                dpUri = persistedDpUri,
                avatarColorHex = avatarColorHex
            )
            _uiState.update { state ->
                state.copy(
                    isSavingSettings = false,
                    statusBannerMessage = result.fold(
                        onSuccess = { "প্রোফাইল ডিজাইন সেভ হয়েছে!" },
                        onFailure = { err -> err.localizedMessage ?: "প্রোফাইল আপডেট ব্যর্থ হয়েছে" }
                    )
                )
            }
            onComplete(result.isSuccess)
        }
    }

    private suspend fun copyPickedImageToAppStorage(uriStr: String): String? = withContext(Dispatchers.IO) {
        try {
            val uri = Uri.parse(uriStr)
            val avatarsDir = File(appContext.filesDir, "avatars").apply { mkdirs() }
            val outFile = File(avatarsDir, "dp_${currentUserId}.jpg")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                outFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(outFile).toString()
        } catch (e: Exception) {
            Log.w(VM_TAG, "Failed to persist picked DP locally", e)
            null
        }
    }

    fun updatePrivacyMode(mode: PrivacyMode) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingSettings = true) }
            val activeFriendUids = rawFriendsList
                .map { it.id }
                .filterNot { it in blockedUidSet }
            val ownPostIds = firestorePostsRaw.value.filter { it.authorId == currentUserId }.map { it.id }
            val ownStoryIds = firestoreStoriesRaw.value.filter { it.authorId == currentUserId }.map { it.id }

            val result = repository.updatePrivacyMode(
                mode = mode,
                friendUids = activeFriendUids,
                ownPostIds = ownPostIds,
                ownStoryIds = ownStoryIds
            )
            _uiState.update {
                it.copy(
                    isSavingSettings = false,
                    statusBannerMessage = result.fold(
                        onSuccess = {
                            if (mode == PrivacyMode.PRIVATE) {
                                "প্রাইভেসি: প্রাইভেট (শুধু বন্ধুরা দেখতে ও মেসেজ করতে পারবে)"
                            } else {
                                "প্রাইভেসি: পাবলিক (অপরিচিত মেসেজ মেসেজ রিকোয়েস্টে যাবে)"
                            }
                        },
                        onFailure = { err -> err.localizedMessage ?: "প্রাইভেসি সেটিংস আপডেট ব্যর্থ হয়েছে" }
                    )
                )
            }
        }
    }

    fun blockUser(
        targetUid: String,
        targetName: String,
        targetHandle: String,
        targetInitials: String,
        avatarColorHex: Long,
        threadId: String? = null
    ) {
        viewModelScope.launch {
            val resolvedThreadId = threadId ?: repository.buildThreadDocId(currentUserId, targetUid)
            val result = repository.blockUser(
                targetUid = targetUid,
                targetName = targetName,
                targetHandle = targetHandle,
                targetInitials = targetInitials,
                avatarColorHex = avatarColorHex,
                threadId = resolvedThreadId
            )
            _uiState.update {
                it.copy(
                    statusBannerMessage = result.fold(
                        onSuccess = { "$targetName-কে ব্লক করা হয়েছে" },
                        onFailure = { err -> err.localizedMessage ?: "ব্লক করা যায়নি" }
                    )
                )
            }
        }
    }

    fun unblockUser(blockedUid: String, blockedName: String) {
        viewModelScope.launch {
            val isFriend = rawFriendsList.any { it.id == blockedUid }
            val restoreStatus = if (isFriend) ChatThreadStatus.ACTIVE else ChatThreadStatus.MESSAGE_REQUEST
            val result = repository.unblockUser(blockedUid, restoreStatus)
            _uiState.update {
                it.copy(
                    statusBannerMessage = result.fold(
                        onSuccess = { "$blockedName-কে আনব্লক করা হয়েছে" },
                        onFailure = { err -> err.localizedMessage ?: "আনব্লক করা যায়নি" }
                    )
                )
            }
        }
    }

    fun acceptMessageRequest(threadId: String) {
        viewModelScope.launch {
            val res = repository.updateChatStatus(threadId, ChatThreadStatus.ACTIVE)
            _uiState.update {
                it.copy(
                    statusBannerMessage = res.fold(
                        onSuccess = { "মেসেজ রিকোয়েস্ট গ্রহণ করা হয়েছে" },
                        onFailure = { err -> err.localizedMessage ?: "Failed to accept message request" }
                    )
                )
            }
        }
    }

    fun declineMessageRequest(threadId: String) {
        viewModelScope.launch {
            val res = repository.deleteChatThread(threadId)
            _uiState.update {
                it.copy(
                    statusBannerMessage = res.fold(
                        onSuccess = { "মেসেজ রিকোয়েস্ট মুছে ফেলা হয়েছে" },
                        onFailure = { err -> err.localizedMessage ?: "Failed to decline message request" }
                    )
                )
            }
        }
    }

    fun claimViralBadge() {
        val state = _uiState.value
        if (!state.isViralUnlocked) {
            _uiState.update {
                it.copy(statusBannerMessage = "লেভেল ৩-এর সব চ্যালেঞ্জ সম্পন্ন না হওয়া পর্যন্ত এটি লক থাকবে।")
            }
            return
        }
        if (state.currentUser.viralBadgeAwarded) return
        viewModelScope.launch {
            val res = repository.awardViralBadge()
            _uiState.update {
                it.copy(
                    statusBannerMessage = res.fold(
                        onSuccess = { "🎉 অভিনন্দন! Viral Badge প্রোফাইলে যুক্ত হয়েছে!" },
                        onFailure = { err -> err.localizedMessage ?: "Viral Badge যোগ করা যায়নি" }
                    )
                )
            }
        }
    }

    // --- Social Feed, Deduplicated Likes/Views/Story Viewers ---

    fun recordPostView(postId: String) {
        if (postId in viewedSessionPostIds) return
        viewedSessionPostIds += postId

        val fsPost = firestorePostsRaw.value.firstOrNull { it.id == postId }
        if (fsPost != null) {
            viewModelScope.launch {
                val res = repository.recordUniquePostView(postId, fsPost.authorId)
                if (res.getOrNull() == true) {
                    val prev = postMetaCache.value[postId]
                    postMetaCache.update {
                        it + (postId to Triple(prev?.first ?: false, true, prev?.third ?: emptyList()))
                    }
                    rebuildPosts()
                }
            }
        } else {
            samplePostsState.update { list ->
                list.map { post ->
                    if (post.id == postId && !post.isViewedByMe) {
                        post.copy(isViewedByMe = true, viewCount = post.viewCount + 1)
                    } else post
                }
            }
            rebuildPosts()
        }
    }

    fun toggleLike(postId: String) {
        val fsPost = firestorePostsRaw.value.firstOrNull { it.id == postId }
        if (fsPost != null) {
            viewModelScope.launch {
                val result = repository.toggleLike(postId, fsPost.authorId)
                result.onSuccess { likedNow ->
                    val prev = postMetaCache.value[postId]
                    postMetaCache.update {
                        it + (postId to Triple(likedNow, prev?.second ?: false, prev?.third ?: emptyList()))
                    }
                    rebuildPosts()
                }.onFailure { err ->
                    _uiState.update { it.copy(statusBannerMessage = err.localizedMessage ?: "Could not update like") }
                }
            }
        } else {
            samplePostsState.update { list ->
                list.map { post ->
                    if (post.id == postId) {
                        val liked = !post.isLiked
                        post.copy(
                            isLiked = liked,
                            likeCount = if (liked) post.likeCount + 1 else (post.likeCount - 1).coerceAtLeast(0)
                        )
                    } else post
                }
            }
            rebuildPosts()
        }
    }

    fun addComment(postId: String, commentText: String) {
        val trimmed = commentText.trim()
        if (trimmed.isEmpty()) return
        val me = _uiState.value.currentUser
        val fsPost = firestorePostsRaw.value.firstOrNull { it.id == postId }
        if (fsPost != null) {
            val visibility = enumValues<PrivacyMode>().firstOrNull { it.name == fsPost.visibility } ?: PrivacyMode.PUBLIC
            viewModelScope.launch {
                val res = repository.addComment(
                    postId = postId,
                    postAuthorId = fsPost.authorId,
                    postVisibility = visibility,
                    friendViewerUids = fsPost.friendViewerUids,
                    authorName = me.name,
                    authorInitials = me.initials,
                    text = trimmed
                )
                if (res.isSuccess) {
                    val meta = repository.fetchPostMetadataForViewer(
                        postId = postId,
                        postAuthorId = fsPost.authorId,
                        postVisibility = fsPost.visibility,
                        uid = currentUserId
                    )
                    postMetaCache.update { it + (postId to meta) }
                    rebuildPosts()
                }
            }
        } else {
            val newComment = PostComment(
                id = "c_${UUID.randomUUID()}",
                authorName = me.name,
                authorInitials = me.initials,
                text = trimmed,
                timeLabel = "Just now"
            )
            samplePostsState.update { list ->
                list.map { post ->
                    if (post.id == postId) post.copy(comments = post.comments + newComment) else post
                }
            }
            rebuildPosts()
        }
    }

    fun clearPublishError() {
        _uiState.update { it.copy(publishError = null) }
    }

    fun createPost(
        content: String,
        includeSampleArt: Boolean,
        imageResId: Int? = null,
        mediaUri: String? = null,
        onComplete: () -> Unit = {}
    ) {
        val trimmed = content.trim()
        if (trimmed.isEmpty() && mediaUri == null && !includeSampleArt) {
            _uiState.update { it.copy(publishError = "Please add a caption or select a photo.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingContent = true, publishError = null) }
            val me = _uiState.value.currentUser
            val modeLabel = _uiState.value.connectionState.activeMode.title
            val resolvedResId = if (mediaUri != null) null else (imageResId ?: if (includeSampleArt) R.drawable.img_post_mesh_waves else null)
            val activeFriendUids = _uiState.value.friends.map { it.id }

            val res = repository.createPostOrReel(
                author = me,
                postType = PostType.POST,
                content = trimmed.ifEmpty { "Shared a photo on S M Mingle Chat" },
                transportTag = "Posted via $modeLabel",
                mediaUri = mediaUri,
                mediaResName = drawableNameForRes(resolvedResId),
                isVideo = false,
                reelAudioLabel = null,
                reelDurationLabel = null,
                friendUids = activeFriendUids
            )
            _uiState.update {
                it.copy(
                    isPublishingContent = false,
                    publishError = res.exceptionOrNull()?.localizedMessage,
                    statusBannerMessage = if (res.isSuccess) "পোস্ট ফিড ও প্রোফাইলে প্রকাশিত হয়েছে!" else null
                )
            }
            if (res.isSuccess) onComplete()
        }
    }

    fun createReel(
        caption: String,
        audioLabel: String,
        coverResId: Int,
        videoUri: String? = null,
        durationLabel: String = "0:15",
        onComplete: () -> Unit = {}
    ) {
        val trimmed = caption.trim()
        if (trimmed.isEmpty() && videoUri == null) {
            _uiState.update { it.copy(publishError = "Please select/record a video or enter a reel caption.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingContent = true, publishError = null) }
            val me = _uiState.value.currentUser
            val modeLabel = _uiState.value.connectionState.activeMode.title
            val activeFriendUids = _uiState.value.friends.map { it.id }

            val res = repository.createPostOrReel(
                author = me,
                postType = PostType.REEL,
                content = trimmed.ifEmpty { "New Reel on S M Mingle Chat" },
                transportTag = "Reel · $modeLabel",
                mediaUri = videoUri,
                mediaResName = if (videoUri == null) drawableNameForRes(coverResId) else null,
                isVideo = videoUri != null,
                reelAudioLabel = audioLabel.ifBlank { "Original Sound · ${me.name}" },
                reelDurationLabel = durationLabel,
                friendUids = activeFriendUids
            )
            _uiState.update {
                it.copy(
                    isPublishingContent = false,
                    publishError = res.exceptionOrNull()?.localizedMessage,
                    statusBannerMessage = if (res.isSuccess) "রিলস প্রকাশিত হয়েছে!" else null
                )
            }
            if (res.isSuccess) onComplete()
        }
    }

    fun markStoryViewed(storyId: String) {
        val fsStory = firestoreStoriesRaw.value.firstOrNull { it.id == storyId }
        val me = _uiState.value.currentUser
        if (fsStory != null) {
            val visibility = enumValues<PrivacyMode>().firstOrNull { it.name == fsStory.visibility } ?: PrivacyMode.PUBLIC
            viewModelScope.launch {
                val res = repository.recordUniqueStoryView(
                    storyId = storyId,
                    storyAuthorId = fsStory.authorId,
                    storyVisibility = visibility,
                    friendViewerUids = fsStory.friendViewerUids,
                    viewerName = me.name,
                    viewerInitials = me.initials
                )
                if (res.isSuccess) {
                    val refreshed = repository.fetchStoryViewers(
                        storyId = storyId,
                        storyAuthorId = fsStory.authorId,
                        storyVisibility = fsStory.visibility,
                        uid = currentUserId
                    )
                    storyViewerCache.update { it + (storyId to refreshed) }
                    rebuildStories()
                }
            }
        } else {
            sampleStoriesState.update { stories ->
                stories.map { s ->
                    if (s.id == storyId && !s.isViewed) {
                        val meViewer = StoryViewer(me.id, me.name, me.initials, "Just now")
                        s.copy(
                            isViewed = true,
                            viewCount = s.viewCount + 1,
                            viewers = (listOf(meViewer) + s.viewers).distinctBy { it.uid }
                        )
                    } else s
                }
            }
            rebuildStories()
        }
    }

    fun createStory(
        caption: String,
        mediaResId: Int = R.drawable.img_story_midnight_cafe,
        mediaUri: String? = null,
        isVideo: Boolean = false,
        onComplete: () -> Unit = {}
    ) {
        val trimmed = caption.trim()
        if (trimmed.isEmpty() && mediaUri == null) {
            _uiState.update { it.copy(publishError = "Please add story text or select a photo/video.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isPublishingContent = true, publishError = null) }
            val now = System.currentTimeMillis()
            val me = _uiState.value.currentUser
            val activeFriendUids = _uiState.value.friends.map { it.id }

            val res = repository.createStory(
                author = me,
                caption = trimmed.ifEmpty { "24h Story" },
                mediaUri = mediaUri,
                mediaResName = if (mediaUri == null) drawableNameForRes(mediaResId) else null,
                isVideo = isVideo,
                createdAtMillis = now,
                expiresAtMillis = now + Story.TWENTY_FOUR_HOURS_MS,
                friendUids = activeFriendUids
            )
            _uiState.update {
                it.copy(
                    isPublishingContent = false,
                    publishError = res.exceptionOrNull()?.localizedMessage,
                    statusBannerMessage = if (res.isSuccess) "স্টোরি প্রকাশিত হয়েছে (২৪ ঘণ্টায় স্বয়ংক্রিয়ভাবে মুছে যাবে)" else null
                )
            }
            if (res.isSuccess) onComplete()
        }
    }

    // --- Friends & Friend Requests ---

    fun acceptFriendRequest(requestId: String) {
        val req = _uiState.value.friendRequests.firstOrNull { it.id == requestId } ?: return
        viewModelScope.launch {
            val res = repository.acceptFriendRequest(req)
            _uiState.update {
                it.copy(
                    statusBannerMessage = res.fold(
                        onSuccess = { "${req.user.name} বন্ধু তালিকায় যুক্ত হয়েছেন!" },
                        onFailure = { err -> err.localizedMessage ?: "Failed to accept request" }
                    )
                )
            }
        }
    }

    fun rejectFriendRequest(requestId: String) {
        val req = _uiState.value.friendRequests.firstOrNull { it.id == requestId } ?: return
        viewModelScope.launch {
            val res = repository.rejectFriendRequest(requestId)
            _uiState.update {
                it.copy(
                    statusBannerMessage = res.fold(
                        onSuccess = { "Declined request from ${req.user.name}" },
                        onFailure = { err -> err.localizedMessage ?: "Failed to reject request" }
                    )
                )
            }
        }
    }

    fun sendFriendRequestByHandle(nameInput: String, handleInput: String) {
        val cleanName = nameInput.trim().ifEmpty { "Tasnim Akter" }
        val cleanHandle = handleInput.trim().let {
            if (it.isEmpty()) "@tasnim.mingle" else if (it.startsWith("@")) it else "@$it"
        }
        val initials = cleanName.split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "SS" }

        val candidate = FriendUser(
            id = "req_user_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            handle = cleanHandle,
            bio = "S M Mingle Chat member",
            initials = initials,
            avatarColorHex = 0xFF2563EB,
            presence = PresenceStatus.ONLINE,
            mutualFriends = 3,
            distanceLabel = "Distant · Online Cloud",
            supportsNearbyMesh = false
        )
        viewModelScope.launch {
            val res = repository.sendFriendRequest(candidate, "Sent from বন্ধুকে রিকোয়েস্ট")
            _uiState.update {
                it.copy(
                    statusBannerMessage = res.fold(
                        onSuccess = { "বন্ধুকে রিকোয়েস্ট পাঠানো হয়েছে: $cleanName" },
                        onFailure = { err -> err.localizedMessage ?: "Request failed" }
                    )
                )
            }
        }
    }

    // --- Messaging & Connectivity Architecture ---

    fun markThreadRead(threadId: String) {
        viewModelScope.launch {
            repository.markThreadRead(threadId)
        }
    }

    fun openChatWithFriend(friend: FriendUser, onReady: (String) -> Unit) {
        val existing = _uiState.value.chatThreads.firstOrNull { it.friend.id == friend.id }
        if (existing != null) {
            onReady(existing.id)
            return
        }
        viewModelScope.launch {
            val res = repository.ensureChatThread(friend, ChatThreadStatus.ACTIVE)
            res.onSuccess { threadId -> onReady(threadId) }
                .onFailure { err ->
                    _uiState.update { it.copy(statusBannerMessage = err.localizedMessage ?: "Could not open chat") }
                }
        }
    }

    fun sendMessage(threadId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val state = _uiState.value
        val thread = state.chatThreads.firstOrNull { it.id == threadId } ?: return
        if (thread.threadStatus == ChatThreadStatus.BLOCKED || thread.friend.id in blockedUidSet) {
            _uiState.update { it.copy(statusBannerMessage = "ব্লক করা ইউজারকে মেসেজ পাঠানো যাবে না।") }
            return
        }
        if (thread.isNonFriend && state.currentUser.privacyMode == PrivacyMode.PRIVATE) {
            _uiState.update { it.copy(statusBannerMessage = "প্রাইভেসি প্রাইভেট থাকায় শুধু বন্ধুরা মেসেজ করতে পারবেন।") }
            return
        }

        val now = System.currentTimeMillis()
        val messageId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val activeMode = state.connectionState.activeMode
        val envelope = WireChatEnvelope(
            messageId = messageId,
            threadId = threadId,
            senderId = state.currentUser.id,
            senderName = state.currentUser.name,
            body = text,
            sentAtMillis = now,
            channelTag = activeMode.name
        )

        val resolvedChannel: MessageDeliveryChannel = when (activeMode) {
            ConnectionMode.AUTO_ONLINE_CLOUD -> {
                viewModelScope.launch {
                    onlineRelay.sendDistantMessage(envelope)
                    repository.sendMessage(
                        threadId = threadId,
                        peerUid = thread.friend.id,
                        text = text,
                        channel = MessageDeliveryChannel.ONLINE_CLOUD_RELAY,
                        sentAtMillis = now
                    )
                }
                MessageDeliveryChannel.ONLINE_CLOUD_RELAY
            }
            ConnectionMode.AUTO_NEARBY_P2P -> {
                val nearbyPeer = state.connectionState.nearbyPeers.firstOrNull {
                    it.isConnected && (it.displayName.equals(thread.friend.name, ignoreCase = true) || thread.friend.supportsNearbyMesh)
                } ?: state.connectionState.nearbyPeers.firstOrNull { it.isConnected }

                if (nearbyPeer != null && activeNearbyGateway().sendPacket(nearbyPeer.endpointId, envelope)) {
                    viewModelScope.launch {
                        repository.sendMessage(
                            threadId = threadId,
                            peerUid = thread.friend.id,
                            text = text,
                            channel = MessageDeliveryChannel.GOOGLE_NEARBY_P2P,
                            sentAtMillis = now
                        )
                    }
                    MessageDeliveryChannel.GOOGLE_NEARBY_P2P
                } else {
                    pendingOutbox += PendingOutboxItem(threadId, messageId, envelope)
                    MessageDeliveryChannel.QUEUED_OUTBOX
                }
            }
            ConnectionMode.OFFLINE_QUEUED -> {
                pendingOutbox += PendingOutboxItem(threadId, messageId, envelope)
                MessageDeliveryChannel.QUEUED_OUTBOX
            }
        }

        if (resolvedChannel == MessageDeliveryChannel.QUEUED_OUTBOX) {
            val localMsg = ChatMessage(
                id = messageId,
                senderId = state.currentUser.id,
                isFromMe = true,
                text = text,
                timestampLabel = formatTime(now),
                sentAtMillis = now,
                channel = MessageDeliveryChannel.QUEUED_OUTBOX
            )
            val currentList = threadMessagesMap.value[threadId] ?: thread.messages
            threadMessagesMap.update { it + (threadId to (currentList + localMsg)) }
            rebuildThreads()
        }

        _uiState.update { current ->
            current.copy(
                connectionState = current.connectionState.copy(
                    queuedOutboxCount = pendingOutbox.size,
                    lastArchitectureEvent = when (resolvedChannel) {
                        MessageDeliveryChannel.ONLINE_CLOUD_RELAY -> "Delivered via Online Cloud Relay"
                        MessageDeliveryChannel.GOOGLE_NEARBY_P2P -> "Delivered offline via Google Nearby P2P"
                        MessageDeliveryChannel.QUEUED_OUTBOX -> "Offline — queued in Outbox (${pendingOutbox.size} pending)"
                    }
                )
            )
        }
    }

    private fun activeNearbyGateway(): NearbyConnectionsGateway =
        if (_uiState.value.connectionState.useRealNearbyHardware) hardwareNearby else prototypeNearby

    private fun tryAutoStartNearbyOnWifi() {
        if (hasAutoStartedMeshOnWifi) return
        val conn = _uiState.value.connectionState
        if (conn.useRealNearbyHardware && !NearbyPermissionsHelper.hasAllPermissions(appContext)) {
            return
        }
        if (!conn.isNearbyScanning) {
            hasAutoStartedMeshOnWifi = true
            runCatching {
                val gw = activeNearbyGateway()
                gw.startMesh(_uiState.value.currentUser.name)
                _uiState.update {
                    it.copy(
                        connectionState = it.connectionState.copy(
                            isNearbyScanning = gw.isScanning.value,
                            lastArchitectureEvent = gw.lastTransportEvent.value
                        )
                    )
                }
            }
        }
    }

    private fun observeConnectivityAndGateways() {
        networkMonitor.start()
        viewModelScope.launch {
            delay(300L)
            recomputeConnectionMode()
            if (networkMonitor.isWifiConnected()) {
                tryAutoStartNearbyOnWifi()
            }
        }
        viewModelScope.launch {
            networkMonitor.isInternetAvailable.collect { internetUp ->
                recomputeConnectionMode(
                    osInternet = internetUp,
                    osTransport = networkMonitor.networkTypeLabel.value
                )
            }
        }
        viewModelScope.launch {
            networkMonitor.networkTypeLabel.collect { transport ->
                recomputeConnectionMode(
                    osInternet = networkMonitor.isInternetAvailable.value,
                    osTransport = transport
                )
                if (transport == "Wi-Fi" || transport == "Ethernet") {
                    tryAutoStartNearbyOnWifi()
                } else {
                    hasAutoStartedMeshOnWifi = false
                }
            }
        }
        viewModelScope.launch {
            prototypeNearby.discoveredPeers.collect { peers ->
                if (!_uiState.value.connectionState.useRealNearbyHardware) {
                    _uiState.update {
                        it.copy(connectionState = it.connectionState.copy(nearbyPeers = peers))
                    }
                    recomputeConnectionMode()
                }
            }
        }
        viewModelScope.launch {
            hardwareNearby.discoveredPeers.collect { peers ->
                if (_uiState.value.connectionState.useRealNearbyHardware) {
                    _uiState.update {
                        it.copy(connectionState = it.connectionState.copy(nearbyPeers = peers))
                    }
                    recomputeConnectionMode()
                }
            }
        }
        viewModelScope.launch {
            prototypeNearby.isScanning.collect { scanning ->
                if (!_uiState.value.connectionState.useRealNearbyHardware) {
                    _uiState.update {
                        it.copy(connectionState = it.connectionState.copy(isNearbyScanning = scanning))
                    }
                }
            }
        }
        viewModelScope.launch {
            hardwareNearby.isScanning.collect { scanning ->
                if (_uiState.value.connectionState.useRealNearbyHardware) {
                    _uiState.update {
                        it.copy(connectionState = it.connectionState.copy(isNearbyScanning = scanning))
                    }
                }
            }
        }
        viewModelScope.launch {
            onlineRelay.incomingMessages.collect { envelope ->
                appendIncomingWireEnvelope(envelope, MessageDeliveryChannel.ONLINE_CLOUD_RELAY)
            }
        }
        viewModelScope.launch {
            prototypeNearby.incomingPackets.collect { envelope ->
                appendIncomingWireEnvelope(envelope, MessageDeliveryChannel.GOOGLE_NEARBY_P2P)
            }
        }
        viewModelScope.launch {
            hardwareNearby.incomingPackets.collect { envelope ->
                appendIncomingWireEnvelope(envelope, MessageDeliveryChannel.GOOGLE_NEARBY_P2P)
            }
        }
    }

    private fun startStoryExpirationTicker() {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                rebuildStories()
            }
        }
    }

    fun refreshNearbyPermissionState() {
        val granted = NearbyPermissionsHelper.hasAllPermissions(appContext)
        _uiState.update {
            it.copy(connectionState = it.connectionState.copy(hasNearbyPermissions = granted))
        }
    }

    fun setNetworkOverrideMode(mode: NetworkOverrideMode) {
        _uiState.update {
            it.copy(connectionState = it.connectionState.copy(overrideMode = mode))
        }
        recomputeConnectionMode()
    }

    fun toggleRealNearbyHardware(enableHardware: Boolean) {
        activeNearbyGateway().stopMesh()
        _uiState.update { state ->
            val peers = if (enableHardware) hardwareNearby.discoveredPeers.value else prototypeNearby.discoveredPeers.value
            state.copy(
                connectionState = state.connectionState.copy(
                    useRealNearbyHardware = enableHardware,
                    nearbyPeers = peers,
                    lastArchitectureEvent = if (enableHardware) {
                        "Switched to Google Nearby Connections SDK (requires 2+ physical devices)"
                    } else {
                        "Switched to single-device Nearby P2P simulator"
                    }
                )
            )
        }
        recomputeConnectionMode()
    }

    fun toggleNearbyMeshScan() {
        val gw = activeNearbyGateway()
        val currentName = _uiState.value.currentUser.name
        if (gw.isScanning.value) gw.stopMesh() else gw.startMesh(currentName)
        _uiState.update {
            it.copy(
                connectionState = it.connectionState.copy(
                    isNearbyScanning = gw.isScanning.value,
                    lastArchitectureEvent = gw.lastTransportEvent.value
                )
            )
        }
    }

    fun connectNearbyPeer(endpointId: String) {
        val gw = activeNearbyGateway()
        gw.connectToPeer(endpointId, _uiState.value.currentUser.name)
        _uiState.update {
            it.copy(
                connectionState = it.connectionState.copy(
                    nearbyPeers = gw.discoveredPeers.value,
                    lastArchitectureEvent = gw.lastTransportEvent.value
                )
            )
        }
        recomputeConnectionMode()
    }

    private fun recomputeConnectionMode(
        osInternet: Boolean = networkMonitor.isInternetAvailable.value,
        osTransport: String = networkMonitor.networkTypeLabel.value
    ) {
        val state = _uiState.value
        val conn = state.connectionState
        val effectiveOnline = when (conn.overrideMode) {
            NetworkOverrideMode.AUTO_DETECT -> osInternet
            NetworkOverrideMode.FORCE_ONLINE -> true
            NetworkOverrideMode.FORCE_OFFLINE_NEARBY -> false
        }

        val hasConnectedNearbyPeer = conn.nearbyPeers.any { it.isConnected }
        val newMode = when {
            effectiveOnline -> ConnectionMode.AUTO_ONLINE_CLOUD
            hasConnectedNearbyPeer -> ConnectionMode.AUTO_NEARBY_P2P
            else -> ConnectionMode.OFFLINE_QUEUED
        }

        val reason = when (newMode) {
            ConnectionMode.AUTO_ONLINE_CLOUD ->
                "Online Cloud active (${if (conn.overrideMode == NetworkOverrideMode.FORCE_ONLINE) "Simulated Online" else osTransport})"
            ConnectionMode.AUTO_NEARBY_P2P ->
                "Internet offline -> Auto-switched to Google Nearby Connections P2P"
            ConnectionMode.OFFLINE_QUEUED ->
                "Offline with no Nearby peer connected -> Outbox queue active"
        }

        viewModelScope.launch {
            if (effectiveOnline) {
                onlineRelay.connectRelay(state.currentUser.id)
            } else {
                onlineRelay.disconnectRelay()
                val gw = activeNearbyGateway()
                if (!gw.isScanning.value) {
                    gw.startMesh(state.currentUser.name)
                }
            }
        }

        _uiState.update {
            it.copy(
                connectionState = it.connectionState.copy(
                    osInternetAvailable = osInternet,
                    osTransportLabel = osTransport,
                    activeMode = newMode,
                    lastArchitectureEvent = reason
                )
            )
        }

        if (newMode != ConnectionMode.OFFLINE_QUEUED && pendingOutbox.isNotEmpty()) {
            flushPendingOutbox(newMode)
        }
    }

    private fun flushPendingOutbox(targetMode: ConnectionMode) {
        val items = pendingOutbox.toList()
        pendingOutbox.clear()
        val channel = if (targetMode == ConnectionMode.AUTO_ONLINE_CLOUD) {
            MessageDeliveryChannel.ONLINE_CLOUD_RELAY
        } else {
            MessageDeliveryChannel.GOOGLE_NEARBY_P2P
        }
        viewModelScope.launch {
            items.forEach { item ->
                val peerUid = _uiState.value.chatThreads.firstOrNull { it.id == item.threadId }?.friend?.id
                if (!peerUid.isNullOrBlank()) {
                    repository.sendMessage(
                        threadId = item.threadId,
                        peerUid = peerUid,
                        text = item.envelope.body,
                        channel = channel,
                        sentAtMillis = item.envelope.sentAtMillis
                    )
                }
            }
            _uiState.update { state ->
                state.copy(
                    connectionState = state.connectionState.copy(
                        queuedOutboxCount = 0,
                        lastArchitectureEvent = "Flushed ${items.size} queued message(s) via ${channel.badgeText}"
                    )
                )
            }
        }
    }

    private fun appendIncomingWireEnvelope(envelope: WireChatEnvelope, channel: MessageDeliveryChannel) {
        val thread = _uiState.value.chatThreads.firstOrNull { it.id == envelope.threadId } ?: return
        val existingList = threadMessagesMap.value[thread.id] ?: thread.messages
        val msg = ChatMessage(
            id = envelope.messageId,
            senderId = envelope.senderId,
            isFromMe = false,
            text = envelope.body,
            timestampLabel = formatTime(envelope.sentAtMillis),
            sentAtMillis = envelope.sentAtMillis,
            channel = channel
        )
        threadMessagesMap.update { it + (thread.id to (existingList + msg)) }
        rebuildThreads()
    }

    // --- Voice Calling Screen ---

    fun startVoiceCall(friend: FriendUser, hasMicPermission: Boolean) {
        if (friend.id in blockedUidSet) {
            _uiState.update { it.copy(statusBannerMessage = "ব্লক করা ইউজারকে কল করা যাবে না।") }
            return
        }
        callTimerJob?.cancel()
        val channel = when (_uiState.value.connectionState.activeMode) {
            ConnectionMode.AUTO_NEARBY_P2P -> MessageDeliveryChannel.GOOGLE_NEARBY_P2P
            else -> MessageDeliveryChannel.ONLINE_CLOUD_RELAY
        }
        _uiState.update {
            it.copy(
                activeVoiceCall = VoiceCallSession(
                    friend = friend,
                    stage = CallStage.DIALING,
                    durationSeconds = 0,
                    isMuted = false,
                    isSpeakerOn = false,
                    transportChannel = channel,
                    hasMicPermission = hasMicPermission
                )
            )
        }
        callTimerJob = viewModelScope.launch {
            delay(1_100L)
            _uiState.update { state ->
                state.copy(activeVoiceCall = state.activeVoiceCall?.copy(stage = CallStage.RINGING))
            }
            delay(1_400L)
            _uiState.update { state ->
                state.copy(activeVoiceCall = state.activeVoiceCall?.copy(stage = CallStage.CONNECTED))
            }
            while (true) {
                delay(1_000L)
                _uiState.update { state ->
                    val current = state.activeVoiceCall ?: return@update state
                    state.copy(activeVoiceCall = current.copy(durationSeconds = current.durationSeconds + 1))
                }
            }
        }
    }

    fun updateMicPermissionStatus(granted: Boolean) {
        _uiState.update { state ->
            state.copy(activeVoiceCall = state.activeVoiceCall?.copy(hasMicPermission = granted))
        }
    }

    fun toggleCallMute() {
        _uiState.update { state ->
            val call = state.activeVoiceCall ?: return@update state
            state.copy(activeVoiceCall = call.copy(isMuted = !call.isMuted))
        }
    }

    fun toggleCallSpeaker() {
        _uiState.update { state ->
            val call = state.activeVoiceCall ?: return@update state
            state.copy(activeVoiceCall = call.copy(isSpeakerOn = !call.isSpeakerOn))
        }
    }

    fun endVoiceCall() {
        callTimerJob?.cancel()
        callTimerJob = null
        _uiState.update { it.copy(activeVoiceCall = null) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    private fun drawableNameForRes(resId: Int?): String? = when (resId) {
        R.drawable.img_app_icon_fg -> "img_app_icon_fg"
        R.drawable.img_post_night_city -> "img_post_night_city"
        R.drawable.img_post_mesh_waves -> "img_post_mesh_waves"
        R.drawable.img_story_midnight_cafe -> "img_story_midnight_cafe"
        R.drawable.img_profile_banner -> "img_profile_banner"
        else -> null
    }

    private fun resolveDrawableRes(name: String?): Int? = when (name) {
        "img_app_icon_fg" -> R.drawable.img_app_icon_fg
        "img_post_night_city" -> R.drawable.img_post_night_city
        "img_post_mesh_waves" -> R.drawable.img_post_mesh_waves
        "img_story_midnight_cafe" -> R.drawable.img_story_midnight_cafe
        "img_profile_banner" -> R.drawable.img_profile_banner
        else -> null
    }

    fun deleteAccountPermanently(onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteAccountPermanently()
            onComplete(res.isSuccess)
        }
    }

    private fun formatRelativeTimestamp(timestamp: Timestamp?): String {
        val time = timestamp?.toDate()?.time ?: return "Just now"
        val diffMin = ((System.currentTimeMillis() - time) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "Just now"
            diffMin < 60L -> "${diffMin}m ago"
            diffMin < 1440L -> "${diffMin / 60L}h ago"
            else -> "${diffMin / 1440L}d ago"
        }
    }

    private fun formatTime(millis: Long): String {
        return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    }

    override fun onCleared() {
        super.onCleared()
        activeThreadMessagesJob?.cancel()
        networkMonitor.stop()
        prototypeNearby.stopMesh()
        hardwareNearby.stopMesh()
    }
}
