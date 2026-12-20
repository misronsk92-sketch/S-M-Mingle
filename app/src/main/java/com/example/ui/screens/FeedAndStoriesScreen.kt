package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.media.MingleMediaContent
import com.example.model.Post
import com.example.model.PostType
import com.example.model.Story
import com.example.ui.components.GlowingCard
import com.example.ui.components.MingleAvatar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LikeRose
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver

private enum class FeedSectionFilter(val label: String) {
    ALL("All"),
    POSTS("Posts"),
    REELS("Reels")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedAndStoriesScreen(
    activeStories: List<Story>,
    expiredStoriesCount: Int,
    nowMillis: Long,
    posts: List<Post>,
    userName: String,
    userInitials: String,
    userColorHex: Long,
    userDpUri: String? = null,
    onToggleLike: (String) -> Unit,
    onAddComment: (String, String) -> Unit,
    onPostSeen: (String) -> Unit = {},
    onOpenCreateMenu: () -> Unit,
    onOpenStoryComposer: () -> Unit,
    onMarkStoryViewed: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedPostForComments by remember { mutableStateOf<Post?>(null) }
    var viewingStoryIndex by remember { mutableIntStateOf(-1) }
    var selectedFilter by remember { mutableStateOf(FeedSectionFilter.ALL) }

    val filteredPosts = remember(posts, selectedFilter) {
        when (selectedFilter) {
            FeedSectionFilter.ALL -> posts
            FeedSectionFilter.POSTS -> posts.filter { it.postType == PostType.POST }
            FeedSectionFilter.REELS -> posts.filter { it.postType == PostType.REEL }
        }
    }

    val liveCommentPost = selectedPostForComments?.let { sel ->
        posts.firstOrNull { it.id == sel.id } ?: sel
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 104.dp, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Stories Bar Header & Horizontal Strip
            item(key = "stories_section") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "24h Stories",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite
                        )
                        Surface(
                            color = DeepCobaltContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, MidnightOutline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HourglassBottom,
                                    contentDescription = "24-hour expiration active",
                                    tint = LuminousCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (expiredStoriesCount > 0) {
                                        "${activeStories.size} active · $expiredStoriesCount expired"
                                    } else {
                                        "Auto-expires in 24h"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuminousCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "add_story_tile") {
                            AddStoryTile(
                                initials = userInitials,
                                seedColorHex = userColorHex,
                                imageUri = userDpUri,
                                onClick = onOpenStoryComposer
                            )
                        }
                        itemsIndexed(activeStories, key = { _, story -> story.id }) { index, story ->
                            StoryAvatarItem(
                                story = story,
                                nowMillis = nowMillis,
                                onClick = {
                                    onMarkStoryViewed(story.id)
                                    viewingStoryIndex = index
                                }
                            )
                        }
                    }
                }
            }

            // Quick 3-Option Composer Prompt (Post / Story / Reels)
            item(key = "composer_prompt") {
                GlowingCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("create_post_prompt")
                        .clickable(onClick = onOpenCreateMenu),
                    borderColor = ElectricBlue.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MingleAvatar(
                            initials = userInitials,
                            seedColorHex = userColorHex,
                            size = 40.dp,
                            imageUri = userDpUri
                        )
                        Text(
                            text = "Share a Post, Story, or রিলস, ${userName.substringBefore(" ")}...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateSilver,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = DeepCobaltContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = "Create options",
                                    tint = LuminousCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Create",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IceWhite
                                )
                            }
                        }
                    }
                }
            }

            // Feed Section Filter (All / Posts / Reels)
            item(key = "feed_filter_row") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FeedSectionFilter.entries) { filter ->
                        val selected = selectedFilter == filter
                        FilterChip(
                            selected = selected,
                            onClick = { selectedFilter = filter },
                            label = {
                                val count = when (filter) {
                                    FeedSectionFilter.ALL -> posts.size
                                    FeedSectionFilter.POSTS -> posts.count { it.postType == PostType.POST }
                                    FeedSectionFilter.REELS -> posts.count { it.postType == PostType.REEL }
                                }
                                Text("${filter.label} ($count)")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ElectricBlue,
                                selectedLabelColor = IceWhite,
                                containerColor = CobaltSurfaceElevated,
                                labelColor = SlateSilver
                            ),
                            modifier = Modifier.testTag("feed_filter_${filter.name}")
                        )
                    }
                }
            }

            // Feed Posts & Reels
            items(filteredPosts, key = { it.id }) { post ->
                PostFeedCard(
                    post = post,
                    onToggleLike = { onToggleLike(post.id) },
                    onOpenComments = { selectedPostForComments = post },
                    onPostSeen = { onPostSeen(post.id) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Story Viewer Full-Screen Overlay
        if (viewingStoryIndex in activeStories.indices) {
            StoryViewerOverlay(
                stories = activeStories,
                initialIndex = viewingStoryIndex,
                nowMillis = nowMillis,
                onMarkViewed = onMarkStoryViewed,
                onDismiss = { viewingStoryIndex = -1 }
            )
        }
    }

    // Comments Bottom Sheet
    if (liveCommentPost != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedPostForComments = null },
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
private fun AddStoryTile(
    initials: String,
    seedColorHex: Long,
    imageUri: String? = null,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .testTag("add_story_button")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
            MingleAvatar(
                initials = initials,
                seedColorHex = seedColorHex,
                size = 54.dp,
                imageUri = imageUri
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add 24-hour story",
                    tint = IceWhite,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Your Story",
            style = MaterialTheme.typography.labelSmall,
            color = IceWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "24h TTL",
            style = MaterialTheme.typography.labelSmall,
            color = LuminousCyan
        )
    }
}

@Composable
private fun StoryAvatarItem(
    story: Story,
    nowMillis: Long,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .testTag("story_item_${story.id}")
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        MingleAvatar(
            initials = story.authorInitials,
            seedColorHex = story.avatarColorHex,
            size = 54.dp,
            hasActiveStoryRing = true,
            isStoryViewed = story.isViewed
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = story.authorName,
            style = MaterialTheme.typography.labelSmall,
            color = IceWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = story.remainingTimeLabel(nowMillis),
            style = MaterialTheme.typography.labelSmall,
            color = SlateSilver,
            maxLines = 1
        )
    }
}

@Composable
fun PostFeedCard(
    post: Post,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onPostSeen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LaunchedEffect(post.id) {
        onPostSeen()
    }

    val heartColor by animateColorAsState(
        targetValue = if (post.isLiked) LikeRose else SlateSilver,
        label = "heartColor"
    )
    val heartScale by animateFloatAsState(
        targetValue = if (post.isLiked) 1.15f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "heartScale"
    )

    GlowingCard(
        borderColor = if (post.postType == PostType.REEL) AmberNearby.copy(alpha = 0.45f) else MidnightOutline,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MingleAvatar(
                    initials = post.authorInitials,
                    seedColorHex = post.avatarColorHex,
                    size = 44.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = post.authorName,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                    Text(
                        text = "${post.authorHandle} · ${post.timeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSilver
                    )
                }
                Surface(
                    color = if (post.postType == PostType.REEL) AmberContainer else CobaltSurfaceElevated,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(
                        1.dp,
                        if (post.postType == PostType.REEL) AmberNearby.copy(alpha = 0.5f) else MidnightOutline
                    )
                ) {
                    Text(
                        text = if (post.postType == PostType.REEL) "REEL" else post.transportTag,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (post.postType == PostType.REEL) AmberNearby else LuminousCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = post.content,
                style = MaterialTheme.typography.bodyLarge,
                color = IceWhite
            )

            if (post.imageResId != null || post.mediaUri != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (post.postType == PostType.REEL) 250.dp else 196.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    MingleMediaContent(
                        mediaUri = post.mediaUri,
                        fallbackResId = post.imageResId,
                        isVideo = post.isVideo || post.postType == PostType.REEL,
                        contentDescription = "Post visual by ${post.authorName}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (post.postType == PostType.REEL) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Transparent,
                                            ObsidianBlack.copy(alpha = 0.72f)
                                        )
                                    )
                                )
                        )
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.65f),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .size(54.dp)
                                .align(Alignment.Center)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Reel preview",
                                    tint = IceWhite,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = LuminousCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = post.reelAudioLabel ?: "Original Reel Audio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IceWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                color = ObsidianBlack.copy(alpha = 0.75f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MovieCreation,
                                        contentDescription = null,
                                        tint = AmberNearby,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = post.reelDurationLabel ?: "0:15",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IceWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MidnightOutline.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = if (post.isLiked) LikeRose.copy(alpha = 0.14f) else Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("like_button_${post.id}")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleLike)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (post.isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (post.isLiked) "Unlike post" else "Like post",
                                tint = heartColor,
                                modifier = Modifier
                                    .size(20.dp)
                                    .scale(heartScale)
                            )
                            Text(
                                text = "${post.likeCount}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (post.isLiked) LikeRose else SlateSilver
                            )
                        }
                    }

                    Surface(
                        color = Color.Transparent,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("comment_button_${post.id}")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenComments)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ChatBubbleOutline,
                                contentDescription = "Comments",
                                tint = LuminousCyan,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                text = "${post.comments.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = IceWhite
                            )
                        }
                    }
                }

                Surface(
                    color = CobaltSurfaceElevated.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, MidnightOutline),
                    modifier = Modifier.testTag("view_count_${post.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = "Views count",
                            tint = LuminousCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${post.viewCount} views",
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateSilver
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StoryViewerOverlay(
    stories: List<Story>,
    initialIndex: Int,
    nowMillis: Long,
    onMarkViewed: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showViewersSheet by remember { mutableStateOf(false) }
    BackHandler {
        if (showViewersSheet) {
            showViewersSheet = false
        } else {
            onDismiss()
        }
    }
    var currentIndex by remember(initialIndex) { mutableIntStateOf(initialIndex.coerceIn(0, stories.lastIndex)) }
    val story = stories.getOrNull(currentIndex) ?: return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
    ) {
        if (story.mediaResId != null || story.mediaUri != null) {
            MingleMediaContent(
                mediaUri = story.mediaUri,
                fallbackResId = story.mediaResId,
                isVideo = story.isVideo,
                contentDescription = story.caption,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ObsidianBlack.copy(alpha = 0.72f),
                                Color.Transparent,
                                ObsidianBlack.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val progress = when {
                            idx < currentIndex -> 1f
                            idx == currentIndex -> 0.75f
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            color = LuminousCyan,
                            trackColor = IceWhite.copy(alpha = 0.25f),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MingleAvatar(
                            initials = story.authorInitials,
                            seedColorHex = story.avatarColorHex,
                            size = 40.dp
                        )
                        Column {
                            Text(
                                text = story.authorName,
                                style = MaterialTheme.typography.titleMedium,
                                color = IceWhite
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = "Remaining time",
                                    tint = LuminousCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "24h Story · ${story.remainingTimeLabel(nowMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LuminousCyan
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_story_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close story",
                            tint = IceWhite
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MidnightBase.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MidnightOutline)
                ) {
                    Text(
                        text = story.caption,
                        style = MaterialTheme.typography.bodyLarge,
                        color = IceWhite,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                // Story Viewers count & list button
                Surface(
                    color = DeepCobaltContainer.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("story_viewers_button")
                        .clip(RoundedCornerShape(999.dp))
                        .clickable { showViewersSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = "Story viewers",
                            tint = LuminousCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${maxOf(story.viewCount, story.viewers.size)} Views · Viewers list",
                            style = MaterialTheme.typography.labelLarge,
                            color = IceWhite
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            if (currentIndex > 0) {
                                currentIndex--
                                onMarkViewed(stories[currentIndex].id)
                            }
                        },
                        enabled = currentIndex > 0
                    ) {
                        Text("Previous", color = if (currentIndex > 0) LuminousCyan else MutedSteel)
                    }
                    FilterChip(
                        selected = true,
                        onClick = { showViewersSheet = true },
                        label = { Text("${currentIndex + 1} / ${stories.size}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepCobaltContainer,
                            selectedLabelColor = IceWhite
                        )
                    )
                    TextButton(
                        onClick = {
                            if (currentIndex < stories.lastIndex) {
                                currentIndex++
                                onMarkViewed(stories[currentIndex].id)
                            } else {
                                onDismiss()
                            }
                        }
                    ) {
                        Text(
                            text = if (currentIndex < stories.lastIndex) "Next" else "Done",
                            color = LuminousCyan
                        )
                    }
                }
            }
        }
    }

    if (showViewersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showViewersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = DeepNavySurface,
            contentColor = IceWhite
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Story Viewers (${maxOf(story.viewCount, story.viewers.size)})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IceWhite
                )
                if (story.viewers.isEmpty()) {
                    Text(
                        text = "No viewers recorded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateSilver
                    )
                } else {
                    story.viewers.forEach { viewer ->
                        Surface(
                            color = CobaltSurfaceElevated,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MidnightOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MingleAvatar(
                                    initials = viewer.initials,
                                    seedColorHex = 0xFF2563EB,
                                    size = 38.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = viewer.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IceWhite
                                    )
                                    Text(
                                        text = "Viewed ${viewer.viewedTimeLabel}",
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
    }
}
