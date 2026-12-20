package com.example.network

import com.example.model.NearbyPeerInfo
import com.example.model.WireChatEnvelope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.UUID

/**
 * Architectural contract for distant online messaging (across cities/countries).
 * In production, this binds to a WebSocket / Firebase Firestore / Push Notification relay.
 * In this prototype, [PrototypeOnlineRelayGateway] handles immediate local interaction while
 * [OkHttpRemoteRelayBlueprint] documents the production socket transport.
 */
interface OnlineMessagingGateway {
    val isRelayConnected: StateFlow<Boolean>
    val incomingMessages: SharedFlow<WireChatEnvelope>
    val lastRelayEvent: StateFlow<String>

    suspend fun connectRelay(userId: String)
    suspend fun disconnectRelay()
    suspend fun sendDistantMessage(envelope: WireChatEnvelope): Boolean
}

class PrototypeOnlineRelayGateway : OnlineMessagingGateway {
    private val _isRelayConnected = MutableStateFlow(true)
    override val isRelayConnected: StateFlow<Boolean> = _isRelayConnected.asStateFlow()

    private val _incomingMessages = MutableSharedFlow<WireChatEnvelope>(extraBufferCapacity = 32)
    override val incomingMessages: SharedFlow<WireChatEnvelope> = _incomingMessages.asSharedFlow()

    private val _lastRelayEvent = MutableStateFlow("Prototype distant relay ready")
    override val lastRelayEvent: StateFlow<String> = _lastRelayEvent.asStateFlow()

    override suspend fun connectRelay(userId: String) {
        _isRelayConnected.value = true
        _lastRelayEvent.value = "Online relay attached (prototype mode) for $userId"
    }

    override suspend fun disconnectRelay() {
        _isRelayConnected.value = false
        _lastRelayEvent.value = "Online relay paused (offline mode)"
    }

    override suspend fun sendDistantMessage(envelope: WireChatEnvelope): Boolean {
        if (!_isRelayConnected.value) return false
        _lastRelayEvent.value = "Distant packet delivered via Prototype Relay (${envelope.messageId.take(6)})"
        return true
    }

    suspend fun simulateDistantReply(threadId: String, friendId: String, friendName: String, replyText: String) {
        delay(850)
        _incomingMessages.emit(
            WireChatEnvelope(
                messageId = UUID.randomUUID().toString(),
                threadId = threadId,
                senderId = friendId,
                senderName = friendName,
                body = replyText,
                sentAtMillis = System.currentTimeMillis(),
                channelTag = "ONLINE_CLOUD_RELAY"
            )
        )
    }
}

/**
 * Production OkHttp WebSocket relay blueprint for distant users (requires backend server URL).
 * Kept cleanly separated from prototype state so replacing the prototype gateway is a 1-line swap.
 */
@Suppress("unused")
class OkHttpRemoteRelayBlueprint(
    private val okHttpClient: OkHttpClient,
    private val relayWssUrl: String
) {
    private var webSocket: WebSocket? = null

    fun openSocket(authToken: String, onFrame: (String) -> Unit) {
        val request = Request.Builder()
            .url(relayWssUrl)
            .addHeader("Authorization", "Bearer $authToken")
            .build()
        webSocket = okHttpClient.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(webSocket: WebSocket, text: String) {
                onFrame(text)
            }
        })
    }

    fun sendFrame(serializedEnvelope: String): Boolean = webSocket?.send(serializedEnvelope) == true

    fun closeSocket() {
        webSocket?.close(1000, "Client closed")
        webSocket = null
    }
}

/**
 * Single-device prototype simulator for Google Nearby Connections so users can test
 * offline P2P peer discovery and messaging in the emulator alongside the real SDK client.
 */
class PrototypeNearbySimulator(
    private val scope: CoroutineScope
) : NearbyConnectionsGateway {

    private val _isScanning = MutableStateFlow(false)
    override val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _discoveredPeers = MutableStateFlow(
        listOf(
            NearbyPeerInfo(
                endpointId = "sim_peer_rafiul",
                displayName = "Rafiul Islam",
                handle = "@rafiul.dhk",
                isConnected = true,
                isSimulated = true,
                signalStrengthLabel = "Simulated BLE · 4m"
            ),
            NearbyPeerInfo(
                endpointId = "sim_peer_nusrat",
                displayName = "Nusrat Jahan",
                handle = "@nusrat.n",
                isConnected = false,
                isSimulated = true,
                signalStrengthLabel = "Simulated Wi-Fi Direct · 11m"
            )
        )
    )
    override val discoveredPeers: StateFlow<List<NearbyPeerInfo>> = _discoveredPeers.asStateFlow()

    private val _incomingPackets = MutableSharedFlow<WireChatEnvelope>(extraBufferCapacity = 32)
    override val incomingPackets: SharedFlow<WireChatEnvelope> = _incomingPackets.asSharedFlow()

    private val _lastTransportEvent = MutableStateFlow("Simulated Nearby mesh ready (single-device prototype)")
    override val lastTransportEvent: StateFlow<String> = _lastTransportEvent.asStateFlow()

    override fun startMesh(localDisplayName: String) {
        _isScanning.value = true
        _lastTransportEvent.value = "Scanning simulated Nearby peers for $localDisplayName"
    }

    override fun stopMesh() {
        _isScanning.value = false
        _lastTransportEvent.value = "Nearby scan paused"
    }

    override fun connectToPeer(endpointId: String, localDisplayName: String) {
        _discoveredPeers.value = _discoveredPeers.value.map { peer ->
            if (peer.endpointId == endpointId) peer.copy(isConnected = true) else peer
        }
        val name = _discoveredPeers.value.firstOrNull { it.endpointId == endpointId }?.displayName ?: endpointId
        _lastTransportEvent.value = "Connected via Nearby P2P to $name"
    }

    override fun sendPacket(endpointId: String, envelope: WireChatEnvelope): Boolean {
        val peer = _discoveredPeers.value.firstOrNull { it.endpointId == endpointId } ?: return false
        if (!peer.isConnected) return false
        _lastTransportEvent.value = "Sent offline Nearby P2P packet to ${peer.displayName}"
        scope.launch(Dispatchers.Default) {
            delay(750)
            _incomingPackets.emit(
                WireChatEnvelope(
                    messageId = UUID.randomUUID().toString(),
                    threadId = envelope.threadId,
                    senderId = envelope.threadId.removePrefix("thread_"),
                    senderName = peer.displayName,
                    body = "Received offline via Nearby P2P: \"${envelope.body.take(40)}\"",
                    sentAtMillis = System.currentTimeMillis(),
                    channelTag = "GOOGLE_NEARBY_P2P"
                )
            )
        }
        return true
    }
}
