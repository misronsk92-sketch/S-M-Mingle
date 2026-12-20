package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.auth.SessionCheckResult
import com.example.auth.authStateFlow
import com.example.auth.isVerifiedOwnerAccount
import com.example.auth.signOutFromMingle
import com.example.auth.validateSessionAndRefresh
import com.example.data.MingleFirestoreRepository
import com.example.model.FriendUser
import com.example.model.PostType
import com.example.ui.components.ConnectionStatusPill
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.ArchitectureSheetContent
import com.example.ui.screens.InstagramAuthScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BlockListScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.CreateActionOption
import com.example.ui.screens.CreateChooserSheetContent
import com.example.ui.screens.FeedAndStoriesScreen
import com.example.ui.screens.FriendsScreen
import com.example.ui.screens.FriendsSectionTab
import com.example.ui.screens.LevelProgressScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NewPostSheetContent
import com.example.ui.screens.NewReelSheetContent
import com.example.ui.screens.NewStorySheetContent
import com.example.ui.screens.OtpVerificationScreen
import com.example.ui.screens.PrivacySettingsScreen
import com.example.ui.screens.ProfileDesignScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RegistrationScreen
import com.example.ui.screens.SettingsHomeScreen
import com.example.ui.screens.SuccessScreen
import com.example.ui.screens.ViralCongratulationsScreen
import com.example.ui.screens.VoiceCallScreen
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver
import com.example.viewmodel.MingleViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object FeedRoute

@Serializable
object ChatsRoute

@Serializable
data class FriendsRoute(val initialTab: String = FriendsSectionTab.FRIENDS.name)

@Serializable
object ProfileRoute

@Serializable
data class ConversationRoute(val threadId: String)

@Serializable
object SettingsRoute

@Serializable
object ProfileDesignRoute

@Serializable
object PrivacySettingsRoute

@Serializable
object BlockListRoute

@Serializable
data class LevelProgressRoute(val level: Int = 1)

@Serializable
object ViralCongratsRoute

@Serializable
object AdminDashboardRoute

private data class TopLevelNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
    val route: Any
)

private enum class ActiveCreateSheet {
    CHOOSER,
    POST,
    STORY,
    REELS
}

@Composable
fun SSMingleApp() {
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    var sessionNoticeMessage by remember { mutableStateOf<String?>(null) }

    val activeUser = currentUser
    if (activeUser == null) {
        InstagramAuthScreen(
            onAuthSuccess = {
                sessionNoticeMessage = null
            },
            initialBannerMessage = sessionNoticeMessage,
            onDismissInitialBanner = { sessionNoticeMessage = null }
        )
    } else {
        key(activeUser.uid) {
            AuthenticatedSSMingleHost(
                user = activeUser,
                onSessionEnded = { reason ->
                    sessionNoticeMessage = reason
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedSSMingleHost(
    user: FirebaseUser,
    onSessionEnded: (String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MingleViewModel = viewModel(
        key = "mingle_${user.uid}",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MingleViewModel(
                    appContext = app.applicationContext,
                    repository = MingleFirestoreRepository(db),
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName
                )
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    var showArchitectureSheet by remember { mutableStateOf(false) }
    var activeCreateSheet by remember { mutableStateOf<ActiveCreateSheet?>(null) }
    var hasAutoOpenedOwnerDashboard by rememberSaveable(user.uid) { mutableStateOf(false) }
    var sessionValidated by remember(user.uid) { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Verify active Google OAuth session on launch and safely require re-login if ended/revoked
    LaunchedEffect(user.uid) {
        when (val result = validateSessionAndRefresh(user)) {
            is SessionCheckResult.Expired -> {
                onSessionEnded(result.message)
                signOutFromMingle(credentialManager = credentialManager, scope = scope)
            }
            is SessionCheckResult.Valid,
            SessionCheckResult.OfflinePreserved -> {
                sessionValidated = true
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        scope.launch {
            val active = Firebase.auth.currentUser
            if (active == null) {
                onSessionEnded("আপনার লগইন সেশন শেষ হয়েছে। পুনরায় Google দিয়ে লগইন করুন।")
            } else {
                val result = validateSessionAndRefresh(active)
                if (result is SessionCheckResult.Expired) {
                    onSessionEnded(result.message)
                    signOutFromMingle(credentialManager = credentialManager, scope = scope)
                }
            }
        }
    }

    // Automatically open Owner Dashboard when verified Official Owner permissions are present
    LaunchedEffect(
        user.uid,
        sessionValidated,
        uiState.isInitializingAccount,
        uiState.currentUser.isOwner,
        uiState.currentUser.isAdmin
    ) {
        if (sessionValidated &&
            !uiState.isInitializingAccount &&
            !hasAutoOpenedOwnerDashboard &&
            isVerifiedOwnerAccount(Firebase.auth.currentUser ?: user) &&
            uiState.currentUser.isOwner &&
            uiState.currentUser.isAdmin
        ) {
            hasAutoOpenedOwnerDashboard = true
            navController.navigate(AdminDashboardRoute) {
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    LaunchedEffect(uiState.dbErrorMessage) {
        val err = uiState.dbErrorMessage
        if (err != null) {
            snackbarHostState.showSnackbar("Database sync: $err")
        }
    }

    val totalUnreadChats = remember(uiState.chatThreads, uiState.messageRequestsCount) {
        uiState.chatThreads.sumOf { it.unreadCount }
    }
    val currentUserPosts = remember(uiState.posts, uiState.currentUser.id) {
        uiState.posts.filter { it.authorId == uiState.currentUser.id }
    }

    val topLevelItems = listOf(
        TopLevelNavItem(
            label = stringResource(R.string.nav_feed),
            selectedIcon = Icons.Rounded.DynamicFeed,
            unselectedIcon = Icons.Outlined.DynamicFeed,
            testTag = "nav_feed",
            route = FeedRoute
        ),
        TopLevelNavItem(
            label = stringResource(R.string.nav_chats),
            selectedIcon = Icons.Rounded.ChatBubble,
            unselectedIcon = Icons.Outlined.ChatBubbleOutline,
            testTag = "nav_chats",
            route = ChatsRoute
        ),
        TopLevelNavItem(
            label = stringResource(R.string.nav_friends),
            selectedIcon = Icons.Rounded.Group,
            unselectedIcon = Icons.Outlined.Group,
            testTag = "nav_friends",
            route = FriendsRoute(FriendsSectionTab.FRIENDS.name)
        ),
        TopLevelNavItem(
            label = stringResource(R.string.nav_profile),
            selectedIcon = Icons.Rounded.Person,
            unselectedIcon = Icons.Outlined.Person,
            testTag = "nav_profile",
            route = ProfileRoute
        )
    )

    val isFullScreenChildRoute = currentDestination?.let { dest ->
        dest.hasRoute<ConversationRoute>() ||
            dest.hasRoute<SettingsRoute>() ||
            dest.hasRoute<ProfileDesignRoute>() ||
            dest.hasRoute<PrivacySettingsRoute>() ||
            dest.hasRoute<BlockListRoute>() ||
            dest.hasRoute<LevelProgressRoute>() ||
            dest.hasRoute<ViralCongratsRoute>() ||
            dest.hasRoute<AdminDashboardRoute>()
    } == true

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun launchVoiceCall(friend: FriendUser) {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.startVoiceCall(friend, hasMic)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (!isFullScreenChildRoute) {
                    FloatingActionButton(
                        onClick = { activeCreateSheet = ActiveCreateSheet.CHOOSER },
                        containerColor = ElectricBlue,
                        contentColor = IceWhite,
                        shape = CircleShape,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .testTag("open_create_menu_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "তৈরি করুন: পোস্ট, স্টোরি, রিলস",
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            },
            topBar = {
                if (!isFullScreenChildRoute) {
                    SSMingleTopBar(
                        connectionMode = uiState.connectionState.activeMode,
                        queuedCount = uiState.connectionState.queuedOutboxCount,
                        onOpenArchitecture = { showArchitectureSheet = true }
                    )
                }
            },
            bottomBar = {
                if (!useNavigationRail && !isFullScreenChildRoute) {
                    Surface(
                        color = MidnightBase,
                        border = BorderStroke(1.dp, MidnightOutline)
                    ) {
                        NavigationBar(
                            containerColor = Color.Transparent,
                            tonalElevation = 0.dp,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            topLevelItems.forEachIndexed { index, item ->
                                val selected = when (index) {
                                    0 -> currentDestination?.hasRoute<FeedRoute>() == true
                                    1 -> currentDestination?.hasRoute<ChatsRoute>() == true
                                    2 -> currentDestination?.hasRoute<FriendsRoute>() == true
                                    else -> currentDestination?.hasRoute<ProfileRoute>() == true
                                }
                                val badgeCount = when (index) {
                                    1 -> totalUnreadChats
                                    2 -> uiState.incomingRequestsCount
                                    else -> 0
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (badgeCount > 0) {
                                                    Badge(containerColor = ElectricBlue) {
                                                        Text("$badgeCount", color = IceWhite)
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        }
                                    },
                                    label = { Text(item.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = LuminousCyan,
                                        selectedTextColor = IceWhite,
                                        indicatorColor = DeepCobaltContainer,
                                        unselectedIconColor = SlateSilver,
                                        unselectedTextColor = SlateSilver
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail && !isFullScreenChildRoute) {
                    NavigationRail(
                        containerColor = MidnightBase,
                        modifier = Modifier
                            .fillMaxHeight()
                            .navigationBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        topLevelItems.forEachIndexed { index, item ->
                            val selected = when (index) {
                                0 -> currentDestination?.hasRoute<FeedRoute>() == true
                                1 -> currentDestination?.hasRoute<ChatsRoute>() == true
                                2 -> currentDestination?.hasRoute<FriendsRoute>() == true
                                else -> currentDestination?.hasRoute<ProfileRoute>() == true
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = LuminousCyan,
                                    selectedTextColor = IceWhite,
                                    indicatorColor = DeepCobaltContainer,
                                    unselectedIconColor = SlateSilver,
                                    unselectedTextColor = SlateSilver
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = FeedRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<FeedRoute> {
                        FeedAndStoriesScreen(
                            activeStories = uiState.activeStories,
                            expiredStoriesCount = uiState.expiredStoriesCount,
                            nowMillis = uiState.nowMillis,
                            posts = uiState.posts,
                            userName = uiState.currentUser.name,
                            userInitials = uiState.currentUser.initials,
                            userColorHex = uiState.currentUser.avatarSeedHue,
                            userDpUri = uiState.currentUser.dpUri,
                            onToggleLike = viewModel::toggleLike,
                            onAddComment = viewModel::addComment,
                            onPostSeen = viewModel::recordPostView,
                            onOpenCreateMenu = { activeCreateSheet = ActiveCreateSheet.CHOOSER },
                            onOpenStoryComposer = { activeCreateSheet = ActiveCreateSheet.STORY },
                            onMarkStoryViewed = viewModel::markStoryViewed
                        )
                    }

                    composable<ChatsRoute> {
                        ChatListScreen(
                            threads = uiState.chatThreads,
                            connectionState = uiState.connectionState,
                            privacyMode = uiState.currentUser.privacyMode,
                            onSelectOverrideMode = viewModel::setNetworkOverrideMode,
                            onOpenThread = { threadId ->
                                val target = uiState.chatThreads.firstOrNull { it.id == threadId }
                                if (target != null && target.unreadCount > 0 && target.threadStatus != com.example.model.ChatThreadStatus.BLOCKED) {
                                    viewModel.markThreadRead(threadId)
                                }
                                navController.navigate(ConversationRoute(threadId))
                            },
                            onStartVoiceCall = ::launchVoiceCall,
                            onInspectArchitecture = { showArchitectureSheet = true },
                            onAcceptMessageRequest = viewModel::acceptMessageRequest,
                            onDeclineMessageRequest = viewModel::declineMessageRequest,
                            onBlockUser = { thread ->
                                viewModel.blockUser(
                                    targetUid = thread.friend.id,
                                    targetName = thread.friend.name,
                                    targetHandle = thread.friend.handle,
                                    targetInitials = thread.friend.initials,
                                    avatarColorHex = thread.friend.avatarColorHex,
                                    threadId = thread.id
                                )
                            }
                        )
                    }

                    composable<FriendsRoute> { backStack ->
                        val args = backStack.toRoute<FriendsRoute>()
                        val initialTab = runCatching {
                            FriendsSectionTab.valueOf(args.initialTab)
                        }.getOrDefault(FriendsSectionTab.FRIENDS)

                        FriendsScreen(
                            friends = uiState.friends,
                            friendRequests = uiState.friendRequests,
                            connectionState = uiState.connectionState,
                            posts = uiState.posts,
                            initialTab = initialTab,
                            onAcceptRequest = viewModel::acceptFriendRequest,
                            onRejectRequest = viewModel::rejectFriendRequest,
                            onSendFriendRequest = viewModel::sendFriendRequestByHandle,
                            onOpenChatWithFriend = { friend ->
                                viewModel.openChatWithFriend(friend) { threadId ->
                                    navController.navigate(ConversationRoute(threadId))
                                }
                            },
                            onStartVoiceCall = ::launchVoiceCall,
                            onToggleNearbyScan = viewModel::toggleNearbyMeshScan,
                            onConnectNearbyPeer = viewModel::connectNearbyPeer,
                            onToggleRealNearbyHardware = viewModel::toggleRealNearbyHardware,
                            onNearbyPermissionsUpdated = viewModel::refreshNearbyPermissionState
                        )
                    }

                    composable<ProfileRoute> {
                        val isVerifiedOwner = isVerifiedOwnerAccount(Firebase.auth.currentUser ?: user) &&
                            uiState.currentUser.isOwner &&
                            uiState.currentUser.isAdmin
                        ProfileScreen(
                            user = uiState.currentUser,
                            userPosts = currentUserPosts,
                            friendsCount = uiState.friends.size,
                            incomingRequestsCount = uiState.incomingRequestsCount,
                            activeStoriesCount = uiState.activeStories.size,
                            liveStatistics = uiState.liveStatistics,
                            connectionState = uiState.connectionState,
                            integrationItems = uiState.integrationItems,
                            onToggleLike = viewModel::toggleLike,
                            onAddComment = viewModel::addComment,
                            onPostSeen = viewModel::recordPostView,
                            onOpenCreateMenu = { activeCreateSheet = ActiveCreateSheet.CHOOSER },
                            onOpenSettings = { navController.navigate(SettingsRoute) },
                            onOpenAdminDashboard = if (isVerifiedOwner) {
                                { navController.navigate(AdminDashboardRoute) }
                            } else {
                                null
                            },
                            onOpenBengaliFriends = {
                                navController.navigate(FriendsRoute(FriendsSectionTab.FRIENDS.name))
                            },
                            onOpenBengaliFriendRequests = {
                                navController.navigate(FriendsRoute(FriendsSectionTab.REQUESTS.name))
                            },
                            onOpenArchitectureSheet = { showArchitectureSheet = true }
                        )
                    }

                    composable<ConversationRoute> { backStack ->
                        val args = backStack.toRoute<ConversationRoute>()
                        val thread = uiState.chatThreads.firstOrNull { it.id == args.threadId }
                        if (thread != null) {
                            ConversationScreen(
                                thread = thread,
                                connectionState = uiState.connectionState,
                                privacyMode = uiState.currentUser.privacyMode,
                                onObserveMessages = viewModel::observeConversationMessages,
                                onBack = { navController.popBackStack() },
                                onSendMessage = { text -> viewModel.sendMessage(thread.id, text) },
                                onStartVoiceCall = { launchVoiceCall(thread.friend) },
                                onSelectOverrideMode = viewModel::setNetworkOverrideMode,
                                onBlockUser = {
                                    viewModel.blockUser(
                                        targetUid = thread.friend.id,
                                        targetName = thread.friend.name,
                                        targetHandle = thread.friend.handle,
                                        targetInitials = thread.friend.initials,
                                        avatarColorHex = thread.friend.avatarColorHex,
                                        threadId = thread.id
                                    )
                                },
                                onUnblockUser = {
                                    viewModel.unblockUser(thread.friend.id, thread.friend.name)
                                },
                                onAcceptMessageRequest = {
                                    viewModel.acceptMessageRequest(thread.id)
                                }
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    composable<SettingsRoute> {
                        SettingsHomeScreen(
                            user = uiState.currentUser,
                            blockedCount = uiState.blockedUsers.size,
                            liveStatistics = uiState.liveStatistics,
                            levels = uiState.creatorLevels,
                            isViralUnlocked = uiState.isViralUnlocked,
                            onBack = { navController.popBackStack() },
                            onOpenProfileDesign = { navController.navigate(ProfileDesignRoute) },
                            onOpenPrivacySettings = { navController.navigate(PrivacySettingsRoute) },
                            onOpenBlockList = { navController.navigate(BlockListRoute) },
                            onOpenLevel = { lvl -> navController.navigate(LevelProgressRoute(lvl)) },
                            onOpenViralCongrats = { navController.navigate(ViralCongratsRoute) },
                            onOpenAdminDashboard = {
                                if (isVerifiedOwnerAccount(Firebase.auth.currentUser ?: user) &&
                                    uiState.currentUser.isOwner &&
                                    uiState.currentUser.isAdmin
                                ) {
                                    navController.navigate(AdminDashboardRoute)
                                }
                            },
                            onSignOut = {
                                onSessionEnded(null)
                                signOutFromMingle(credentialManager = credentialManager, scope = scope)
                            },
                            onDeleteAccount = {
                                viewModel.deleteAccountPermanently { success ->
                                    if (success) {
                                        onSessionEnded("আপনার অ্যাকাউন্ট ও ডেটা স্থায়ীভাবে মুছে ফেলা হয়েছে।")
                                        signOutFromMingle(credentialManager = credentialManager, scope = scope)
                                    }
                                }
                            }
                        )
                    }

                    composable<AdminDashboardRoute> {
                        val isVerifiedOwner = isVerifiedOwnerAccount(Firebase.auth.currentUser ?: user) &&
                            uiState.currentUser.isOwner &&
                            uiState.currentUser.isAdmin
                        if (isVerifiedOwner) {
                            val postsCount = remember(uiState.posts) {
                                uiState.posts.count { it.postType == PostType.POST }
                            }
                            val reelsCount = remember(uiState.posts) {
                                uiState.posts.count { it.postType == PostType.REEL }
                            }
                            val messagesCount = remember(uiState.chatThreads) {
                                uiState.chatThreads.sumOf { it.messages.size }
                            }
                            AdminDashboardScreen(
                                totalUsers = uiState.adminTotalUsers,
                                newUsersCount = uiState.adminNewUsersCount,
                                officialFollowersCount = uiState.adminOfficialFollowersCount,
                                ownerEmail = user.email,
                                postsCount = postsCount,
                                reelsCount = reelsCount,
                                messagesCount = messagesCount,
                                onSignOut = {
                                    onSessionEnded("নিরাপদভাবে সেশন শেষ করা হয়েছে। পুনরায় প্রবেশ করতে Google দিয়ে লগইন করুন।")
                                    signOutFromMingle(credentialManager = credentialManager, scope = scope)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                navController.popBackStack()
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(ObsidianBlack),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Access Denied: Official Owner Only",
                                    color = SlateSilver
                                )
                            }
                        }
                    }

                    composable<ProfileDesignRoute> {
                        ProfileDesignScreen(
                            user = uiState.currentUser,
                            isSaving = uiState.isSavingSettings,
                            onBack = { navController.popBackStack() },
                            onSaveProfile = { name, bio, dpUri, colorHex ->
                                viewModel.saveProfileDesign(
                                    name = name,
                                    bio = bio,
                                    pickedDpUri = dpUri,
                                    avatarColorHex = colorHex
                                ) { success ->
                                    if (success) navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable<PrivacySettingsRoute> {
                        PrivacySettingsScreen(
                            currentMode = uiState.currentUser.privacyMode,
                            isSaving = uiState.isSavingSettings,
                            onSelectPrivacyMode = viewModel::updatePrivacyMode,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<BlockListRoute> {
                        BlockListScreen(
                            blockedUsers = uiState.blockedUsers,
                            onUnblockUser = { blocked ->
                                viewModel.unblockUser(blocked.uid, blocked.name)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<LevelProgressRoute> { backStack ->
                        val args = backStack.toRoute<LevelProgressRoute>()
                        LevelProgressScreen(
                            selectedLevelNumber = args.level,
                            levels = uiState.creatorLevels,
                            liveStatistics = uiState.liveStatistics,
                            onSelectLevel = { lvl ->
                                navController.navigate(LevelProgressRoute(lvl)) {
                                    popUpTo<LevelProgressRoute> { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable<ViralCongratsRoute> {
                        ViralCongratulationsScreen(
                            user = uiState.currentUser,
                            level3 = uiState.creatorLevels.getOrNull(2),
                            isViralUnlocked = uiState.isViralUnlocked,
                            onClaimViralBadge = viewModel::claimViralBadge,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (uiState.isInitializingAccount) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = LuminousCyan)
            }
        }

        // Full-Screen Voice Calling Overlay
        val activeCall = uiState.activeVoiceCall
        if (activeCall != null) {
            VoiceCallScreen(
                callSession = activeCall,
                onToggleMute = viewModel::toggleCallMute,
                onToggleSpeaker = viewModel::toggleCallSpeaker,
                onMicPermissionResult = viewModel::updateMicPermissionStatus,
                onEndCall = viewModel::endVoiceCall
            )
        }
    }

    if (showArchitectureSheet) {
        ModalBottomSheet(
            onDismissRequest = { showArchitectureSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepNavySurface,
            contentColor = IceWhite
        ) {
            ArchitectureSheetContent(
                connectionState = uiState.connectionState,
                integrationItems = uiState.integrationItems,
                onSelectOverrideMode = viewModel::setNetworkOverrideMode,
                onOpenNearbyRadar = {
                    showArchitectureSheet = false
                    navController.navigate(FriendsRoute(FriendsSectionTab.NEARBY_RADAR.name))
                }
            )
        }
    }

    // 3-Option Create Menu & Sub-Composers (Reels / Story / Post)
    if (activeCreateSheet != null) {
        ModalBottomSheet(
            onDismissRequest = {
                if (!uiState.isPublishingContent) {
                    viewModel.clearPublishError()
                    activeCreateSheet = null
                }
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepNavySurface,
            contentColor = IceWhite
        ) {
            when (activeCreateSheet) {
                ActiveCreateSheet.CHOOSER -> {
                    CreateChooserSheetContent(
                        onSelectOption = { option ->
                            viewModel.clearPublishError()
                            activeCreateSheet = when (option) {
                                CreateActionOption.REELS -> ActiveCreateSheet.REELS
                                CreateActionOption.STORY -> ActiveCreateSheet.STORY
                                CreateActionOption.POST -> ActiveCreateSheet.POST
                            }
                        }
                    )
                }
                ActiveCreateSheet.REELS -> {
                    NewReelSheetContent(
                        isPublishing = uiState.isPublishingContent,
                        publishError = uiState.publishError,
                        onClearError = viewModel::clearPublishError,
                        onPublishReel = { caption, audioLabel, coverResId, videoUri, duration ->
                            viewModel.createReel(
                                caption = caption,
                                audioLabel = audioLabel,
                                coverResId = coverResId,
                                videoUri = videoUri,
                                durationLabel = duration
                            ) {
                                activeCreateSheet = null
                            }
                        }
                    )
                }
                ActiveCreateSheet.STORY -> {
                    NewStorySheetContent(
                        isPublishing = uiState.isPublishingContent,
                        publishError = uiState.publishError,
                        onClearError = viewModel::clearPublishError,
                        onPublishStory = { caption, mediaResId, mediaUri, isVideo ->
                            viewModel.createStory(
                                caption = caption,
                                mediaResId = mediaResId,
                                mediaUri = mediaUri,
                                isVideo = isVideo
                            ) {
                                activeCreateSheet = null
                            }
                        }
                    )
                }
                ActiveCreateSheet.POST -> {
                    NewPostSheetContent(
                        isPublishing = uiState.isPublishingContent,
                        publishError = uiState.publishError,
                        onClearError = viewModel::clearPublishError,
                        onPublish = { text, attachArt, resId, mediaUri ->
                            viewModel.createPost(
                                content = text,
                                includeSampleArt = attachArt,
                                imageResId = resId,
                                mediaUri = mediaUri
                            ) {
                                activeCreateSheet = null
                            }
                        }
                    )
                }
                null -> Unit
            }
        }
    }
}

@Composable
private fun SSMingleTopBar(
    connectionMode: com.example.model.ConnectionMode,
    queuedCount: Int,
    onOpenArchitecture: () -> Unit
) {
    Surface(
        color = MidnightBase,
        border = BorderStroke(1.dp, MidnightOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                    contentDescription = "S M Mingle Chat official logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(LuminousCyan, ElectricBlue)),
                            shape = CircleShape
                        )
                        .testTag("in_app_brand_logo")
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = IceWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            ConnectionStatusPill(
                mode = connectionMode,
                queuedCount = queuedCount,
                onClick = onOpenArchitecture
            )
        }
    }
}
