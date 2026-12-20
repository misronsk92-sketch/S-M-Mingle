package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BlockedUser
import com.example.model.CreatorLevelStatus
import com.example.model.LiveStatistics
import com.example.model.PrivacyMode
import com.example.model.UserProfile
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
import com.example.ui.theme.SlateSilver

private val avatarPaletteColors = listOf(
    0xFF2563EB,
    0xFF0EA5E9,
    0xFF6366F1,
    0xFF0284C7,
    0xFF10B981,
    0xFFF59E0B
)

@Composable
fun SettingsTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit
) {
    Surface(
        color = MidnightBase,
        border = BorderStroke(1.dp, MidnightOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = IceWhite
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IceWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsHomeScreen(
    user: UserProfile,
    blockedCount: Int,
    liveStatistics: LiveStatistics,
    levels: List<CreatorLevelStatus>,
    isViralUnlocked: Boolean,
    onBack: () -> Unit,
    onOpenProfileDesign: () -> Unit,
    onOpenPrivacySettings: () -> Unit,
    onOpenBlockList: () -> Unit,
    onOpenLevel: (Int) -> Unit,
    onOpenViralCongrats: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val level1 = levels.getOrNull(0)
    val level2 = levels.getOrNull(1)
    val level3 = levels.getOrNull(2)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "সেটিংস · Settings",
            subtitle = "${user.name} (${user.handle})",
            onBack = onBack
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "settings_live_stats") {
                    LiveStatisticsSummaryCard(stats = liveStatistics)
                }

                // 1. PROFILE DESIGN
                item(key = "opt_profile_design") {
                    SettingsOptionCard(
                        numberLabel = "১",
                        title = "প্রোফাইল ডিজাইন",
                        subtitle = "Profile Design · DP, নাম ও বায়ো পরিবর্তন ও প্রিভিউ",
                        icon = Icons.Rounded.Person,
                        accentColor = LuminousCyan,
                        badgeText = "Edit",
                        onClick = onOpenProfileDesign,
                        testTag = "settings_option_profile_design"
                    )
                }

                // 2. PRIVACY SETTINGS
                item(key = "opt_privacy") {
                    SettingsOptionCard(
                        numberLabel = "২",
                        title = "প্রাইভেসি সেটিংস",
                        subtitle = "Privacy Settings · ${user.privacyMode.bengaliTitle}",
                        icon = Icons.Rounded.Shield,
                        accentColor = if (user.privacyMode == PrivacyMode.PRIVATE) AmberNearby else EmeraldOnline,
                        badgeText = if (user.privacyMode == PrivacyMode.PRIVATE) "PRIVATE" else "PUBLIC",
                        onClick = onOpenPrivacySettings,
                        testTag = "settings_option_privacy"
                    )
                }

                // 3. BLOCK LIST
                item(key = "opt_block_list") {
                    SettingsOptionCard(
                        numberLabel = "৩",
                        title = "ব্লক লিস্ট",
                        subtitle = "Block List · ব্লক করা ইউজার দেখুন ও আনব্লক করুন",
                        icon = Icons.Rounded.Block,
                        accentColor = CrimsonAlert,
                        badgeText = "$blockedCount Blocked",
                        onClick = onOpenBlockList,
                        testTag = "settings_option_block_list"
                    )
                }

                // 4. LEVEL 1
                item(key = "opt_level_1") {
                    LevelSettingsOptionCard(
                        numberLabel = "৪",
                        levelNumber = 1,
                        title = "লেভেল ১ · Level 1",
                        targetHint = "Friends 2,000 · Views 10,000 · Likes 1,000 · Comments 500",
                        status = level1,
                        onClick = { onOpenLevel(1) },
                        testTag = "settings_option_level_1"
                    )
                }

                // 5. LEVEL 2
                item(key = "opt_level_2") {
                    LevelSettingsOptionCard(
                        numberLabel = "৫",
                        levelNumber = 2,
                        title = "লেভেল ২ · Level 2",
                        targetHint = "Friends 6,000 · Views 25,000 · Likes 3,000 · Comments 1,000",
                        status = level2,
                        onClick = { onOpenLevel(2) },
                        testTag = "settings_option_level_2"
                    )
                }

                // 6. LEVEL 3
                item(key = "opt_level_3") {
                    LevelSettingsOptionCard(
                        numberLabel = "৬",
                        levelNumber = 3,
                        title = "লেভেল ৩ · Level 3",
                        targetHint = "Friends 10,000 · Views 50,000 · Likes 5,000 · Comments 2,000",
                        status = level3,
                        onClick = { onOpenLevel(3) },
                        testTag = "settings_option_level_3"
                    )
                }

                // 7. VIRAL CONGRATULATIONS (Exact Bengali Label)
                item(key = "opt_viral") {
                    GlowingCard(
                        borderColor = if (isViralUnlocked) AmberNearby else MidnightOutline,
                        backgroundColor = if (isViralUnlocked) AmberContainer.copy(alpha = 0.45f) else CobaltSurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_option_viral")
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenViralCongrats)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isViralUnlocked) AmberNearby.copy(alpha = 0.22f) else DeepCobaltContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isViralUnlocked) Icons.Rounded.EmojiEvents else Icons.Rounded.Lock,
                                    contentDescription = "Viral Congratulations",
                                    tint = if (isViralUnlocked) AmberNearby else SlateSilver
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "🎉 অভিনন্দন! আমি ভাইরাল হয়ে গেছি",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = BengaliFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (isViralUnlocked) AmberNearby else IceWhite
                                )
                                Text(
                                    text = when {
                                        user.viralBadgeAwarded -> "Viral Badge Unlocked & Active on Profile"
                                        isViralUnlocked -> "সব লেভেল সম্পন্ন! আপনার Viral Badge সংগ্রহ করুন"
                                        else -> "লেভেল ৩ সম্পন্ন না হওয়া পর্যন্ত লক থাকবে"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                    color = SlateSilver
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = SlateSilver
                            )
                        }
                    }
                }

                if (user.isOwner && user.isAdmin) {
                    item(key = "opt_admin_dashboard") {
                        SettingsOptionCard(
                            numberLabel = "৭",
                            title = "সুপার অ্যাডমিন ড্যাশবোর্ড",
                            subtitle = "Super Admin Dashboard · ইউজার, পোস্ট, রিলস ও রিপোর্ট",
                            icon = Icons.Rounded.AdminPanelSettings,
                            accentColor = LuminousCyan,
                            badgeText = "Owner Only",
                            onClick = onOpenAdminDashboard,
                            testTag = "settings_option_admin_dashboard"
                        )
                    }
                }

                item(key = "settings_sign_out") {
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, MidnightOutline),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = null,
                            tint = SlateSilver,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out Google Account", color = SlateSilver)
                    }
                }

                item(key = "settings_delete_account") {
                    OutlinedButton(
                        onClick = { showDeleteConfirmDialog = true },
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = CrimsonContainer.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("settings_delete_account_button")
                    ) {
                        Icon(imageVector = Icons.Rounded.Block, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Delete Account Permanently (স্থায়ীভাবে অ্যাকাউন্ট মুছুন)", color = CrimsonAlert)
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = DeepNavySurface,
            title = { Text("Permanent Account Deletion", color = CrimsonAlert) },
            text = { Text("Are you sure you want to permanently delete your account and personal data in accordance with privacy laws? This action cannot be undone.", color = IceWhite) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert)
                ) {
                    Text("Delete Permanently", color = IceWhite)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel", color = SlateSilver)
                }
            }
        )
    }
}

@Composable
private fun SettingsOptionCard(
    numberLabel: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    badgeText: String,
    onClick: () -> Unit,
    testTag: String
) {
    GlowingCard(
        borderColor = MidnightOutline,
        backgroundColor = CobaltSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = accentColor)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$numberLabel. $title",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IceWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                    color = SlateSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = MidnightBase,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = SlateSilver
            )
        }
    }
}

@Composable
private fun LevelSettingsOptionCard(
    numberLabel: String,
    levelNumber: Int,
    title: String,
    targetHint: String,
    status: CreatorLevelStatus?,
    onClick: () -> Unit,
    testTag: String
) {
    val unlocked = status?.isUnlocked ?: (levelNumber == 1)
    val completed = status?.isCompleted ?: false
    val accent = when {
        completed -> EmeraldOnline
        unlocked -> LuminousCyan
        else -> SlateSilver
    }
    GlowingCard(
        borderColor = if (unlocked) accent.copy(alpha = 0.45f) else MidnightOutline,
        backgroundColor = CobaltSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            completed -> Icons.Rounded.CheckCircle
                            unlocked -> Icons.Rounded.LockOpen
                            else -> Icons.Rounded.Lock
                        },
                        contentDescription = title,
                        tint = accent
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$numberLabel. $title",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IceWhite
                    )
                    Text(
                        text = targetHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSilver
                    )
                }
                Surface(
                    color = if (completed) EmeraldContainer else MidnightBase,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = when {
                            completed -> "Done 4/4"
                            unlocked -> "${status?.completedCount ?: 0}/4"
                            else -> "Locked"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (status != null) {
                LinearProgressIndicator(
                    progress = { status.overallProgress },
                    color = accent,
                    trackColor = MidnightBase,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }
    }
}

@Composable
fun ProfileDesignScreen(
    user: UserProfile,
    isSaving: Boolean,
    onBack: () -> Unit,
    onSaveProfile: (name: String, bio: String, dpUri: String?, avatarColorHex: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(user.id, user.name) { mutableStateOf(user.name) }
    var bio by remember(user.id, user.bio) { mutableStateOf(user.bio) }
    var pickedDpUri by remember(user.id, user.dpUri) { mutableStateOf(user.dpUri) }
    var selectedColorHex by remember(user.id, user.avatarSeedHue) { mutableLongStateOf(user.avatarSeedHue) }
    var localError by remember { mutableStateOf<String?>(null) }

    val dpPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pickedDpUri = uri.toString()
        }
    }

    val previewInitials = remember(name) {
        name.trim().split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "SS" }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "প্রোফাইল ডিজাইন · Profile Design",
            subtitle = "Change DP, Name, Bio & Preview",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Preview Card
            GlowingCard(
                borderColor = LuminousCyan.copy(alpha = 0.5f),
                backgroundColor = CobaltSurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "লাইভ প্রিভিউ · Live Preview",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = BengaliFontFamily),
                        color = LuminousCyan
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MingleAvatar(
                            initials = previewInitials,
                            seedColorHex = selectedColorHex,
                            size = 72.dp,
                            hasActiveStoryRing = true,
                            imageUri = pickedDpUri
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = name.ifBlank { "Your Name" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = IceWhite
                                )
                                if (user.viralBadgeAwarded) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Viral Badge",
                                        tint = AmberNearby,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Text(
                                text = user.handle,
                                style = MaterialTheme.typography.bodySmall,
                                color = LuminousCyan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = bio.ifBlank { "Your bio will appear here..." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = IceWhite.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }

            // Pick / Reset DP
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        dpPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, LuminousCyan),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pick_dp_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = LuminousCyan)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change DP Photo", color = IceWhite)
                }
                if (!pickedDpUri.isNullOrBlank()) {
                    TextButton(
                        onClick = { pickedDpUri = "" },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Use Initials", color = SlateSilver)
                    }
                }
            }

            // Avatar Accent Color Swatches
            Text(
                text = "Avatar Theme Color",
                style = MaterialTheme.typography.labelLarge,
                color = SlateSilver
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(avatarPaletteColors) { colorHex ->
                    val selected = selectedColorHex == colorHex
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(colorHex))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) IceWhite else MidnightOutline,
                                shape = CircleShape
                            )
                            .clickable { selectedColorHex = colorHex }
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it.take(50)
                    localError = null
                },
                label = { Text("নাম (Name)") },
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
                    .testTag("profile_design_name_input")
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(240) },
                label = { Text("বায়ো (Bio)") },
                minLines = 3,
                maxLines = 5,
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
                    .testTag("profile_design_bio_input")
            )

            if (localError != null) {
                Text(
                    text = localError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = CrimsonAlert
                )
            }

            Button(
                onClick = {
                    if (name.isBlank()) {
                        localError = "নাম খালি রাখা যাবে না।"
                    } else {
                        onSaveProfile(name, bio, pickedDpUri, selectedColorHex)
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_profile_design_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = IceWhite,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Saving...", color = IceWhite)
                } else {
                    Text(
                        text = "পরিবর্তন সেভ করুন (Save Changes)",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IceWhite
                    )
                }
            }
        }
    }
}

@Composable
fun PrivacySettingsScreen(
    currentMode: PrivacyMode,
    isSaving: Boolean,
    onSelectPrivacyMode: (PrivacyMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "প্রাইভেসি সেটিংস · Privacy",
            subtitle = "Switch between Private and Public anytime",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PrivacyChoiceCard(
                mode = PrivacyMode.PRIVATE,
                selected = currentMode == PrivacyMode.PRIVATE,
                enabled = !isSaving,
                title = "PRIVATE · প্রাইভেট",
                icon = Icons.Rounded.Lock,
                accentColor = AmberNearby,
                rules = listOf(
                    "শুধুমাত্র গ্রহণকৃত বন্ধুরা আপনার পোস্ট, স্টোরি ও রিলস দেখতে পারবেন।",
                    "শুধুমাত্র গ্রহণকৃত বন্ধুরা আপনাকে মেসেজ পাঠাতে পারবেন।",
                    "Non-friends cannot message or access restricted content."
                ),
                onClick = { onSelectPrivacyMode(PrivacyMode.PRIVATE) },
                testTag = "privacy_choice_private"
            )

            PrivacyChoiceCard(
                mode = PrivacyMode.PUBLIC,
                selected = currentMode == PrivacyMode.PUBLIC,
                enabled = !isSaving,
                title = "PUBLIC · পাবলিক",
                icon = Icons.Rounded.Public,
                accentColor = EmeraldOnline,
                rules = listOf(
                    "সবাই আপনার পোস্ট, স্টোরি ও রিলস দেখতে পারবেন।",
                    "সবাই আপনাকে মেসেজ পাঠাতে পারবেন।",
                    "বন্ধু নয় এমন ইউজারদের মেসেজ 'মেসেজ রিকোয়েস্ট' সেকশনে যাবে।"
                ),
                onClick = { onSelectPrivacyMode(PrivacyMode.PUBLIC) },
                testTag = "privacy_choice_public"
            )

            if (isSaving) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = LuminousCyan,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Updating database rules...", color = LuminousCyan)
                }
            }
        }
    }
}

@Composable
private fun PrivacyChoiceCard(
    mode: PrivacyMode,
    selected: Boolean,
    enabled: Boolean,
    title: String,
    icon: ImageVector,
    accentColor: Color,
    rules: List<String>,
    onClick: () -> Unit,
    testTag: String
) {
    GlowingCard(
        borderColor = if (selected) accentColor else MidnightOutline,
        backgroundColor = if (selected) accentColor.copy(alpha = 0.1f) else CobaltSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = title, tint = accentColor)
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IceWhite
                    )
                }
                RadioButton(
                    selected = selected,
                    onClick = if (enabled) onClick else null,
                    colors = RadioButtonDefaults.colors(
                        selectedColor = accentColor,
                        unselectedColor = SlateSilver
                    )
                )
            }
            rules.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                    color = SlateSilver
                )
            }
        }
    }
}

@Composable
fun BlockListScreen(
    blockedUsers: List<BlockedUser>,
    onUnblockUser: (BlockedUser) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "ব্লক লিস্ট · Block List",
            subtitle = "${blockedUsers.size} blocked user(s)",
            onBack = onBack
        )

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (blockedUsers.isEmpty()) {
                    item(key = "block_list_empty") {
                        GlowingCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Block,
                                    contentDescription = null,
                                    tint = SlateSilver,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "কোনো ব্লক করা ইউজার নেই",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = BengaliFontFamily),
                                    color = IceWhite
                                )
                                Text(
                                    text = "যেকোনো চ্যাটের উপরের ডানদিকের মেনু (⋮) থেকে ইউজারকে ব্লক করতে পারবেন।",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                    color = SlateSilver
                                )
                            }
                        }
                    }
                } else {
                    items(blockedUsers, key = { it.uid }) { blocked ->
                        GlowingCard(
                            borderColor = CrimsonAlert.copy(alpha = 0.45f),
                            backgroundColor = CobaltSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("blocked_user_card_${blocked.uid}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MingleAvatar(
                                    initials = blocked.initials,
                                    seedColorHex = blocked.avatarColorHex,
                                    size = 46.dp
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = blocked.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IceWhite
                                    )
                                    Text(
                                        text = "${blocked.handle} · Blocked ${blocked.blockedTimeLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateSilver
                                    )
                                }
                                Button(
                                    onClick = { onUnblockUser(blocked) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("unblock_user_${blocked.uid}")
                                ) {
                                    Text(
                                        text = "আনব্লক",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = BengaliFontFamily),
                                        color = IceWhite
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
