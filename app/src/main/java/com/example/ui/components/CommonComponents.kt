package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothSearching
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ConnectionMode
import com.example.model.IntegrationTier
import com.example.model.PresenceStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNearby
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
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.SlateSilver

@Composable
fun MingleAvatar(
    initials: String,
    seedColorHex: Long,
    size: Dp = 46.dp,
    presence: PresenceStatus? = null,
    hasActiveStoryRing: Boolean = false,
    isStoryViewed: Boolean = false,
    imageUri: String? = null
) {
    val ringBrush = when {
        hasActiveStoryRing && !isStoryViewed -> Brush.sweepGradient(
            listOf(LuminousCyan, ElectricBlue, Color(0xFF6366F1), LuminousCyan)
        )
        hasActiveStoryRing && isStoryViewed -> Brush.linearGradient(
            listOf(MidnightOutline, MidnightOutline)
        )
        else -> null
    }

    Box(
        modifier = Modifier.size(if (hasActiveStoryRing) size + 8.dp else size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (hasActiveStoryRing) size + 6.dp else size)
                .then(
                    if (ringBrush != null) {
                        Modifier
                            .clip(CircleShape)
                            .border(width = 2.5.dp, brush = ringBrush, shape = CircleShape)
                            .padding(3.5.dp)
                    } else {
                        Modifier
                    }
                )
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(seedColorHex),
                            Color(seedColorHex).copy(alpha = 0.65f)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!imageUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(imageUri),
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = IceWhite
                    ),
                    maxLines = 1
                )
            }
        }

        if (presence != null) {
            val dotColor = when (presence) {
                PresenceStatus.ONLINE -> EmeraldOnline
                PresenceStatus.NEARBY -> AmberNearby
                PresenceStatus.OFFLINE -> SlateSilver
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(DeepNavySurface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
    }
}

@Composable
fun ConnectionStatusPill(
    mode: ConnectionMode,
    queuedCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when (mode) {
            ConnectionMode.AUTO_ONLINE_CLOUD -> EmeraldContainer
            ConnectionMode.AUTO_NEARBY_P2P -> AmberContainer
            ConnectionMode.OFFLINE_QUEUED -> CrimsonContainer
        },
        label = "pillBg"
    )
    val accentColor by animateColorAsState(
        targetValue = when (mode) {
            ConnectionMode.AUTO_ONLINE_CLOUD -> EmeraldOnline
            ConnectionMode.AUTO_NEARBY_P2P -> AmberNearby
            ConnectionMode.OFFLINE_QUEUED -> CrimsonAlert
        },
        label = "pillAccent"
    )
    val icon = when (mode) {
        ConnectionMode.AUTO_ONLINE_CLOUD -> Icons.Rounded.CloudDone
        ConnectionMode.AUTO_NEARBY_P2P -> Icons.Rounded.WifiTethering
        ConnectionMode.OFFLINE_QUEUED -> Icons.Rounded.CloudOff
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier
            .testTag("connection_status_pill")
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = mode.title,
                tint = accentColor,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (queuedCount > 0) "${mode.title} · $queuedCount" else mode.title,
                style = MaterialTheme.typography.labelMedium,
                color = IceWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun IntegrationTierBadge(
    tier: IntegrationTier,
    modifier: Modifier = Modifier
) {
    val (bg, border, text) = when (tier) {
        IntegrationTier.IMPLEMENTED_PROTOTYPE ->
            Triple(EmeraldContainer, EmeraldOnline, EmeraldOnline)
        IntegrationTier.REQUIRES_BACKEND ->
            Triple(DeepCobaltContainer, ElectricBlue, LuminousCyan)
        IntegrationTier.REQUIRES_DEVICE_RADIO ->
            Triple(AmberContainer, AmberNearby, AmberNearby)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Text(
            text = tier.label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = IceWhite
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun GlowingCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MidnightOutline,
    backgroundColor: Color = DeepNavySurface,
    content: @Composable () -> Unit
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
        modifier = modifier
    ) {
        content()
    }
}

@Composable
fun TransportArchitectureCallout(
    title: String,
    description: String,
    isNearby: Boolean = false,
    onInspectArchitecture: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CobaltSurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isNearby) AmberNearby.copy(alpha = 0.45f) else ElectricBlue.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onInspectArchitecture != null) Modifier.clickable(onClick = onInspectArchitecture) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isNearby) AmberContainer else DeepCobaltContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isNearby) Icons.Rounded.BluetoothSearching else Icons.Rounded.Hub,
                    contentDescription = title,
                    tint = if (isNearby) AmberNearby else LuminousCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = IceWhite
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
        }
    }
}
