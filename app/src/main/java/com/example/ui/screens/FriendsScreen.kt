package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FriendRequest
import com.example.model.FriendUser
import com.example.model.NearbyPeerInfo
import com.example.model.Post
import com.example.model.PostType
import com.example.model.PresenceStatus
import com.example.model.RequestDirection
import com.example.network.NearbyPermissionsHelper
import com.example.ui.components.GlowingCard
import com.example.ui.components.MingleAvatar
import com.example.ui.components.TransportArchitectureCallout
import com.example.ui.theme.*
import com.example.viewmodel.ConnectionArchitectureState

enum class FriendsSectionTab {
    FRIENDS,
    REQUESTS,
    NEARBY_RADAR
}

@Composable
fun FriendsScreen(
    friends: List<FriendUser>,
    friendRequests: List<FriendRequest>,
    connectionState: ConnectionArchitectureState,
    posts: List<Post> = emptyList(),
    initialTab: FriendsSectionTab = FriendsSectionTab.FRIENDS,
    onAcceptRequest: (String) -> Unit,
    onRejectRequest: (String) -> Unit,
    onSendFriendRequest: (String, String) -> Unit,
    onOpenChatWithFriend: (FriendUser) -> Unit,
    onStartVoiceCall: (FriendUser) -> Unit,
    onToggleNearbyScan: () -> Unit,
    onConnectNearbyPeer: (String) -> Unit,
    onToggleRealNearbyHardware: (Boolean) -> Unit,
    onNearbyPermissionsUpdated: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var searchSubTab by remember { mutableStateOf("FRIENDS") } // "FRIENDS" or "VIDEOS"
    var showSendRequestBox by remember { mutableStateOf(false) }
    var requestNameInput by remember { mutableStateOf("") }
    var requestHandleInput by remember { mutableStateOf("") }

    val nearbyPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onNearbyPermissionsUpdated()
    }

    val incomingRequests = friendRequests.filter { it.direction == RequestDirection.INCOMING }
    val outgoingRequests = friendRequests.filter { it.direction == RequestDirection.OUTGOING }
    val filteredFriends = remember(friends, searchQuery) {
        if (searchQuery.isBlank()) friends
        else friends.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.handle.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredVideos = remember(posts, searchQuery) {
        posts.filter {
            it.postType == PostType.REEL || it.imageResId != null || it.mediaUri != null
        }.let { list ->
            if (searchQuery.isBlank()) list
            else list.filter {
                it.authorName.contains(searchQuery, ignoreCase = true) ||
                    it.content.contains(searchQuery, ignoreCase = true) ||
                    (it.reelAudioLabel?.contains(searchQuery, ignoreCase = true) == true)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter)
        ) {
            // Segmented Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SectionTabChip(
                    label = "${stringResource(R.string.bengali_friends)} (${friends.size})",
                    selected = selectedTab == FriendsSectionTab.FRIENDS,
                    useBengaliFont = true,
                    onClick = { selectedTab = FriendsSectionTab.FRIENDS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_friends_list")
                )
                SectionTabChip(
                    label = "Requests (${incomingRequests.size})",
                    selected = selectedTab == FriendsSectionTab.REQUESTS,
                    useBengaliFont = false,
                    onClick = { selectedTab = FriendsSectionTab.REQUESTS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_friend_requests")
                )
                SectionTabChip(
                    label = "Nearby (${connectionState.nearbyPeers.size})",
                    selected = selectedTab == FriendsSectionTab.NEARBY_RADAR,
                    useBengaliFont = false,
                    onClick = { selectedTab = FriendsSectionTab.NEARBY_RADAR },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_nearby_radar")
                )
            }

            when (selectedTab) {
                FriendsSectionTab.FRIENDS -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "friends_search") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search search",
                                            tint = SlateSilver
                                        )
                                    },
                                    placeholder = { Text("Search Friends or Videos...", color = SlateSilver) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ElectricBlue,
                                        unfocusedBorderColor = MidnightOutline,
                                        focusedTextColor = IceWhite,
                                        unfocusedTextColor = IceWhite,
                                        focusedContainerColor = MidnightBase,
                                        unfocusedContainerColor = MidnightBase
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("friends_search_input")
                                )

                                // Advanced Search Sub-Tabs (A. Friends vs B. Videos)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = searchSubTab == "FRIENDS",
                                        onClick = { searchSubTab = "FRIENDS" },
                                        label = { Text("👥 Friends (${filteredFriends.size})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricBlue,
                                            selectedLabelColor = IceWhite,
                                            containerColor = MidnightBase,
                                            labelColor = SlateSilver
                                        )
                                    )
                                    FilterChip(
                                        selected = searchSubTab == "VIDEOS",
                                        onClick = { searchSubTab = "VIDEOS" },
                                        label = { Text("🎬 Videos (${filteredVideos.size})") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricBlue,
                                            selectedLabelColor = IceWhite,
                                            containerColor = MidnightBase,
                                            labelColor = SlateSilver
                                        )
                                    )
                                }
                            }
                        }

                        if (searchSubTab == "FRIENDS") {
                            if (filteredFriends.isEmpty()) {
                                item(key = "friends_empty") {
                                    GlowingCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "No matching friends found.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SlateSilver,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filteredFriends, key = { it.id }) { friend ->
                                    FriendItemCard(
                                        friend = friend,
                                        onChatClick = { onOpenChatWithFriend(friend) },
                                        onCallClick = { onStartVoiceCall(friend) }
                                    )
                                }
                            }
                        } else {
                            if (filteredVideos.isEmpty()) {
                                item(key = "videos_empty") {
                                    GlowingCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "No matching videos or reels found.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SlateSilver,
                                            modifier = Modifier.padding(20.dp)
                                        )
                                    }
                                }
                            } else {
                                items(filteredVideos, key = { it.id }) { post ->
                                    GlowingCard(
                                        borderColor = LuminousCyan.copy(alpha = 0.4f),
                                        backgroundColor = CobaltSurfaceElevated,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Surface(
                                                    color = DeepCobaltContainer,
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(imageVector = Icons.Rounded.Movie, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(20.dp))
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(text = post.authorName, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                                    Text(text = post.authorHandle, style = MaterialTheme.typography.labelSmall, color = LuminousCyan)
                                                }
                                                Surface(color = MidnightBase, shape = RoundedCornerShape(999.dp)) {
                                                    Text(text = "${post.likeCount} Likes", style = MaterialTheme.typography.labelSmall, color = SlateSilver, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                }
                                            }
                                            Text(
                                                text = post.content,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = IceWhite
                                            )
                                            if (post.reelAudioLabel != null) {
                                                Text(
                                                    text = "🎵 ${post.reelAudioLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LuminousCyan
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }

                FriendsSectionTab.REQUESTS -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "send_request_card") {
                            GlowingCard(
                                borderColor = ElectricBlue.copy(alpha = 0.4f),
                                modifier = Modifier.fillMaxWidth()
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.bengali_friend_requests),
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = BengaliFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = LuminousCyan
                                            )
                                            Text(
                                                text = "Send a friend request or respond below",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SlateSilver
                                            )
                                        }
                                        Button(
                                            onClick = { showSendRequestBox = !showSendRequestBox },
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("toggle_send_request_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PersonAdd,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (showSendRequestBox) "Close" else "New")
                                        }
                                    }

                                    if (showSendRequestBox) {
                                        OutlinedTextField(
                                            value = requestNameInput,
                                            onValueChange = { requestNameInput = it },
                                            label = { Text("Friend Name") },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = ElectricBlue,
                                                unfocusedBorderColor = MidnightOutline,
                                                focusedTextColor = IceWhite,
                                                unfocusedTextColor = IceWhite
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        OutlinedTextField(
                                            value = requestHandleInput,
                                            onValueChange = { requestHandleInput = it },
                                            label = { Text("Handle (e.g. @tasnim)") },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = ElectricBlue,
                                                unfocusedBorderColor = MidnightOutline,
                                                focusedTextColor = IceWhite,
                                                unfocusedTextColor = IceWhite
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Button(
                                            onClick = {
                                                onSendFriendRequest(requestNameInput, requestHandleInput)
                                                requestNameInput = ""
                                                requestHandleInput = ""
                                                showSendRequestBox = false
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("confirm_send_request_button")
                                        ) {
                                            Text("Send বন্ধুকে রিকোয়েস্ট", fontFamily = BengaliFontFamily)
                                        }
                                    }
                                }
                            }
                        }

                        if (incomingRequests.isNotEmpty()) {
                            item(key = "incoming_header") {
                                Text(
                                    text = "Incoming Requests (${incomingRequests.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IceWhite,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(incomingRequests, key = { it.id }) { req ->
                                IncomingRequestCard(
                                    request = req,
                                    onAccept = { onAcceptRequest(req.id) },
                                    onReject = { onRejectRequest(req.id) }
                                )
                            }
                        }

                        if (outgoingRequests.isNotEmpty()) {
                            item(key = "outgoing_header") {
                                Text(
                                    text = "Sent Requests (${outgoingRequests.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SlateSilver,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(outgoingRequests, key = { it.id }) { req ->
                                OutgoingRequestCard(
                                    request = req,
                                    onCancel = { onRejectRequest(req.id) }
                                )
                            }
                        }

                        if (incomingRequests.isEmpty() && outgoingRequests.isEmpty()) {
                            item(key = "requests_empty") {
                                GlowingCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "All caught up! No pending friend requests.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateSilver,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }

                FriendsSectionTab.NEARBY_RADAR -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item(key = "nearby_architecture_note") {
                            TransportArchitectureCallout(
                                title = "Google Nearby Connections (Offline P2P)",
                                description = if (connectionState.useRealNearbyHardware) {
                                    "Hardware SDK active (Strategy.P2P_CLUSTER). Requires 2+ physical Android devices nearby."
                                } else {
                                    "Running Single-Device Simulator so you can test P2P pairing & offline messaging in preview."
                                },
                                isNearby = true
                            )
                        }

                        item(key = "nearby_controls") {
                            GlowingCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Use Real Nearby Hardware SDK",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = IceWhite
                                            )
                                            Text(
                                                text = if (connectionState.hasNearbyPermissions) {
                                                    "Bluetooth & Wi-Fi Nearby permissions granted"
                                                } else {
                                                    "Requires Bluetooth / Nearby Wi-Fi permissions"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SlateSilver
                                            )
                                        }
                                        Switch(
                                            checked = connectionState.useRealNearbyHardware,
                                            onCheckedChange = { enable ->
                                                if (enable && !connectionState.hasNearbyPermissions) {
                                                    nearbyPermissionLauncher.launch(
                                                        NearbyPermissionsHelper.requiredPermissions()
                                                    )
                                                }
                                                onToggleRealNearbyHardware(enable)
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = IceWhite,
                                                checkedTrackColor = AmberNearby
                                            )
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = onToggleNearbyScan,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (connectionState.isNearbyScanning) {
                                                    CobaltSurfaceElevated
                                                } else {
                                                    ElectricBlue
                                                }
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("toggle_nearby_scan_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BluetoothSearching,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                if (connectionState.isNearbyScanning) "Pause Radar" else "Scan Nearby"
                                            )
                                        }

                                        if (!connectionState.hasNearbyPermissions) {
                                            OutlinedButton(
                                                onClick = {
                                                    nearbyPermissionLauncher.launch(
                                                        NearbyPermissionsHelper.requiredPermissions()
                                                    )
                                                },
                                                border = BorderStroke(1.dp, AmberNearby),
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("Grant Radio", color = AmberNearby)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(connectionState.nearbyPeers, key = { it.endpointId }) { peer ->
                            NearbyPeerCard(
                                peer = peer,
                                onConnect = { onConnectNearbyPeer(peer.endpointId) }
                            )
                        }

                        if (connectionState.nearbyPeers.isEmpty()) {
                            item(key = "nearby_empty") {
                                GlowingCard(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No physical Nearby peers discovered yet. Start Radar on two devices running S M Mingle Chat, or switch back to the Single-Device Simulator.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateSilver,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(72.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTabChip(
    label: String,
    selected: Boolean,
    useBengaliFont: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (selected) ElectricBlue else CobaltSurfaceElevated,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (selected) LuminousCyan else MidnightOutline),
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = if (useBengaliFont) BengaliFontFamily else MaterialTheme.typography.labelLarge.fontFamily
                ),
                color = IceWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FriendItemCard(
    friend: FriendUser,
    onChatClick: () -> Unit,
    onCallClick: () -> Unit
) {
    GlowingCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("friend_card_${friend.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MingleAvatar(
                initials = friend.initials,
                seedColorHex = friend.avatarColorHex,
                size = 48.dp,
                presence = friend.presence
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friend.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${friend.handle} · ${friend.mutualFriends} mutual",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = friend.distanceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (friend.presence) {
                        PresenceStatus.ONLINE -> EmeraldOnline
                        PresenceStatus.NEARBY -> AmberNearby
                        PresenceStatus.OFFLINE -> SlateSilver
                    }
                )
            }

            IconButton(
                onClick = onChatClick,
                modifier = Modifier.testTag("chat_friend_${friend.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Chat,
                    contentDescription = "Chat with ${friend.name}",
                    tint = LuminousCyan
                )
            }
            IconButton(
                onClick = onCallClick,
                modifier = Modifier.testTag("call_friend_${friend.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Call,
                    contentDescription = "Voice call ${friend.name}",
                    tint = ElectricBlue
                )
            }
        }
    }
}

@Composable
private fun IncomingRequestCard(
    request: FriendRequest,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    GlowingCard(
        borderColor = ElectricBlue.copy(alpha = 0.45f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("incoming_request_${request.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MingleAvatar(
                    initials = request.user.initials,
                    seedColorHex = request.user.avatarColorHex,
                    size = 48.dp,
                    presence = request.user.presence
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.user.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = IceWhite
                    )
                    Text(
                        text = "${request.user.handle} · ${request.sentTimeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSilver
                    )
                    Text(
                        text = request.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = LuminousCyan
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("accept_request_${request.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Accept")
                }

                OutlinedButton(
                    onClick = onReject,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("reject_request_${request.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = CrimsonAlert,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reject", color = CrimsonAlert)
                }
            }
        }
    }
}

@Composable
private fun OutgoingRequestCard(
    request: FriendRequest,
    onCancel: () -> Unit
) {
    GlowingCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MingleAvatar(
                initials = request.user.initials,
                seedColorHex = request.user.avatarColorHex,
                size = 44.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = request.user.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = IceWhite
                )
                Text(
                    text = "${request.user.handle} · Sent ${request.sentTimeLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
            OutlinedButton(
                onClick = onCancel,
                border = BorderStroke(1.dp, MidnightOutline),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Cancel", color = SlateSilver)
            }
        }
    }
}

@Composable
private fun NearbyPeerCard(
    peer: NearbyPeerInfo,
    onConnect: () -> Unit
) {
    GlowingCard(
        borderColor = if (peer.isConnected) EmeraldOnline.copy(alpha = 0.55f) else AmberNearby.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = if (peer.isConnected) EmeraldContainer else AmberContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.WifiTethering,
                        contentDescription = peer.displayName,
                        tint = if (peer.isConnected) EmeraldOnline else AmberNearby
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = peer.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = IceWhite
                )
                Text(
                    text = "${peer.handle} · ${peer.signalStrengthLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
            if (peer.isConnected) {
                Surface(
                    color = EmeraldContainer,
                    shape = RoundedCornerShape(999.dp),
                    border = BorderStroke(1.dp, EmeraldOnline)
                ) {
                    Text(
                        text = "Paired",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldOnline,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            } else {
                Button(
                    onClick = onConnect,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberNearby),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Pair P2P", color = MidnightBase, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
