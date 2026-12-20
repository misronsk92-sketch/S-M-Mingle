package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ConnectionMode
import com.example.model.IntegrationCapabilityItem
import com.example.model.NetworkOverrideMode
import com.example.ui.components.GlowingCard
import com.example.ui.components.IntegrationTierBadge
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.SlateSilver
import com.example.viewmodel.ConnectionArchitectureState

@Composable
fun ArchitectureSheetContent(
    connectionState: ConnectionArchitectureState,
    integrationItems: List<IntegrationCapabilityItem>,
    onSelectOverrideMode: (NetworkOverrideMode) -> Unit,
    onOpenNearbyRadar: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "arch_header") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Hybrid Connection Architecture",
                    style = MaterialTheme.typography.headlineSmall,
                    color = IceWhite
                )
                Text(
                    text = "Automatic Online Cloud <-> Google Nearby Offline P2P routing",
                    style = MaterialTheme.typography.bodySmall,
                    color = LuminousCyan
                )
            }
        }

        item(key = "live_telemetry_card") {
            GlowingCard(
                borderColor = when (connectionState.activeMode) {
                    ConnectionMode.AUTO_ONLINE_CLOUD -> EmeraldOnline.copy(alpha = 0.5f)
                    ConnectionMode.AUTO_NEARBY_P2P -> AmberNearby.copy(alpha = 0.5f)
                    ConnectionMode.OFFLINE_QUEUED -> CrimsonAlert.copy(alpha = 0.5f)
                },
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
                        Text(
                            text = "Active Route: ${connectionState.activeMode.title}",
                            style = MaterialTheme.typography.titleMedium,
                            color = IceWhite
                        )
                        Text(
                            text = "OS: ${if (connectionState.osInternetAvailable) connectionState.osTransportLabel else "No Internet"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (connectionState.osInternetAvailable) EmeraldOnline else AmberNearby
                        )
                    }

                    Text(
                        text = connectionState.lastArchitectureEvent,
                        style = MaterialTheme.typography.bodySmall,
                        color = SlateSilver
                    )

                    Text(
                        text = "Routing Rule: Internet Up -> Online Cloud Relay | Internet Down & Nearby Peer Paired -> Google Nearby P2P | Neither -> Outbox Queue (${connectionState.queuedOutboxCount} pending)",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousCyan
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NetworkOverrideMode.entries) { mode ->
                            FilterChip(
                                selected = connectionState.overrideMode == mode,
                                onClick = { onSelectOverrideMode(mode) },
                                label = { Text(mode.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricBlue,
                                    selectedLabelColor = IceWhite,
                                    containerColor = CobaltSurfaceElevated,
                                    labelColor = SlateSilver
                                ),
                                modifier = Modifier.testTag("sheet_override_${mode.name}")
                            )
                        }
                    }

                    Surface(
                        color = MidnightBase,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MidnightOutline),
                        onClick = onOpenNearbyRadar,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Open Nearby Radar (${connectionState.nearbyPeers.count { it.isConnected }} paired peers) ->",
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberNearby,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        item(key = "matrix_title") {
            Text(
                text = "Implemented vs Backend / Device-to-Device",
                style = MaterialTheme.typography.titleMedium,
                color = IceWhite,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(integrationItems, key = { it.id }) { item ->
            GlowingCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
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

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
