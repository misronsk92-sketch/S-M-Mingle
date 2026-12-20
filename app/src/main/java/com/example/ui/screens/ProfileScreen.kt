package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.media.MingleMediaContent
import com.example.model.IntegrationCapabilityItem
import com.example.model.LiveStatistics
import com.example.model.Post
import com.example.model.PostType
import com.example.model.PrivacyMode
import com.example.model.UserProfile
import com.example.ui.components.GlowingCard
import com.example.ui.components.IntegrationTierBadge
import com.example.ui.components.MingleAvatar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver
import com.example.viewmodel.ConnectionArchitectureState

private enum class ProfileGridTab {
    POSTS_GRID,
    REELS_GRID,
    ARCHITECTURE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: UserProfile,
    userPosts: List<Post>,
    friendsCount: Int,
    incomingRequestsCount: Int,
    activeStoriesCount: Int,
    liveStatistics: LiveStatistics = LiveStatistics(),
    connectionState: ConnectionArchitectureState,
    integrationItems: List<IntegrationCapabilityItem>,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onPostSeen: (String) -> Unit = {},
    onOpenCreateMenu: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenAdminDashboard: (() -> Unit)? = null,
    onOpenBengaliFriends: () -> Unit,
    onOpenBengaliFriendRequests: () -> Unit,
    onOpenArchitectureSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedGridTab by remember { mutableStateOf(ProfileGridTab.POSTS_GRID) }
    var inspectingPost by remember { mutableStateOf<Post?>(null) }
    var commentTargetPost by remember { mutableStateOf<Post?>(null) }

    val liveInspectingPost = inspectingPost?.let { sel ->
        userPosts.firstOrNull { it.id == sel.id } ?: sel
    }
    val liveCommentPost = commentTargetPost?.let { sel ->
        userPosts.firstOrNull { it.id == sel.id } ?: sel
    }

    val userReels = remember(userPosts) {
        userPosts.filter { it.postType == PostType.REEL }
    }
    val postRows = remember(userPosts) { userPosts.chunked(3) }
    val reelRows = remember(userReels) { userReels.chunked(3) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Banner + Official App Logo + Avatar + Instagram-style Stats
            item(key = "profile_hero") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(164.dp)
                    ) {
                        Image(
                            painter = painterResource(id = user.bannerResId),
                            contentDescription = "Profile banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            ObsidianBlack.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )

                        // Official S M Mingle Chat Logo Pill on Banner (Top-Start)
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.74f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                                    contentDescription = "S M Mingle Chat Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                )
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = IceWhite
                                )
                            }
                        }

                        // Gear-shaped Settings Icon at Top-Right Corner of Profile Header
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.78f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                        ) {
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("profile_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "সেটিংস (Settings)",
                                    tint = IceWhite
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-30).dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MingleAvatar(
                            initials = user.initials,
                            seedColorHex = user.avatarSeedHue,
                            size = 82.dp,
                            hasActiveStoryRing = true,
                            imageUri = user.dpUri
                        )

                        // Instagram-style Profile Counters
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            ProfileStatCounter(
                                count = "${userPosts.size}",
                                label = "Posts",
                                onClick = { selectedGridTab = ProfileGridTab.POSTS_GRID }
                            )
                            ProfileStatCounter(
                                count = "$friendsCount",
                                label = stringResource(R.string.bengali_friends),
                                useBengaliFont = true,
                                onClick = onOpenBengaliFriends
                            )
                            ProfileStatCounter(
                                count = "$incomingRequestsCount",
                                label = "Requests",
                                onClick = onOpenBengaliFriendRequests
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .offset(y = (-16).dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = user.name,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = IceWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (user.isOwner) {
                                        Surface(
                                            color = DeepCobaltContainer,
                                            shape = RoundedCornerShape(999.dp),
                                            border = BorderStroke(1.dp, LuminousCyan),
                                            modifier = Modifier.testTag("profile_official_owner_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Verified,
                                                    contentDescription = "Official Owner",
                                                    tint = LuminousCyan,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "অফিসিয়াল ওনার",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = BengaliFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = LuminousCyan
                                                )
                                            }
                                        }
                                    }
                                    if (user.viralBadgeAwarded) {
                                        Surface(
                                            color = AmberContainer,
                                            shape = RoundedCornerShape(999.dp),
                                            border = BorderStroke(1.dp, AmberNearby),
                                            modifier = Modifier.testTag("profile_viral_badge")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Verified,
                                                    contentDescription = "Viral Badge",
                                                    tint = AmberNearby,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "ভাইরাল",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = BengaliFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = AmberNearby
                                                )
                                            }
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = user.handle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = LuminousCyan
                                    )
                                    Surface(
                                        color = if (user.privacyMode == PrivacyMode.PRIVATE) DeepCobaltContainer else EmeraldContainer,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Text(
                                            text = if (user.privacyMode == PrivacyMode.PRIVATE) "প্রাইভেট" else "পাবলিক",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                                            color = if (user.privacyMode == PrivacyMode.PRIVATE) LuminousCyan else EmeraldOnline,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = DeepCobaltContainer,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onOpenArchitectureSheet)
                            ) {
                                Text(
                                    text = connectionState.activeMode.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IceWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Text(
                            text = user.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceWhite.copy(alpha = 0.9f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = SlateSilver,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${user.city} · $activeStoriesCount active 24h stories",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateSilver
                            )
                        }
                    }
                }
            }

            // Exclusive Super Admin Dashboard CTA (Visible ONLY to verified Official Owner)
            if (user.isOwner && user.isAdmin && onOpenAdminDashboard != null) {
                item(key = "profile_super_admin_cta") {
                    Surface(
                        color = CobaltSurfaceElevated,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, LuminousCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("profile_super_admin_button")
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAdminDashboard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Super Admin Dashboard",
                                tint = LuminousCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Super Admin Dashboard (সুপার অ্যাডমিন ড্যাশবোর্ড)",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = LuminousCyan
                            )
                        }
                    }
                }
            }

            // Prominent "+ Create" button inside User's Profile
            item(key = "profile_create_cta") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("profile_create_button")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenCreateMenu)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ElectricBlue, DeepCobaltContainer)
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Create Reels, Story, or Post",
                            tint = IceWhite,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+ Create  ·  Reels, Story & Post",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IceWhite
                        )
                    }
                }
            }

            // Live Statistics Card (7 Real Database Metrics)
            item(key = "profile_live_statistics") {
                LiveStatisticsSummaryCard(
                    stats = liveStatistics,
                    onOpenSettingsLevels = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }

            // Bengali Profile Actions: "বন্ধু" and "বন্ধুকে রিকোয়েস্ট"
            item(key = "bengali_profile_actions") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BengaliActionTile(
                        bengaliTitle = stringResource(R.string.bengali_friends),
                        englishSubtitle = "Friends",
                        countText = "$friendsCount",
                        icon = Icons.Rounded.Group,
                        onClick = onOpenBengaliFriends,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_bengali_friends_card")
                    )
                    BengaliActionTile(
                        bengaliTitle = stringResource(R.string.bengali_friend_requests),
                        englishSubtitle = "Friend Requests",
                        countText = "$incomingRequestsCount",
                        icon = Icons.Rounded.PersonAdd,
                        onClick = onOpenBengaliFriendRequests,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_bengali_requests_card")
                    )
                }
            }

            // Instagram-Style Profile Tabs (Posts Grid / Reels / System)
            item(key = "profile_instagram_tabs") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MidnightOutline.copy(alpha = 0.7f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightBase)
                    ) {
                        ProfileTabIconItem(
                            icon = Icons.Rounded.GridView,
                            label = "Posts (${userPosts.size})",
                            selected = selectedGridTab == ProfileGridTab.POSTS_GRID,
                            onClick = { selectedGridTab = ProfileGridTab.POSTS_GRID },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_tab_posts_grid")
                        )
                        ProfileTabIconItem(
                            icon = Icons.Rounded.MovieCreation,
                            label = "রিলস (${userReels.size})",
                            selected = selectedGridTab == ProfileGridTab.REELS_GRID,
                            useBengaliFont = true,
                            onClick = { selectedGridTab = ProfileGridTab.REELS_GRID },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_tab_reels_grid")
                        )
                        ProfileTabIconItem(
                            icon = Icons.Rounded.Architecture,
                            label = "System",
                            selected = selectedGridTab == ProfileGridTab.ARCHITECTURE,
                            onClick = { selectedGridTab = ProfileGridTab.ARCHITECTURE },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_tab_system")
                        )
                    }
                    HorizontalDivider(color = MidnightOutline.copy(alpha = 0.7f))
                }
            }

            // Tab Content
            when (selectedGridTab) {
                ProfileGridTab.POSTS_GRID -> {
                    if (postRows.isEmpty()) {
                        item(key = "empty_profile_posts") {
                            EmptyProfileGridCard(
                                message = "No posts yet. Tap + to publish a পোস্ট, স্টোরি, or রিলস!",
                                onOpenCreateMenu = onOpenCreateMenu
                            )
                        }
                    } else {
                        items(postRows, key = { row -> row.joinToString("_") { it.id } }) { rowPosts ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                rowPosts.forEach { post ->
                                    InstagramPostGridTile(
                                        post = post,
                                        isVerticalReelTile = false,
                                        onClick = { inspectingPost = post },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowPosts.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                ProfileGridTab.REELS_GRID -> {
                    if (reelRows.isEmpty()) {
                        item(key = "empty_profile_reels") {
                            EmptyProfileGridCard(
                                message = "No রিলস yet. Tap + and choose রিলস to share your first reel!",
                                onOpenCreateMenu = onOpenCreateMenu
                            )
                        }
                    } else {
                        items(reelRows, key = { row -> "reel_" + row.joinToString("_") { it.id } }) { rowReels ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                rowReels.forEach { reel ->
                                    InstagramPostGridTile(
                                        post = reel,
                                        isVerticalReelTile = true,
                                        onClick = { inspectingPost = reel },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(3 - rowReels.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                ProfileGridTab.ARCHITECTURE -> {
                    item(key = "integration_separation_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Architecture & Integration Boundaries",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IceWhite
                                )
                                Text(
                                    text = "Prototype features vs cloud backend & device-to-device radio",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateSilver
                                )
                            }
                            Button(
                                onClick = onOpenArchitectureSheet,
                                colors = ButtonDefaults.buttonColors(containerColor = CobaltSurfaceElevated),
                                border = BorderStroke(1.dp, MidnightOutline),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Network", color = LuminousCyan)
                            }
                        }
                    }

                    items(integrationItems, key = { it.id }) { item ->
                        GlowingCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IceWhite,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IntegrationTierBadge(tier = item.tier)
                                }
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateSilver
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Instagram-style Post / Reel Detail Viewer Sheet when tapping a Profile grid tile
    if (liveInspectingPost != null) {
        ModalBottomSheet(
            onDismissRequest = { inspectingPost = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepNavySurface,
            contentColor = IceWhite
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                PostFeedCard(
                    post = liveInspectingPost,
                    onToggleLike = { onToggleLike(liveInspectingPost.id) },
                    onOpenComments = { commentTargetPost = liveInspectingPost },
                    onPostSeen = { onPostSeen(liveInspectingPost.id) }
                )
            }
        }
    }

    if (liveCommentPost != null) {
        ModalBottomSheet(
            onDismissRequest = { commentTargetPost = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepNavySurface,
            contentColor = IceWhite
        ) {
            CommentsSheetContent(
                post = liveCommentPost,
                onSubmitComment = { text -> onAddComment(liveCommentPost.id, text) }
            )
        }
    }
}

@Composable
private fun ProfileStatCounter(
    count: String,
    label: String,
    useBengaliFont: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(
            text = count,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = IceWhite
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = if (useBengaliFont) BengaliFontFamily else MaterialTheme.typography.labelSmall.fontFamily
            ),
            color = SlateSilver
        )
    }
}

@Composable
private fun ProfileTabIconItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    useBengaliFont: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(top = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) LuminousCyan else SlateSilver,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = if (useBengaliFont) BengaliFontFamily else MaterialTheme.typography.labelMedium.fontFamily
                ),
                color = if (selected) IceWhite else SlateSilver,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(if (selected) LuminousCyan else Color.Transparent)
        )
    }
}

@Composable
private fun InstagramPostGridTile(
    post: Post,
    isVerticalReelTile: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(if (isVerticalReelTile) 0.75f else 1f)
            .background(CobaltSurfaceElevated)
            .border(0.5.dp, MidnightOutline)
            .testTag("profile_grid_tile_${post.id}")
            .clickable(onClick = onClick)
    ) {
        if (post.imageResId != null || post.mediaUri != null) {
            MingleMediaContent(
                mediaUri = post.mediaUri,
                fallbackResId = post.imageResId,
                isVideo = post.isVideo || post.postType == PostType.REEL,
                contentDescription = post.content,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                ObsidianBlack.copy(alpha = 0.55f)
                            )
                        )
                    )
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(DeepCobaltContainer, MidnightBase)
                        )
                    )
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.labelSmall,
                    color = IceWhite,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (post.postType == PostType.REEL) {
            Surface(
                color = ObsidianBlack.copy(alpha = 0.65f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Reel",
                        tint = AmberNearby,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "👁 ${post.viewCount}",
                style = MaterialTheme.typography.labelSmall,
                color = IceWhite
            )
            Text(
                text = if (post.postType == PostType.REEL) {
                    "${post.reelDurationLabel ?: "0:15"} · ♥ ${post.likeCount}"
                } else {
                    "♥ ${post.likeCount} · 💬 ${post.comments.size}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = IceWhite
            )
        }
    }
}

@Composable
private fun EmptyProfileGridCard(
    message: String,
    onOpenCreateMenu: () -> Unit
) {
    GlowingCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                color = SlateSilver
            )
            Button(
                onClick = onOpenCreateMenu,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("তৈরি করুন (+)", fontFamily = BengaliFontFamily, color = IceWhite)
            }
        }
    }
}

@Composable
private fun BengaliActionTile(
    bengaliTitle: String,
    englishSubtitle: String,
    countText: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlowingCard(
        borderColor = ElectricBlue.copy(alpha = 0.55f),
        backgroundColor = CobaltSurfaceElevated,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DeepCobaltContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = bengaliTitle,
                            tint = LuminousCyan,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                Text(
                    text = countText,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = LuminousCyan
                )
            }

            Column {
                Text(
                    text = bengaliTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IceWhite
                )
                Text(
                    text = englishSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
        }
    }
}

@Composable
fun LiveStatisticsSummaryCard(
    stats: LiveStatistics,
    onOpenSettingsLevels: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GlowingCard(
        borderColor = LuminousCyan.copy(alpha = 0.35f),
        backgroundColor = CobaltSurfaceElevated,
        modifier = modifier.testTag("live_statistics_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Insights,
                        contentDescription = "Live Statistics",
                        tint = LuminousCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "লাইভ পরিসংখ্যান · Live Statistics",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IceWhite
                    )
                }
                if (onOpenSettingsLevels != null) {
                    Text(
                        text = "লেভেল দেখুন",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = BengaliFontFamily),
                        color = LuminousCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenSettingsLevels)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiveStatTile("বন্ধু", "${stats.totalFriends}", Modifier.weight(1f))
                LiveStatTile("পোস্ট", "${stats.totalPosts}", Modifier.weight(1f))
                LiveStatTile("রিলস", "${stats.totalReels}", Modifier.weight(1f))
                LiveStatTile("ভিউ", "${stats.totalViews}", Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LiveStatTile("লাইক", "${stats.totalLikes}", Modifier.weight(1f))
                LiveStatTile("কমেন্ট", "${stats.totalComments}", Modifier.weight(1f))
                LiveStatTile("স্টোরি ভিউ", "${stats.totalStoryViews}", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun LiveStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MidnightBase,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MidnightOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = LuminousCyan,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                color = SlateSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
