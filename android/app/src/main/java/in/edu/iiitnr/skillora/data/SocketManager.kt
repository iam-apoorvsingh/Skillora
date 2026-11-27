package `in`.edu.iiitnr.skillora.data

import io.socket.client.IO
import io.socket.client.Socket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

class SocketManager(private val tokenStore: TokenStore) {
    private var socket: Socket? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _notifications = MutableStateFlow<List<LiveNotification>>(emptyList())
    val notifications: StateFlow<List<LiveNotification>> = _notifications.asStateFlow()

    var onSwapEvent: (() -> Unit)? = null

    fun connect() {
        disconnect()
        val token = tokenStore.getToken() ?: return
        val baseUrl = tokenStore.getServerUrl().trimEnd('/')

        try {
            val opts = IO.Options().apply {
                auth = mapOf("token" to token)
                reconnection = true
                reconnectionAttempts = 5
                reconnectionDelay = 1500
            }
            val s = IO.socket(baseUrl, opts)

            s.on(Socket.EVENT_CONNECT) {
                _isConnected.value = true
            }

            s.on(Socket.EVENT_DISCONNECT) {
                _isConnected.value = false
            }

            s.on("swap:request") { args ->
                val data = args.firstOrNull() as? JSONObject
                val msg = data?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: "Someone proposed a new skill swap!"
                pushNotification("swap_request", "New Swap Request", msg)
                onSwapEvent?.invoke()
            }

            s.on("swap:updated") { args ->
                val data = args.firstOrNull() as? JSONObject
                val status = data?.optString("newStatus") ?: "UPDATED"
                pushNotification("swap_updated", "Swap $status", "A swap status changed to $status")
                onSwapEvent?.invoke()
            }

            s.on("session:rated") { args ->
                val data = args.firstOrNull() as? JSONObject
                val msg = data?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: "You received a new peer review!"
                pushNotification("session_rated", "New Peer Review", msg)
                onSwapEvent?.invoke()
            }

            s.connect()
            socket = s
        } catch (_: Exception) {
            _isConnected.value = false
        }
    }

    fun disconnect() {
        socket?.disconnect()
        socket?.off()
        socket = null
        _isConnected.value = false
    }

    fun markAllRead() {
        _notifications.value = _notifications.value.map { it.copy(read = true) }
    }

    fun clearAll() {
        _notifications.value = emptyList()
    }

    private fun pushNotification(type: String, title: String, message: String) {
        val item = LiveNotification(
            id = System.currentTimeMillis(),
            type = type,
            title = title,
            message = message,
            read = false
        )
        _notifications.value = (listOf(item) + _notifications.value).take(30)
    }
}
