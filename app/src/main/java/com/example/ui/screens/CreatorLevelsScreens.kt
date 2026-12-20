package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.CreatorLevelStatus
import com.example.model.LevelChallengeMetric
import com.example.model.LiveStatistics
import com.example.model.UserProfile
import com.example.ui.components.GlowingCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LevelProgressScreen(
    selectedLevelNumber: Int,
    levels: List<CreatorLevelStatus>,
    liveStatistics: LiveStatistics,
    onSelectLevel: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeLevel = levels.firstOrNull { it.levelNumber == selectedLevelNumber } ?: levels.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "${activeLevel?.bengaliTitle ?: "লেভেল $selectedLevelNumber"} · Level $selectedLevelNumber",
            subtitle = "Real-time progress from Firestore database statistics",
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
                item(key = "level_switcher") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        levels.forEach { lvl ->
                            val selected = lvl.levelNumber == selectedLevelNumber
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLevel(lvl.levelNumber) },
                                label = {
                                    Text(
                                        text = lvl.bengaliTitle,
                                        fontFamily = BengaliFontFamily
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = when {
                                            lvl.isCompleted -> Icons.Rounded.CheckCircle
                                            lvl.isUnlocked -> Icons.Rounded.LockOpen
                                            else -> Icons.Rounded.Lock
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = IceWhite,
                                    selectedLeadingIconColor = IceWhite,
                                    containerColor = CobaltSurfaceElevated,
                                    labelColor = SlateSilver
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (activeLevel != null) {
                    item(key = "level_lock_banner") {
                        val isUnlocked = activeLevel.isUnlocked
                        val isCompleted = activeLevel.isCompleted
                        GlowingCard(
                            borderColor = when {
                                isCompleted -> EmeraldOnline
                                isUnlocked -> LuminousCyan.copy(alpha = 0.55f)
                                else -> AmberNearby.copy(alpha = 0.55f)
                            },
                            backgroundColor = when {
                                isCompleted -> EmeraldContainer.copy(alpha = 0.45f)
                                isUnlocked -> DeepCobaltContainer.copy(alpha = 0.55f)
                                else -> AmberContainer.copy(alpha = 0.35f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCompleted -> Icons.Rounded.CheckCircle
                                        isUnlocked -> Icons.Rounded.LockOpen
                                        else -> Icons.Rounded.Lock
                                    },
                                    contentDescription = null,
                                    tint = when {
                                        isCompleted -> EmeraldOnline
                                        isUnlocked -> LuminousCyan
                                        else -> AmberNearby
                                    },
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            isCompleted -> "${activeLevel.bengaliTitle} সম্পূর্ণ হয়েছে! (4/4 সম্পন্ন)"
                                            isUnlocked -> "${activeLevel.bengaliTitle} আনলক আছে (${activeLevel.completedCount}/4 সম্পন্ন)"
                                            else -> "${activeLevel.bengaliTitle} লক আছে"
                                        },
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = BengaliFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = IceWhite
                                    )
                                    Text(
                                        text = when {
                                            isCompleted -> "পরবর্তী লেভেলের দিকে এগিয়ে যান!"
                                            isUnlocked -> "সত্যিকারের ডাটাবেস পরিসংখ্যান অনুযায়ী প্রোগ্রেস অটো-আপডেট হচ্ছে।"
                                            else -> "লেভেল ${activeLevel.levelNumber - 1}-এর ৪টি চ্যালেঞ্জই সম্পন্ন না হওয়া পর্যন্ত এটি লক থাকবে।"
                                        },
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                        color = SlateSilver
                                    )
                                }
                            }
                        }
                    }

                    items(activeLevel.metrics, key = { "${activeLevel.levelNumber}_${it.key}" }) { metric ->
                        ChallengeMetricCard(metric = metric)
                    }
                }

                item(key = "live_stats_bottom") {
                    LiveStatisticsSummaryCard(stats = liveStatistics)
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
        }
    }
}

@Composable
private fun ChallengeMetricCard(metric: LevelChallengeMetric) {
    val formatter = NumberFormat.getIntegerInstance(Locale.US)
    val accent = if (metric.isCompleted) EmeraldOnline else LuminousCyan
    GlowingCard(
        borderColor = if (metric.isCompleted) EmeraldOnline.copy(alpha = 0.6f) else MidnightOutline,
        backgroundColor = CobaltSurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("challenge_metric_${metric.key}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (metric.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${metric.bengaliLabel} · ${metric.englishLabel}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = IceWhite
                    )
                }
                Surface(
                    color = if (metric.isCompleted) EmeraldContainer else MidnightBase,
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = if (metric.isCompleted) "সম্পন্ন" else "বাকি আছে",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { metric.progressFraction },
                color = accent,
                trackColor = MidnightBase,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Current: ${formatter.format(metric.currentCount)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = LuminousCyan
                )
                Text(
                    text = "Target: ${formatter.format(metric.targetCount)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = SlateSilver
                )
            }
        }
    }
}

@Composable
fun ViralCongratulationsScreen(
    user: UserProfile,
    level3: CreatorLevelStatus?,
    isViralUnlocked: Boolean,
    onClaimViralBadge: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(isViralUnlocked, user.viralBadgeAwarded) {
        if (isViralUnlocked && !user.viralBadgeAwarded) {
            onClaimViralBadge()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "🎉 অভিনন্দন! আমি ভাইরাল হয়ে গেছি",
            subtitle = if (isViralUnlocked) "Viral Milestone Achieved" else "Locked until Level 3 completes",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isViralUnlocked) {
                GlowingCard(
                    borderColor = AmberNearby,
                    backgroundColor = CobaltSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(AmberContainer.copy(alpha = 0.6f), CobaltSurfaceElevated)
                                )
                            )
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(AmberNearby.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Viral Trophy",
                                tint = AmberNearby,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                        Text(
                            text = "🎉 অভিনন্দন! আমি ভাইরাল হয়ে গেছি",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = AmberNearby,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${user.name}, আপনি লেভেল ১, লেভেল ২ এবং লেভেল ৩-এর সব চ্যালেঞ্জ বাস্তব ডাটাবেস পরিসংখ্যানের মাধ্যমে সম্পন্ন করেছেন!",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                            color = IceWhite,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            color = AmberContainer,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AmberNearby)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = AmberNearby)
                                Text(
                                    text = if (user.viralBadgeAwarded) "Viral Badge Active on Profile" else "Activating Viral Badge...",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AmberNearby
                                )
                            }
                        }
                        Button(
                            onClick = if (user.viralBadgeAwarded) onBack else onClaimViralBadge,
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("viral_badge_done_button")
                        ) {
                            Text(
                                text = if (user.viralBadgeAwarded) "প্রোফাইলে ফিরে যান" else "Viral Badge সংগ্রহ করুন",
                                fontFamily = BengaliFontFamily,
                                color = IceWhite
                            )
                        }
                    }
                }
            } else {
                GlowingCard(
                    borderColor = AmberNearby.copy(alpha = 0.45f),
                    backgroundColor = CobaltSurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Locked",
                            tint = AmberNearby,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "🎉 অভিনন্দন! আমি ভাইরাল হয়ে গেছি",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = IceWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "লেভেল ৩-এর সব ৪টি চ্যালেঞ্জ বাস্তব ডাটাবেস পরিসংখ্যান দিয়ে সম্পন্ন না হওয়া পর্যন্ত এই অপশনটি লক থাকবে।",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                            color = SlateSilver,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                level3?.metrics?.forEach { metric ->
                    ChallengeMetricCard(metric = metric)
                }
            }
        }
    }
}
