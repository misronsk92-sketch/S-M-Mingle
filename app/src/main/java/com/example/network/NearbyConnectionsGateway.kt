package com.example.network

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.NearbyPeerInfo
import com.example.model.WireChatEnvelope
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.ConnectionsStatusCodes
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Abstraction for Nearby Offline P2P messaging.
 * Separates the real Google Nearby Connections SDK implementation from the local single-device
 * prototype simulator so the UI works end-to-end while keeping hardware P2P boundaries explicit.
 */
interface NearbyConnectionsGateway {
    val isScanning: StateFlow<Boolean>
    val discoveredPeers: StateFlow<List<NearbyPeerInfo>>
    val incomingPackets: SharedFlow<WireChatEnvelope>
    val lastTransportEvent: StateFlow<String>

    fun startMesh(localDisplayName: String)
    fun stopMesh()
    fun connectToPeer(endpointId: String, localDisplayName: String)
    fun sendPacket(endpointId: String, envelope: WireChatEnvelope): Boolean
}

object NearbyPermissionsHelper {
    fun requiredPermissions(): Array<String> {
        val perms = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms += Manifest.permission.NEARBY_WIFI_DEVICES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            perms += Manifest.permission.BLUETOOTH_SCAN
            perms += Manifest.permission.BLUETOOTH_ADVERTISE
            perms += Manifest.permission.BLUETOOTH_CONNECT
        } else {
            perms += Manifest.permission.ACCESS_FINE_LOCATION
        }
        return perms.toTypedArray()
    }

    fun hasAllPermissions(context: Context): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }
}

/**
 * Real Google Nearby Connections implementation using Strategy.P2P_CLUSTER.
 * Requires 2+ physical Android devices with Bluetooth/Wi-Fi Direct permissions granted.
 */
class GoogleNearbyConnectionsGateway(
    private val context: Context
) : NearbyConnectionsGateway {

    companion object {
        const val SERVICE_ID = "com.aistudio.ssminglechat.nearby.mesh"
    }

    private val json = Json { ignoreUnknownKeys = true }
    private val client: ConnectionsClient by lazy { Nearby.getConnectionsClient(context) }

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _discoveredPeers = MutableStateFlow<List<NearbyPeerInfo>>(emptyList())
    override val discoveredPeers: StateFlow<List<NearbyPeerInfo>> = _discoveredPeers.asStateFlow()

    private val _incomingPackets = MutableSharedFlow<WireChatEnvelope>(extraBufferCapacity = 32)
    override val incomingPackets: SharedFlow<WireChatEnvelope> = _incomingPackets.asSharedFlow()

    private val _lastTransportEvent = MutableStateFlow("Nearby radio idle")
    override val lastTransportEvent: StateFlow<String> = _lastTransportEvent.asStateFlow()

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            runCatching {
                val envelope = json.decodeFromString<WireChatEnvelope>(bytes.decodeToString())
                _incomingPackets.tryEmit(envelope)
                _lastTransportEvent.value = "Received Nearby payload from $endpointId"
            }
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) = Unit
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, connectionInfo: ConnectionInfo) {
            client.acceptConnection(endpointId, payloadCallback)
            _lastTransportEvent.value = "Accepting Nearby handshake from ${connectionInfo.endpointName}"
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            val connected = result.status.statusCode == ConnectionsStatusCodes.STATUS_OK
            _discoveredPeers.value = _discoveredPeers.value.map { peer ->
                if (peer.endpointId == endpointId) peer.copy(isConnected = connected) else peer
            }
            _lastTransportEvent.value = if (connected) {
                "Nearby P2P connected: $endpointId"
            } else {
                "Nearby handshake failed (${result.status.statusCode})"
            }
        }

        override fun onDisconnected(endpointId: String) {
            _discoveredPeers.value = _discoveredPeers.value.map { peer ->
                if (peer.endpointId == endpointId) peer.copy(isConnected = false) else peer
            }
            _lastTransportEvent.value = "Nearby peer disconnected: $endpointId"
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            val existing = _discoveredPeers.value.any { it.endpointId == endpointId }
            if (!existing) {
                _discoveredPeers.value = _discoveredPeers.value + NearbyPeerInfo(
                    endpointId = endpointId,
                    displayName = info.endpointName,
                    handle = "@nearby_${endpointId.take(4)}",
                    isConnected = false,
                    isSimulated = false,
                    signalStrengthLabel = "BLE / Wi-Fi Direct"
                )
            }
            _lastTransportEvent.value = "Found Nearby peer: ${info.endpointName}"
        }

        override fun onEndpointLost(endpointId: String) {
            _discoveredPeers.value = _discoveredPeers.value.filterNot { it.endpointId == endpointId }
            _lastTransportEvent.value = "Lost Nearby peer: $endpointId"
        }
    }

    override fun startMesh(localDisplayName: String) {
        if (!NearbyPermissionsHelper.hasAllPermissions(context)) {
            _lastTransportEvent.value = "Missing Nearby Bluetooth/Wi-Fi permissions"
            return
        }
        val advertisingOptions = AdvertisingOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()
        val discoveryOptions = DiscoveryOptions.Builder()
            .setStrategy(Strategy.P2P_CLUSTER)
            .build()

        client.startAdvertising(
            localDisplayName,
            SERVICE_ID,
            connectionLifecycleCallback,
            advertisingOptions
        ).addOnSuccessListener {
            _isScanning.value = true
            _lastTransportEvent.value = "Advertising P2P_CLUSTER as $localDisplayName"
        }.addOnFailureListener { err ->
            _lastTransportEvent.value = "Nearby advertise unavailable: ${err.localizedMessage}"
        }

        client.startDiscovery(
            SERVICE_ID,
            endpointDiscoveryCallback,
            discoveryOptions
        ).addOnSuccessListener {
            _isScanning.value = true
        }.addOnFailureListener { err ->
            _lastTransportEvent.value = "Nearby discovery unavailable: ${err.localizedMessage}"
        }
    }

    override fun stopMesh() {
        runCatching {
            client.stopAdvertising()
            client.stopDiscovery()
            client.stopAllEndpoints()
        }
        _isScanning.value = false
        _lastTransportEvent.value = "Nearby radio stopped"
    }

    override fun connectToPeer(endpointId: String, localDisplayName: String) {
        if (!NearbyPermissionsHelper.hasAllPermissions(context)) {
            _lastTransportEvent.value = "Grant Nearby permissions to pair physical device"
            return
        }
        client.requestConnection(localDisplayName, endpointId, connectionLifecycleCallback)
    }

    override fun sendPacket(endpointId: String, envelope: WireChatEnvelope): Boolean {
        val peerConnected = _discoveredPeers.value.any { it.endpointId == endpointId && it.isConnected }
        if (!peerConnected) return false
        val encoded = json.encodeToString(envelope).encodeToByteArray()
        client.sendPayload(endpointId, Payload.fromBytes(encoded))
        _lastTransportEvent.value = "Sent Nearby byte payload to $endpointId"
        return true
    }
}
