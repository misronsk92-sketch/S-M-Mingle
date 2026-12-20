package com.example.data

import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.FriendRequest
import com.example.model.FriendUser
import com.example.model.IntegrationCapabilityItem
import com.example.model.IntegrationTier
import com.example.model.MessageDeliveryChannel
import com.example.model.Post
import com.example.model.PostComment
import com.example.model.PostType
import com.example.model.PresenceStatus
import com.example.model.RequestDirection
import com.example.model.Story
import com.example.model.UserProfile

object SampleDataRepository {

    fun currentUser(): UserProfile = UserProfile(
        id = "user_me",
        name = "Sabbir Rahman",
        handle = "@sabbir.mingle",
        bio = "Night-owl builder • Connecting across Dhaka & beyond via Cloud + Nearby Mesh.",
        city = "Dhaka, Bangladesh",
        initials = "SR",
        avatarSeedHue = 0xFF2563EB,
        bannerResId = R.drawable.img_profile_banner
    )

    fun initialFriends(): List<FriendUser> = listOf(
        FriendUser(
            id = "friend_rafiul",
            name = "Rafiul Islam",
            handle = "@rafiul.dhk",
            bio = "Audio engineer & late-night street photographer",
            initials = "RI",
            avatarColorHex = 0xFF1D4ED8,
            presence = PresenceStatus.NEARBY,
            mutualFriends = 18,
            distanceLabel = "4m away · Nearby P2P",
            supportsNearbyMesh = true
        ),
        FriendUser(
            id = "friend_tanisha",
            name = "Tanisha Chowdhury",
            handle = "@tanisha.c",
            bio = "Product designer • London / Sylhet",
            initials = "TC",
            avatarColorHex = 0xFF0284C7,
            presence = PresenceStatus.ONLINE,
            mutualFriends = 31,
            distanceLabel = "Distant · Online Cloud",
            supportsNearbyMesh = false
        ),
        FriendUser(
            id = "friend_arafin",
            name = "Arafin Hossain",
            handle = "@arafin.dev",
            bio = "Kotlin systems & distributed networks",
            initials = "AH",
            avatarColorHex = 0xFF0369A1,
            presence = PresenceStatus.ONLINE,
            mutualFriends = 24,
            distanceLabel = "Distant · Online Cloud",
            supportsNearbyMesh = false
        ),
        FriendUser(
            id = "friend_nusrat",
            name = "Nusrat Jahan",
            handle = "@nusrat.n",
            bio = "Visual storyteller & coffee enthusiast",
            initials = "NJ",
            avatarColorHex = 0xFF1E40AF,
            presence = PresenceStatus.NEARBY,
            mutualFriends = 14,
            distanceLabel = "11m away · Nearby P2P",
            supportsNearbyMesh = true
        ),
        FriendUser(
            id = "friend_farhan",
            name = "Farhan Sadik",
            handle = "@farhan.s",
            bio = "Travelling across Chittagong Hill Tracts",
            initials = "FS",
            avatarColorHex = 0xFF0F766E,
            presence = PresenceStatus.OFFLINE,
            mutualFriends = 9,
            distanceLabel = "Last seen 2h ago",
            supportsNearbyMesh = false
        )
    )

    fun initialFriendRequests(): List<FriendRequest> = listOf(
        FriendRequest(
            id = "req_1",
            user = FriendUser(
                id = "req_user_mehedi",
                name = "Mehedi Hasan",
                handle = "@mehedi.ai",
                bio = "Building nocturnal UI systems & music synths",
                initials = "MH",
                avatarColorHex = 0xFF1D4ED8,
                presence = PresenceStatus.ONLINE,
                mutualFriends = 12,
                distanceLabel = "Distant · Online",
                supportsNearbyMesh = false
            ),
            direction = RequestDirection.INCOMING,
            sentTimeLabel = "12m ago",
            note = "Met at the Midnight Tech Meetup!"
        ),
        FriendRequest(
            id = "req_2",
            user = FriendUser(
                id = "req_user_samira",
                name = "Samira Karim",
                handle = "@samira.k",
                bio = "Motion designer & minimalist illustrator",
                initials = "SK",
                avatarColorHex = 0xFF0284C7,
                presence = PresenceStatus.NEARBY,
                mutualFriends = 7,
                distanceLabel = "Nearby peer",
                supportsNearbyMesh = true
            ),
            direction = RequestDirection.INCOMING,
            sentTimeLabel = "1h ago",
            note = "Discovered nearby via S M Mingle Radar"
        ),
        FriendRequest(
            id = "req_3",
            user = FriendUser(
                id = "req_user_zubayer",
                name = "Zubayer Ahmed",
                handle = "@zubayer.x",
                bio = "Indie sound designer in Toronto",
                initials = "ZA",
                avatarColorHex = 0xFF2563EB,
                presence = PresenceStatus.ONLINE,
                mutualFriends = 5,
                distanceLabel = "Distant · Online",
                supportsNearbyMesh = false
            ),
            direction = RequestDirection.OUTGOING,
            sentTimeLabel = "3h ago",
            note = "Request sent via Online Cloud"
        )
    )

    fun initialStories(nowMillis: Long): List<Story> {
        val hour = 3_600_000L
        val minute = 60_000L
        return listOf(
            Story(
                id = "story_1",
                authorId = "friend_rafiul",
                authorName = "Rafiul",
                authorInitials = "RI",
                avatarColorHex = 0xFF1D4ED8,
                caption = "Rainy neon midnight walk after studio mix.",
                mediaResId = R.drawable.img_post_night_city,
                createdAtMillis = nowMillis - (3 * hour),
                isViewed = false
            ),
            Story(
                id = "story_2",
                authorId = "friend_tanisha",
                authorName = "Tanisha",
                authorInitials = "TC",
                avatarColorHex = 0xFF0284C7,
                caption = "Late-night desk session while rain taps the glass.",
                mediaResId = R.drawable.img_story_midnight_cafe,
                createdAtMillis = nowMillis - (9 * hour),
                isViewed = false
            ),
            Story(
                id = "story_3",
                authorId = "friend_arafin",
                authorName = "Arafin",
                authorInitials = "AH",
                avatarColorHex = 0xFF0369A1,
                caption = "Testing acoustic wave shaders on dark obsidian UI.",
                mediaResId = R.drawable.img_post_mesh_waves,
                createdAtMillis = nowMillis - (23 * hour + 18 * minute),
                isViewed = false
            ),
            Story(
                id = "story_4",
                authorId = "friend_nusrat",
                authorName = "Nusrat",
                authorInitials = "NJ",
                avatarColorHex = 0xFF1E40AF,
                caption = "Offline P2P mesh ping works cleanly in the subway!",
                mediaResId = R.drawable.img_profile_banner,
                createdAtMillis = nowMillis - (16 * hour),
                isViewed = true
            ),
            // Pre-seeded expired story (>24h old) to verify automatic 24-hour expiration filtering
            Story(
                id = "story_expired_demo",
                authorId = "friend_farhan",
                authorName = "Farhan",
                authorInitials = "FS",
                avatarColorHex = 0xFF0F766E,
                caption = "This story exceeded 24h and is automatically hidden.",
                mediaResId = R.drawable.img_post_night_city,
                createdAtMillis = nowMillis - (25 * hour),
                isViewed = true
            )
        )
    }

    fun initialPosts(): List<Post> = listOf(
        Post(
            id = "post_1",
            authorId = "friend_rafiul",
            authorName = "Rafiul Islam",
            authorHandle = "@rafiul.dhk",
            authorInitials = "RI",
            avatarColorHex = 0xFF1D4ED8,
            timeLabel = "18m ago",
            transportTag = "Synced via Online Cloud",
            content = "Midnight reflections after the storm cleared. Deep cobalt skies and zero traffic on the avenue.",
            imageResId = R.drawable.img_post_night_city,
            likeCount = 48,
            isLiked = false,
            comments = listOf(
                PostComment("c_1", "Tanisha Chowdhury", "TC", "The blue reflection on the asphalt is unreal!", "11m ago"),
                PostComment("c_2", "Arafin Hossain", "AH", "Looks straight out of a neo-noir film.", "5m ago")
            )
        ),
        Post(
            id = "post_2",
            authorId = "friend_arafin",
            authorName = "Arafin Hossain",
            authorHandle = "@arafin.dev",
            authorInitials = "AH",
            avatarColorHex = 0xFF0369A1,
            timeLabel = "1h ago",
            transportTag = "Hybrid Online + Mesh",
            content = "Just benchmarked automatic fallback from Online Cloud Relay to Google Nearby Connections when Wi-Fi drops. Zero dropped packets in the outbox queue!",
            imageResId = R.drawable.img_post_mesh_waves,
            likeCount = 73,
            isLiked = true,
            comments = listOf(
                PostComment("c_3", "Nusrat Jahan", "NJ", "Tested Nearby P2P across the hall—instant delivery.", "42m ago")
            )
        ),
        Post(
            id = "post_3",
            authorId = "friend_tanisha",
            authorName = "Tanisha Chowdhury",
            authorHandle = "@tanisha.c",
            authorInitials = "TC",
            avatarColorHex = 0xFF0284C7,
            timeLabel = "3h ago",
            transportTag = "Online Cloud",
            content = "Who else loves black and deep navy interfaces for late-night conversations? Everything feels calmer on the eyes.",
            imageResId = null,
            likeCount = 29,
            isLiked = false,
            comments = listOf(
                PostComment("c_4", "Sabbir Rahman", "SR", "100% — obsidian & electric blue never misses.", "2h ago")
            )
        ),
        Post(
            id = "post_me_1",
            authorId = "user_me",
            authorName = "Sabbir Rahman",
            authorHandle = "@sabbir.mingle",
            authorInitials = "SR",
            avatarColorHex = 0xFF2563EB,
            timeLabel = "4h ago",
            transportTag = "Online Cloud",
            content = "Official S M Mingle Chat identity—midnight blue glow & seamless nearby connection.",
            imageResId = R.drawable.img_app_icon_fg,
            likeCount = 92,
            isLiked = true,
            comments = listOf(
                PostComment("c_5", "Rafiul Islam", "RI", "Love the new emblem!", "3h ago")
            ),
            postType = PostType.POST
        ),
        Post(
            id = "post_me_2",
            authorId = "user_me",
            authorName = "Sabbir Rahman",
            authorHandle = "@sabbir.mingle",
            authorInitials = "SR",
            avatarColorHex = 0xFF2563EB,
            timeLabel = "6h ago",
            transportTag = "Nearby P2P",
            content = "Midnight skyline reel from Dhaka rooftop.",
            imageResId = R.drawable.img_post_night_city,
            likeCount = 114,
            isLiked = true,
            comments = listOf(
                PostComment("c_6", "Tanisha Chowdhury", "TC", "Those neon blue reflections!", "5h ago")
            ),
            postType = PostType.REEL,
            reelAudioLabel = "Midnight Cobalt Synth · Original",
            reelDurationLabel = "0:24"
        ),
        Post(
            id = "post_me_3",
            authorId = "user_me",
            authorName = "Sabbir Rahman",
            authorHandle = "@sabbir.mingle",
            authorInitials = "SR",
            avatarColorHex = 0xFF2563EB,
            timeLabel = "1d ago",
            transportTag = "Online Cloud",
            content = "Late night coding & coffee while rain hits the window.",
            imageResId = R.drawable.img_story_midnight_cafe,
            likeCount = 67,
            isLiked = false,
            comments = emptyList(),
            postType = PostType.POST
        ),
        Post(
            id = "post_me_4",
            authorId = "user_me",
            authorName = "Sabbir Rahman",
            authorHandle = "@sabbir.mingle",
            authorInitials = "SR",
            avatarColorHex = 0xFF2563EB,
            timeLabel = "2d ago",
            transportTag = "Hybrid Mesh",
            content = "Acoustic waves visualizer reel test.",
            imageResId = R.drawable.img_post_mesh_waves,
            likeCount = 81,
            isLiked = true,
            comments = emptyList(),
            postType = PostType.REEL,
            reelAudioLabel = "Deep Blue Pulse · Mix",
            reelDurationLabel = "0:18"
        ),
        Post(
            id = "post_me_5",
            authorId = "user_me",
            authorName = "Sabbir Rahman",
            authorHandle = "@sabbir.mingle",
            authorInitials = "SR",
            avatarColorHex = 0xFF2563EB,
            timeLabel = "3d ago",
            transportTag = "Online Cloud",
            content = "Blue ribbon constellation aesthetic.",
            imageResId = R.drawable.img_profile_banner,
            likeCount = 54,
            isLiked = false,
            comments = emptyList(),
            postType = PostType.POST
        ),
        Post(
            id = "post_me_6",
            authorId = "user_me",
            authorName = "Sabbir Rahman",
            authorHandle = "@sabbir.mingle",
            authorInitials = "SR",
            avatarColorHex = 0xFF2563EB,
            timeLabel = "5d ago",
            transportTag = "Online Cloud",
            content = "Building offline-ready social spaces for friends near and far.",
            imageResId = null,
            likeCount = 39,
            isLiked = false,
            comments = emptyList(),
            postType = PostType.POST
        )
    )

    fun initialThreads(friends: List<FriendUser>, nowMillis: Long): List<ChatThread> {
        val byId = friends.associateBy { it.id }
        val rafiul = byId.getValue("friend_rafiul")
        val tanisha = byId.getValue("friend_tanisha")
        val arafin = byId.getValue("friend_arafin")
        val nusrat = byId.getValue("friend_nusrat")

        return listOf(
            ChatThread(
                id = "thread_friend_rafiul",
                friend = rafiul,
                unreadCount = 1,
                messages = listOf(
                    ChatMessage(
                        id = "m_1",
                        senderId = rafiul.id,
                        isFromMe = false,
                        text = "Hey Sabbir! My mobile data dropped in the basement—switching to Nearby P2P.",
                        timestampLabel = "10:14 PM",
                        sentAtMillis = nowMillis - 900_000L,
                        channel = MessageDeliveryChannel.GOOGLE_NEARBY_P2P
                    ),
                    ChatMessage(
                        id = "m_2",
                        senderId = "user_me",
                        isFromMe = true,
                        text = "Got it loud and clear over Nearby Connections!",
                        timestampLabel = "10:15 PM",
                        sentAtMillis = nowMillis - 840_000L,
                        channel = MessageDeliveryChannel.GOOGLE_NEARBY_P2P
                    ),
                    ChatMessage(
                        id = "m_3",
                        senderId = rafiul.id,
                        isFromMe = false,
                        text = "Send me a voice call when you are ready to sync the audio mix.",
                        timestampLabel = "10:17 PM",
                        sentAtMillis = nowMillis - 600_000L,
                        channel = MessageDeliveryChannel.GOOGLE_NEARBY_P2P
                    )
                )
            ),
            ChatThread(
                id = "thread_friend_tanisha",
                friend = tanisha,
                unreadCount = 2,
                messages = listOf(
                    ChatMessage(
                        id = "m_4",
                        senderId = tanisha.id,
                        isFromMe = false,
                        text = "Greetings from London! Just saw your latest dark-blue UI concept.",
                        timestampLabel = "9:40 PM",
                        sentAtMillis = nowMillis - 2_400_000L,
                        channel = MessageDeliveryChannel.ONLINE_CLOUD_RELAY
                    ),
                    ChatMessage(
                        id = "m_5",
                        senderId = tanisha.id,
                        isFromMe = false,
                        text = "Are we hopping on a quick voice call tonight?",
                        timestampLabel = "9:41 PM",
                        sentAtMillis = nowMillis - 2_340_000L,
                        channel = MessageDeliveryChannel.ONLINE_CLOUD_RELAY
                    )
                )
            ),
            ChatThread(
                id = "thread_friend_arafin",
                friend = arafin,
                unreadCount = 0,
                messages = listOf(
                    ChatMessage(
                        id = "m_6",
                        senderId = "user_me",
                        isFromMe = true,
                        text = "Pushed the Auto Online/Offline orchestrator architecture.",
                        timestampLabel = "8:05 PM",
                        sentAtMillis = nowMillis - 7_200_000L,
                        channel = MessageDeliveryChannel.ONLINE_CLOUD_RELAY
                    ),
                    ChatMessage(
                        id = "m_7",
                        senderId = arafin.id,
                        isFromMe = false,
                        text = "Clean! Outbox auto-flush on NetworkCallback is rock solid.",
                        timestampLabel = "8:09 PM",
                        sentAtMillis = nowMillis - 6_900_000L,
                        channel = MessageDeliveryChannel.ONLINE_CLOUD_RELAY
                    )
                )
            ),
            ChatThread(
                id = "thread_friend_nusrat",
                friend = nusrat,
                unreadCount = 0,
                messages = listOf(
                    ChatMessage(
                        id = "m_8",
                        senderId = nusrat.id,
                        isFromMe = false,
                        text = "Nearby radar picked up your device at 11m!",
                        timestampLabel = "Yesterday",
                        sentAtMillis = nowMillis - 86_000_000L,
                        channel = MessageDeliveryChannel.GOOGLE_NEARBY_P2P
                    )
                )
            )
        )
    }

    fun integrationArchitectureItems(): List<IntegrationCapabilityItem> = listOf(
        IntegrationCapabilityItem(
            id = "cap_ui",
            title = "Feed, Likes, Comments & 24h Stories",
            description = "Interactive social feed, live likes/comments, story viewer, and automatic 24-hour story expiration timer.",
            tier = IntegrationTier.IMPLEMENTED_PROTOTYPE
        ),
        IntegrationCapabilityItem(
            id = "cap_friends",
            title = "Friends, Requests & Bengali Profile UI",
            description = "Accept/Reject friend requests, searchable friends list, and Profile with \"বন্ধু\" & \"বন্ধুকে রিকোয়েস্ট\" controls.",
            tier = IntegrationTier.IMPLEMENTED_PROTOTYPE
        ),
        IntegrationCapabilityItem(
            id = "cap_auto",
            title = "Automatic Online/Offline Switch & Outbox",
            description = "Real Android ConnectivityManager.NetworkCallback monitors internet state, queues offline messages, and routes between Online & Nearby modes.",
            tier = IntegrationTier.IMPLEMENTED_PROTOTYPE
        ),
        IntegrationCapabilityItem(
            id = "cap_nearby_sdk",
            title = "Google Nearby Connections SDK Client",
            description = "Strategy.P2P_CLUSTER advertising, discovery, payload serialization, and Android 12/13+ Bluetooth/Wi-Fi permissions are wired—live radio exchange activates across 2+ physical devices.",
            tier = IntegrationTier.REQUIRES_DEVICE_RADIO
        ),
        IntegrationCapabilityItem(
            id = "cap_distant_relay",
            title = "Distant User Online Messaging & Sync",
            description = "OnlineMessagingGateway & OkHttp WebSocket frame contract are defined; cross-device distant delivery requires a hosted Cloud/WebSocket/FCM backend.",
            tier = IntegrationTier.REQUIRES_BACKEND
        ),
        IntegrationCapabilityItem(
            id = "cap_voice",
            title = "Live Voice Call Audio Stream",
            description = "Full calling UI, dialing/connected timer, mute/speaker controls, and mic permission flow are implemented; live voice transmission requires WebRTC signaling/TURN or P2P audio socket.",
            tier = IntegrationTier.REQUIRES_BACKEND
        ),
        IntegrationCapabilityItem(
            id = "cap_media_upload",
            title = "Cloud Media Upload & CDN Sync",
            description = "Photo Picker, video selection/recording, 24h story expiration, and Feed/Reels/Profile grid updates work locally; uploading media files across devices requires Cloud Storage & backend API.",
            tier = IntegrationTier.REQUIRES_BACKEND
        )
    )
}
