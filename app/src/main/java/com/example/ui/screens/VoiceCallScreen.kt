package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.model.CallStage
import com.example.model.MessageDeliveryChannel
import com.example.model.VoiceCallSession
import com.example.ui.components.MingleAvatar
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.DeepNavySurface
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver

@Composable
fun VoiceCallScreen(
    callSession: VoiceCallSession,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onMicPermissionResult: (Boolean) -> Unit,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onEndCall)
    val context = LocalContext.current

    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onMicPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        onMicPermissionResult(granted)
    }

    val pulseTransition = rememberInfiniteTransition(label = "voicePulse")
    val outerScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outerScale"
    )
    val innerScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "innerScale"
    )

    val formattedTime = rememberFormattedDuration(callSession.durationSeconds)
    val isNearbyVoice = callSession.transportChannel == MessageDeliveryChannel.GOOGLE_NEARBY_P2P

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0A1633),
                        MidnightBase,
                        ObsidianBlack
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Transport Badge
            Surface(
                color = DeepCobaltContainer.copy(alpha = 0.8f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    1.dp,
                    if (isNearbyVoice) AmberNearby.copy(alpha = 0.6f) else LuminousCyan.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiTethering,
                        contentDescription = null,
                        tint = if (isNearbyVoice) AmberNearby else LuminousCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isNearbyVoice) "Nearby P2P Audio Channel" else "Online HD Voice Channel",
                        style = MaterialTheme.typography.labelLarge,
                        color = IceWhite
                    )
                }
            }

            // Center Avatar with Pulsing Midnight Blue Rings
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier.size(188.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(176.dp)
                            .scale(outerScale)
                            .clip(CircleShape)
                            .background(ElectricBlue.copy(alpha = 0.14f))
                    )
                    Box(
                        modifier = Modifier
                            .size(144.dp)
                            .scale(innerScale)
                            .clip(CircleShape)
                            .background(LuminousCyan.copy(alpha = 0.18f))
                    )
                    MingleAvatar(
                        initials = callSession.friend.initials,
                        seedColorHex = callSession.friend.avatarColorHex,
                        size = 112.dp
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = callSession.friend.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = IceWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = callSession.friend.handle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateSilver
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (callSession.stage == CallStage.CONNECTED) formattedTime else callSession.stage.label,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (callSession.stage == CallStage.CONNECTED) EmeraldOnline else LuminousCyan,
                        modifier = Modifier.testTag("voice_call_status_text")
                    )
                }

                // Clear Prototype vs Live WebRTC/P2P Audio Separation Banner
                Surface(
                    color = DeepNavySurface.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MidnightOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (!callSession.hasMicPermission) {
                                micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.voice_call_prototype_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateSilver,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (callSession.hasMicPermission) {
                                "Microphone permission granted"
                            } else {
                                "Tap here to grant RECORD_AUDIO permission"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (callSession.hasMicPermission) EmeraldOnline else LuminousCyan
                        )
                    }
                }
            }

            // Bottom Call Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallActionCircle(
                    icon = if (callSession.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    label = if (callSession.isMuted) "Unmute" else "Mute",
                    active = callSession.isMuted,
                    onClick = {
                        if (!callSession.hasMicPermission) {
                            micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                        onToggleMute()
                    },
                    testTag = "voice_mute_button"
                )

                Surface(
                    color = CrimsonAlert,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("voice_end_call_button")
                        .clip(CircleShape)
                        .clickable(onClick = onEndCall)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "End voice call",
                            tint = IceWhite,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                CallActionCircle(
                    icon = Icons.Rounded.VolumeUp,
                    label = if (callSession.isSpeakerOn) "Speaker On" else "Speaker",
                    active = callSession.isSpeakerOn,
                    onClick = onToggleSpeaker,
                    testTag = "voice_speaker_button"
                )
            }
        }
    }
}

@Composable
private fun CallActionCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            color = if (active) ElectricBlue else CobaltSurfaceElevated,
            shape = CircleShape,
            border = BorderStroke(1.dp, if (active) LuminousCyan else MidnightOutline),
            modifier = Modifier
                .size(60.dp)
                .testTag(testTag)
                .clip(CircleShape)
                .clickable(onClick = onClick)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = IceWhite,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = IceWhite
        )
    }
}

@Composable
private fun rememberFormattedDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
