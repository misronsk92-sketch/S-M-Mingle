package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyReelsEngineStats
import com.example.ui.components.GlowingCard
import com.example.ui.theme.*

data class AdminReportItem(
    val id: String,
    val reporterName: String,
    val targetTitle: String,
    val reason: String,
    val timeAgo: String
)

data class ManagedUserItem(
    val id: String,
    val name: String,
    val handle: String,
    val isBlocked: Boolean,
    val isVerified: Boolean
)

@Composable
fun AdminDashboardScreen(
    totalUsers: Int,
    newUsersCount: Int,
    officialFollowersCount: Int,
    ownerEmail: String? = null,
    postsCount: Int? = null,
    reelsCount: Int? = null,
    messagesCount: Int? = null,
    onSignOut: (() -> Unit)? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var reportsList by remember {
        mutableStateOf(
            listOf(
                AdminReportItem("rep_1", "Tanvir Ahmed", "Reel #4092", "Inappropriate caption / spam", "2h ago"),
                AdminReportItem("rep_2", "Nusrat Jahan", "Post #1024", "Harassment complaint", "5h ago")
            )
        )
    }

    var managedUsers by remember {
        mutableStateOf(
            listOf(
                ManagedUserItem("usr_1", "Tanvir Ahmed", "@tanvir.dhk", false, true),
                ManagedUserItem("usr_2", "Nusrat Jahan", "@nusrat.j", false, false),
                ManagedUserItem("usr_3", "Arif Hossain", "@arif_h", true, false)
            )
        )
    }

    var announcementText by remember { mutableStateOf("") }
    var announcementSent by remember { mutableStateOf(false) }
    var maintenanceMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "অ্যাডমিন ড্যাশবোর্ড · Super Admin Dashboard",
            subtitle = "S M Mingle Chat Official Owner Control",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Official Owner Account Card
            item(key = "owner_profile_card") {
                GlowingCard(
                    borderColor = LuminousCyan,
                    backgroundColor = CobaltSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_owner_card")
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg),
                            contentDescription = "S M Mingle Chat Official Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .border(3.dp, Brush.linearGradient(listOf(LuminousCyan, ElectricBlue)), CircleShape)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "S M Mingle Chat Official",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = IceWhite
                            )
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Official Owner Admin",
                                tint = LuminousCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Text(
                            text = "@official_owner • Super Admin Owner",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LuminousCyan
                        )

                        Surface(
                            color = MidnightBase,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MidnightOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "S M Mingle Chat-এ আপনাকে ধন্যবাদ। আমাদের সঙ্গে যুক্ত থাকার জন্য কৃতজ্ঞ।",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = IceWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        Surface(
                            color = EmeraldContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldOnline.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_google_session_badge")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Automatic Google OAuth Session Active",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldOnline
                                )
                                if (!ownerEmail.isNullOrBlank()) {
                                    Text(
                                        text = "Verified Owner: $ownerEmail",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = IceWhite
                                    )
                                }
                                Text(
                                    text = "Followers: $officialFollowersCount · New (24h): $newUsersCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateSilver
                                )
                            }
                        }

                        if (onSignOut != null) {
                            OutlinedButton(
                                onClick = onSignOut,
                                border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("admin_sign_out_button")
                            ) {
                                Text(
                                    text = "End Session & Lock Dashboard (সেশন শেষ করুন)",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = CrimsonAlert
                                )
                            }
                        }
                    }
                }
            }

            // 2. Platform Statistics (Sections 1 to 4)
            item(key = "stats_header") {
                Text(
                    text = "১-৪. প্ল্যাটফর্ম পরিসংখ্যান (Platform Analytics & Metrics)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = LuminousCyan
                )
            }

            item(key = "stat_total_users") {
                AdminStatCard(
                    title = "মোট নিবন্ধিত ব্যবহারকারী (Total Registered Users)",
                    count = totalUsers,
                    icon = Icons.Rounded.Group,
                    accentColor = ElectricBlue,
                    testTag = "stat_total_users"
                )
            }

            item(key = "stat_posts") {
                AdminStatCard(
                    title = "মোট পোস্ট (Total Posts)",
                    count = postsCount ?: totalUsers,
                    icon = Icons.Rounded.VideoLibrary,
                    accentColor = LuminousCyan,
                    testTag = "stat_total_posts"
                )
            }

            item(key = "stat_reels") {
                AdminStatCard(
                    title = "মোট রিলস (Total Reels)",
                    count = reelsCount ?: 0,
                    icon = Icons.Rounded.VideoLibrary,
                    accentColor = Color(0xFF6366F1),
                    testTag = "stat_total_reels"
                )
            }

            item(key = "stat_messages") {
                AdminStatCard(
                    title = "মোট মেসেজ (Total Messages & Chats)",
                    count = messagesCount ?: 0,
                    icon = Icons.Rounded.Message,
                    accentColor = EmeraldOnline,
                    testTag = "stat_total_messages"
                )
            }

            // S M Mingle Daily 100K Reels Engine Section
            item(key = "reels_engine_section") {
                val engineStats = remember { DailyReelsEngineStats() }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "S M Mingle Daily 100K Reels Engine (প্রতিদিনের ১ লক্ষ রিলস ইঞ্জিন)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = LuminousCyan
                    )

                    GlowingCard(
                        borderColor = LuminousCyan.copy(alpha = 0.6f),
                        backgroundColor = CobaltSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_100k_reels_engine_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Daily Ingest Target: 100,000",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = IceWhite
                                    )
                                    Text(
                                        text = "Collected Today: ${engineStats.collectedToday} approved reels",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EmeraldOnline
                                    )
                                }
                                Surface(
                                    color = DeepCobaltContainer,
                                    shape = RoundedCornerShape(999.dp),
                                    border = BorderStroke(1.dp, LuminousCyan)
                                ) {
                                    Text(
                                        text = "98.45% Target",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = LuminousCyan,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                progress = { (engineStats.collectedToday.toFloat() / engineStats.dailyTarget.toFloat()).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = LuminousCyan,
                                trackColor = MidnightOutline
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                AdminMiniStatBadge("Approved", "${engineStats.approvedCount}", EmeraldOnline)
                                AdminMiniStatBadge("Pending", "${engineStats.pendingReviewCount}", AmberNearby)
                                AdminMiniStatBadge("Failed", "${engineStats.failedDownloadsCount}", CrimsonAlert)
                                AdminMiniStatBadge("Storage", "${engineStats.storageUsageGb / 1000.0} TB", LuminousCyan)
                            }

                            HorizontalDivider(color = MidnightOutline)

                            Text(
                                text = "Category Breakdown (১২টি ক্যাটাগরি অনুযায়ী সংগ্রহ):",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = BengaliFontFamily),
                                color = LuminousCyan
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                engineStats.categoryCounts.chunked(2).forEach { rowCats ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowCats.forEach { cat ->
                                            Surface(
                                                color = MidnightBase,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, MidnightOutline),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${cat.bengaliLabel} (${cat.categoryName})",
                                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                                        color = IceWhite,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${cat.count}",
                                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                        color = LuminousCyan
                                                    )
                                                }
                                            }
                                        }
                                        if (rowCats.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = MidnightOutline)

                            Text(
                                text = "7-Day Collection History (শেষ ৭ দিনের রিলস সংগ্রহ):",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = BengaliFontFamily),
                                color = SlateSilver
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                engineStats.dailyHistory.forEachIndexed { idx, count ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "${count / 1000}k",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = IceWhite
                                        )
                                        Text(
                                            text = "Day ${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SlateSilver
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Section 5: User Account Management
            item(key = "users_mgmt_header") {
                Text(
                    text = "৫. ইউজার অ্যাকাউন্ট ব্যবস্থাপনা (User Account Management)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = LuminousCyan
                )
            }

            items(managedUsers.size) { index ->
                val user = managedUsers[index]
                GlowingCard(
                    borderColor = if (user.isBlocked) CrimsonAlert.copy(alpha = 0.5f) else MidnightOutline,
                    backgroundColor = CobaltSurfaceElevated,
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
                            shape = CircleShape,
                            color = ElectricBlue.copy(alpha = 0.2f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = user.name.take(2).uppercase(),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricBlue
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = user.name, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                if (user.isVerified) {
                                    Icon(imageVector = Icons.Rounded.Verified, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(text = user.handle, style = MaterialTheme.typography.bodySmall, color = SlateSilver)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(
                                onClick = {
                                    managedUsers = managedUsers.map { if (it.id == user.id) it.copy(isVerified = !it.isVerified) else it }
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (user.isVerified) LuminousCyan else MidnightOutline)
                            ) {
                                Text(if (user.isVerified) "Verified" else "Verify", style = MaterialTheme.typography.labelSmall, color = if (user.isVerified) LuminousCyan else SlateSilver)
                            }
                            OutlinedButton(
                                onClick = {
                                    managedUsers = managedUsers.map { if (it.id == user.id) it.copy(isBlocked = !it.isBlocked) else it }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = if (user.isBlocked) CrimsonContainer.copy(alpha = 0.3f) else Color.Transparent),
                                border = BorderStroke(1.dp, if (user.isBlocked) CrimsonAlert else MidnightOutline)
                            ) {
                                Text(if (user.isBlocked) "Blocked" else "Block", style = MaterialTheme.typography.labelSmall, color = if (user.isBlocked) CrimsonAlert else SlateSilver)
                            }
                        }
                    }
                }
            }

            // 4. Section 6: Reported Content Management
            item(key = "reports_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "৬. রিপোর্টকৃত কন্টেন্ট ব্যবস্থাপনা (Reported Content)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CrimsonAlert
                    )
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "${reportsList.size} Pending",
                            style = MaterialTheme.typography.labelSmall,
                            color = IceWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (reportsList.isEmpty()) {
                item(key = "reports_empty") {
                    GlowingCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "কোনো পেন্ডিং রিপোর্ট বা অভিযোগ নেই।",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                            color = SlateSilver,
                            modifier = Modifier.padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(reportsList.size) { index ->
                    val report = reportsList[index]
                    GlowingCard(
                        borderColor = CrimsonAlert.copy(alpha = 0.4f),
                        backgroundColor = CobaltSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(imageVector = Icons.Rounded.Flag, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                    Text(text = report.targetTitle, style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                }
                                Text(text = report.timeAgo, style = MaterialTheme.typography.labelSmall, color = SlateSilver)
                            }
                            Text(text = "Reporter: ${report.reporterName} • Reason: ${report.reason}", style = MaterialTheme.typography.bodySmall, color = SlateSilver)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = {
                                        reportsList = reportsList.filterNot { it.id == report.id }
                                    }
                                ) {
                                    Text("Resolve & Remove", color = CrimsonAlert)
                                }
                            }
                        }
                    }
                }
            }

            // 5. Section 7: Official Announcements Broadcast
            item(key = "announcement_header") {
                Text(
                    text = "৭. অফিসিয়াল ঘোষণা ও ব্রডকাস্ট (Official Announcements)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = LuminousCyan
                )
            }

            item(key = "announcement_card") {
                GlowingCard(
                    borderColor = LuminousCyan.copy(alpha = 0.5f),
                    backgroundColor = CobaltSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(imageVector = Icons.Rounded.Campaign, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(20.dp))
                            Text(text = "Send Global Broadcast Announcement", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                        }
                        OutlinedTextField(
                            value = announcementText,
                            onValueChange = { announcementText = it },
                            placeholder = { Text("Write announcement for all users...", color = SlateSilver) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = LuminousCyan,
                                unfocusedBorderColor = MidnightOutline,
                                focusedTextColor = IceWhite,
                                unfocusedTextColor = IceWhite
                            )
                        )
                        Button(
                            onClick = {
                                if (announcementText.isNotBlank()) {
                                    announcementSent = true
                                    announcementText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Broadcast to All Users", color = IceWhite)
                        }
                        if (announcementSent) {
                            Text(
                                text = "Announcement broadcasted successfully to all active platform users!",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldOnline
                            )
                        }
                    }
                }
            }

            // 6. Section 8: App Settings & Maintenance Control
            item(key = "settings_header") {
                Text(
                    text = "৮. অ্যাপ সেটিংস ও মেইনটেন্যান্স (App Settings & Maintenance)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = LuminousCyan
                )
            }

            item(key = "settings_card") {
                GlowingCard(
                    borderColor = MidnightOutline,
                    backgroundColor = CobaltSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Maintenance Mode (মেইনটেন্যান্স মোড)", style = MaterialTheme.typography.titleSmall, color = IceWhite)
                                Text(text = "Temporarily restrict user read/write access during server updates.", style = MaterialTheme.typography.bodySmall, color = SlateSilver)
                            }
                            Switch(
                                checked = maintenanceMode,
                                onCheckedChange = { maintenanceMode = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = LuminousCyan, checkedTrackColor = DeepCobaltContainer)
                            )
                        }
                        Divider(color = MidnightOutline)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Server Version", style = MaterialTheme.typography.bodyMedium, color = SlateSilver)
                            Text(text = "v3.8.4-official", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = LuminousCyan)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Database Security Rules", style = MaterialTheme.typography.bodyMedium, color = SlateSilver)
                            Text(text = "Zero-Trust Active", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = EmeraldOnline)
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun AdminStatCard(
    title: String,
    count: Int,
    icon: ImageVector,
    accentColor: Color,
    testTag: String
) {
    GlowingCard(
        borderColor = accentColor.copy(alpha = 0.45f),
        backgroundColor = CobaltSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                    color = SlateSilver
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = IceWhite
                )
            }
        }
    }
}

@Composable
private fun AdminMiniStatBadge(
    label: String,
    value: String,
    accentColor: Color
) {
    Surface(
        color = accentColor.copy(alpha = 0.15f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SlateSilver
            )
        }
    }
}

