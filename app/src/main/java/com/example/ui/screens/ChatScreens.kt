package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.ChatThreadStatus
import com.example.model.ConnectionMode
import com.example.model.FriendUser
import com.example.model.MessageDeliveryChannel
import com.example.model.NetworkOverrideMode
import com.example.model.PrivacyMode
import com.example.ui.components.GlowingCard
import com.example.ui.components.MingleAvatar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SapphirePulse
import com.example.ui.theme.SlateSilver
import com.example.viewmodel.ConnectionArchitectureState

@Composable
fun ChatListScreen(
    threads: List<ChatThread>,
    connectionState: ConnectionArchitectureState,
    privacyMode: PrivacyMode = PrivacyMode.PUBLIC,
    onSelectOverrideMode: (NetworkOverrideMode) -> Unit,
    onOpenThread: (String) -> Unit,
    onStartVoiceCall: (FriendUser) -> Unit,
    onInspectArchitecture: () -> Unit,
    onAcceptMessageRequest: (String) -> Unit = {},
    onDeclineMessageRequest: (String) -> Unit = {},
    onBlockUser: (ChatThread) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val messageRequests = remember(threads, privacyMode) {
        if (privacyMode == PrivacyMode.PUBLIC) {
            threads.filter { it.threadStatus == ChatThreadStatus.MESSAGE_REQUEST }
        } else {
            emptyList()
        }
    }
    val regularThreads = remember(threads) {
        threads.filter { it.threadStatus != ChatThreadStatus.MESSAGE_REQUEST }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "connection_switcher_card") {
                GlowingCard(
                    borderColor = when (connectionState.activeMode) {
                        ConnectionMode.AUTO_ONLINE_CLOUD -> EmeraldOnline.copy(alpha = 0.4f)
                        ConnectionMode.AUTO_NEARBY_P2P -> AmberNearby.copy(alpha = 0.45f)
                        ConnectionMode.OFFLINE_QUEUED -> CrimsonAlert.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onInspectArchitecture),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Hub,
                                    contentDescription = "Auto connection architecture",
                                    tint = LuminousCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = connectionState.activeMode.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IceWhite
                                )
                            }
                            Text(
                                text = "Inspect Spec",
                                style = MaterialTheme.typography.labelMedium,
                                color = LuminousCyan
                            )
                        }

                        Text(
                            text = connectionState.lastArchitectureEvent,
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateSilver
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(NetworkOverrideMode.entries) { mode ->
                                val selected = connectionState.overrideMode == mode
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectOverrideMode(mode) },
                                    label = { Text(mode.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = ElectricBlue,
                                        selectedLabelColor = IceWhite,
                                        containerColor = CobaltSurfaceElevated,
                                        labelColor = SlateSilver
                                    ),
                                    modifier = Modifier.testTag("override_${mode.name}")
                                )
                            }
                        }
                    }
                }
            }

            if (messageRequests.isNotEmpty()) {
                item(key = "message_requests_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MarkChatUnread,
                            contentDescription = "Message Requests",
                            tint = AmberNearby,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "মেসেজ রিকোয়েস্ট · Message Requests (${messageRequests.size})",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AmberNearby
                        )
                    }
                }
                items(messageRequests, key = { "req_${it.id}" }) { reqThread ->
                    MessageRequestCard(
                        thread = reqThread,
                        onOpen = { onOpenThread(reqThread.id) },
                        onAccept = { onAcceptMessageRequest(reqThread.id) },
                        onDecline = { onDeclineMessageRequest(reqThread.id) },
                        onBlock = { onBlockUser(reqThread) }
                    )
                }
            }

            if (regularThreads.isEmpty() && messageRequests.isEmpty()) {
                item(key = "chats_empty") {
                    GlowingCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No conversations yet. Accept a friend request or open Friends to start chatting!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateSilver,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else if (regularThreads.isNotEmpty()) {
                items(regularThreads, key = { it.id }) { thread ->
                    ChatThreadCard(
                        thread = thread,
                        connectionState = connectionState,
                        onClick = { onOpenThread(thread.id) },
                        onVoiceCall = { onStartVoiceCall(thread.friend) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun MessageRequestCard(
    thread: ChatThread,
    onOpen: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    onBlock: () -> Unit
) {
    val lastMsg = thread.messages.lastOrNull()
    GlowingCard(
        borderColor = AmberNearby.copy(alpha = 0.55f),
        backgroundColor = CobaltSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("message_request_${thread.id}")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpen)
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
                    initials = thread.friend.initials,
                    seedColorHex = thread.friend.avatarColorHex,
                    size = 46.dp,
                    presence = thread.friend.presence
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = thread.friend.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            color = AmberContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "Non-Friend",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberNearby,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = lastMsg?.text ?: "Wants to send you a message",
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSilver,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("accept_msg_req_${thread.id}")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Accept", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onDecline,
                    border = BorderStroke(1.dp, MidnightOutline),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("decline_msg_req_${thread.id}")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = SlateSilver, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", color = SlateSilver, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onBlock,
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("block_msg_req_${thread.id}")
                ) {
                    Icon(Icons.Rounded.Block, contentDescription = "Block user", tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun ChatThreadCard(
    thread: ChatThread,
    connectionState: ConnectionArchitectureState,
    onClick: () -> Unit,
    onVoiceCall: () -> Unit
) {
    val lastMsg = thread.messages.lastOrNull()
    val isBlocked = thread.threadStatus == ChatThreadStatus.BLOCKED
    val isOfflineConnected = remember(connectionState, thread.friend) {
        connectionState.nearbyPeers.any {
            it.isConnected && (it.displayName.equals(thread.friend.name, ignoreCase = true) || it.endpointId.isNotBlank())
        } || (connectionState.activeMode == ConnectionMode.AUTO_NEARBY_P2P && connectionState.nearbyPeers.any { it.isConnected })
    }

    GlowingCard(
        borderColor = if (isBlocked) CrimsonAlert.copy(alpha = 0.45f) else if (isOfflineConnected) EmeraldOnline.copy(alpha = 0.5f) else MidnightOutline,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_thread_${thread.id}")
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MingleAvatar(
                initials = thread.friend.initials,
                seedColorHex = thread.friend.avatarColorHex,
                size = 50.dp,
                presence = if (isBlocked) null else thread.friend.presence
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = thread.friend.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isBlocked) {
                            Surface(
                                color = CrimsonContainer,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "Blocked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonAlert,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (lastMsg != null) {
                        Text(
                            text = lastMsg.timestampLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSteel
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (isBlocked) "You blocked this user. Tap to manage." else (lastMsg?.text ?: "Tap to send a message..."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isBlocked) CrimsonAlert.copy(alpha = 0.85f) else SlateSilver,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (isOfflineConnected && !isBlocked) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        color = EmeraldContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldOnline)
                            )
                            Text(
                                text = "Offline Connected",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldOnline,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (lastMsg != null && !isBlocked) {
                    Spacer(modifier = Modifier.height(5.dp))
                    DeliveryChannelMiniBadge(channel = lastMsg.channel)
                }
            }

            if (thread.unreadCount > 0 && !isBlocked) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(ElectricBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${thread.unreadCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = IceWhite
                    )
                }
            }

            if (!isBlocked) {
                IconButton(
                    onClick = onVoiceCall,
                    modifier = Modifier.testTag("thread_call_${thread.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = "Call ${thread.friend.name}",
                        tint = LuminousCyan
                    )
                }
            }
        }
    }
}

@Composable
fun ConversationScreen(
    thread: ChatThread,
    connectionState: ConnectionArchitectureState,
    privacyMode: PrivacyMode = PrivacyMode.PUBLIC,
    onObserveMessages: (String) -> Unit = {},
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onStartVoiceCall: () -> Unit,
    onSelectOverrideMode: (NetworkOverrideMode) -> Unit,
    onBlockUser: () -> Unit = {},
    onUnblockUser: () -> Unit = {},
    onAcceptMessageRequest: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var draftMessage by remember { mutableStateOf("") }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val isBlocked = thread.threadStatus == ChatThreadStatus.BLOCKED
    val isPrivateNonFriendLocked = thread.isNonFriend && privacyMode == PrivacyMode.PRIVATE

    LaunchedEffect(thread.id) {
        onObserveMessages(thread.id)
    }

    LaunchedEffect(thread.messages.size) {
        if (thread.messages.isNotEmpty()) {
            listState.animateScrollToItem(thread.messages.lastIndex)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Conversation Top Bar
        Surface(
            color = MidnightBase,
            border = BorderStroke(1.dp, MidnightOutline)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to chats",
                            tint = IceWhite
                        )
                    }
                    MingleAvatar(
                        initials = thread.friend.initials,
                        seedColorHex = thread.friend.avatarColorHex,
                        size = 42.dp,
                        presence = if (isBlocked) null else thread.friend.presence
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = thread.friend.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isBlocked) {
                                "Blocked · ব্লক করা হয়েছে"
                            } else {
                                "${thread.friend.presence.label} · ${connectionState.activeMode.title}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isBlocked) {
                                CrimsonAlert
                            } else when (connectionState.activeMode) {
                                ConnectionMode.AUTO_ONLINE_CLOUD -> EmeraldOnline
                                ConnectionMode.AUTO_NEARBY_P2P -> AmberNearby
                                ConnectionMode.OFFLINE_QUEUED -> CrimsonAlert
                            }
                        )
                    }
                    if (!isBlocked) {
                        IconButton(
                            onClick = onStartVoiceCall,
                            modifier = Modifier.testTag("chat_voice_call_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Start voice call",
                                tint = LuminousCyan
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier.testTag("chat_more_options")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Chat options & Block",
                                tint = IceWhite
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            containerColor = CobaltSurfaceElevated
                        ) {
                            if (isBlocked) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "আনব্লক করুন (Unblock)",
                                            fontFamily = BengaliFontFamily,
                                            color = LuminousCyan
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = LuminousCyan)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        onUnblockUser()
                                    },
                                    modifier = Modifier.testTag("chat_menu_unblock")
                                )
                            } else {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "ব্লক করুন (Block)",
                                            fontFamily = BengaliFontFamily,
                                            color = CrimsonAlert
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Block, contentDescription = null, tint = CrimsonAlert)
                                    },
                                    onClick = {
                                        showOverflowMenu = false
                                        showBlockDialog = true
                                    },
                                    modifier = Modifier.testTag("chat_menu_block")
                                )
                            }
                        }
                    }
                }

                // Live Route Banner inside chat
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepNavySurface)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (connectionState.activeMode) {
                            ConnectionMode.AUTO_ONLINE_CLOUD -> "Routing: Distant Online Relay"
                            ConnectionMode.AUTO_NEARBY_P2P -> "Routing: Google Nearby Connections P2P"
                            ConnectionMode.OFFLINE_QUEUED -> "Offline: Messages queued in Outbox"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateSilver,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = CobaltSurfaceElevated,
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                val next = when (connectionState.overrideMode) {
                                    NetworkOverrideMode.AUTO_DETECT -> NetworkOverrideMode.FORCE_OFFLINE_NEARBY
                                    NetworkOverrideMode.FORCE_OFFLINE_NEARBY -> NetworkOverrideMode.FORCE_ONLINE
                                    NetworkOverrideMode.FORCE_ONLINE -> NetworkOverrideMode.AUTO_DETECT
                                }
                                onSelectOverrideMode(next)
                            }
                    ) {
                        Text(
                            text = connectionState.overrideMode.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = LuminousCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(thread.messages, key = { it.id }) { msg ->
                MessageBubble(message = msg)
            }
        }

        // Blocked Banner / Message Request Prompt / Composer
        when {
            isBlocked -> {
                Surface(
                    color = CrimsonContainer.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "আপনি ${thread.friend.name}-কে ব্লক করেছেন। ব্লক করা ইউজার আপনাকে মেসেজ করতে পারবেন না।",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                            color = IceWhite
                        )
                        Button(
                            onClick = onUnblockUser,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("conversation_unblock_button")
                        ) {
                            Text("আনব্লক করুন (Unblock)", fontFamily = BengaliFontFamily, color = IceWhite)
                        }
                    }
                }
            }
            isPrivateNonFriendLocked -> {
                Surface(
                    color = DeepNavySurface,
                    border = BorderStroke(1.dp, MidnightOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "প্রাইভেসি প্রাইভেট থাকায় শুধুমাত্র গ্রহণকৃত বন্ধুরা মেসেজ পাঠাতে পারবেন।",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                        color = SlateSilver,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            else -> {
                if (thread.threadStatus == ChatThreadStatus.MESSAGE_REQUEST && privacyMode == PrivacyMode.PUBLIC) {
                    Surface(
                        color = AmberContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, AmberNearby.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "মেসেজ রিকোয়েস্ট · বন্ধু নন",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = BengaliFontFamily),
                                color = AmberNearby,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = onAcceptMessageRequest) {
                                Text("গ্রহণ করুন", fontFamily = BengaliFontFamily, color = IceWhite)
                            }
                            TextButton(onClick = { showBlockDialog = true }) {
                                Text("ব্লক", fontFamily = BengaliFontFamily, color = CrimsonAlert)
                            }
                        }
                    }
                }

                Surface(
                    color = MidnightBase,
                    border = BorderStroke(1.dp, MidnightOutline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draftMessage,
                            onValueChange = { draftMessage = it },
                            placeholder = {
                                Text(
                                    text = when (connectionState.activeMode) {
                                        ConnectionMode.AUTO_ONLINE_CLOUD -> "Message via Online Cloud..."
                                        ConnectionMode.AUTO_NEARBY_P2P -> "Message offline via Nearby P2P..."
                                        ConnectionMode.OFFLINE_QUEUED -> "Queue message offline..."
                                    },
                                    color = SlateSilver
                                )
                            },
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricBlue,
                                unfocusedBorderColor = MidnightOutline,
                                focusedTextColor = IceWhite,
                                unfocusedTextColor = IceWhite,
                                focusedContainerColor = DeepNavySurface,
                                unfocusedContainerColor = DeepNavySurface
                            ),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_message_input")
                        )

                        Surface(
                            color = ElectricBlue,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("send_chat_message_button")
                                .clip(CircleShape)
                                .clickable {
                                    if (draftMessage.isNotBlank()) {
                                        onSendMessage(draftMessage)
                                        draftMessage = ""
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send message",
                                    tint = IceWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBlockDialog) {
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            containerColor = DeepNavySurface,
            titleContentColor = IceWhite,
            textContentColor = SlateSilver,
            title = {
                Text(
                    text = "${thread.friend.name}-কে ব্লক করবেন?",
                    fontFamily = BengaliFontFamily
                )
            },
            text = {
                Text(
                    text = "ব্লক করলে এই ইউজার আপনাকে মেসেজ করতে পারবে না এবং আপনার প্রাইভেট প্রোফাইল কনটেন্ট দেখতে পারবে না। আপনি যেকোনো সময় Settings → ব্লক লিস্ট থেকে আনব্লক করতে পারবেন।",
                    fontFamily = BengaliFontFamily
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showBlockDialog = false
                        onBlockUser()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                    modifier = Modifier.testTag("confirm_block_dialog_button")
                ) {
                    Text("ব্লক করুন", fontFamily = BengaliFontFamily, color = IceWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) {
                    Text("বাতিল", fontFamily = BengaliFontFamily, color = SlateSilver)
                }
            }
        )
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isFromMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (message.isFromMe) SapphirePulse else CobaltSurfaceElevated,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isFromMe) 18.dp else 4.dp,
                bottomEnd = if (message.isFromMe) 4.dp else 18.dp
            ),
            border = if (message.isFromMe) null else BorderStroke(1.dp, MidnightOutline),
            modifier = Modifier.widthIn(max = 290.dp)
        ) {
            Box(
                modifier = if (message.isFromMe) {
                    Modifier.background(
                        Brush.linearGradient(listOf(ElectricBlue, SapphirePulse))
                    )
                } else {
                    Modifier
                }
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = IceWhite
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = message.timestampLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = IceWhite.copy(alpha = 0.72f)
                        )
                        DeliveryChannelMiniBadge(channel = message.channel)
                    }
                }
            }
        }
    }
}

@Composable
private fun DeliveryChannelMiniBadge(channel: MessageDeliveryChannel) {
    val (bg, tint, icon) = when (channel) {
        MessageDeliveryChannel.ONLINE_CLOUD_RELAY ->
            Triple(EmeraldContainer, EmeraldOnline, Icons.Rounded.CloudDone)
        MessageDeliveryChannel.GOOGLE_NEARBY_P2P ->
            Triple(AmberContainer, AmberNearby, Icons.Rounded.WifiTethering)
        MessageDeliveryChannel.QUEUED_OUTBOX ->
            Triple(CrimsonContainer, CrimsonAlert, Icons.Rounded.CloudOff)
    }

    Surface(
        color = bg.copy(alpha = 0.85f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = channel.badgeText,
                tint = tint,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = channel.badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}
