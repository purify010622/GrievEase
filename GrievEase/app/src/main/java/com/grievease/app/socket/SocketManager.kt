package com.grievease.app.socket

import android.util.Log
import com.grievease.app.BuildConfig
import com.grievease.app.data.TokenManager
import com.grievease.app.network.ChatMessageDto
import com.google.gson.Gson
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import java.net.URI

/**
 * STEP 6 — SocketManager
 *
 * Wraps socket.io-client v2.1.0 (compatible with socket.io v4.x server).
 * Events:
 *   Emit:    join_room, leave_room, send_message, typing, stop_typing
 *   Listen:  receive_message, complaint_status_changed, typing, stop_typing
 *
 * The BASE_URL here should point to the same port as the Express server,
 * NOT the /api/v1 path — socket.io lives on the root.
 */
object SocketManager {

    private const val TAG = "SocketManager"
    // Strip /api/v1/ suffix for socket endpoint
    private val SOCKET_URL = BuildConfig.BASE_URL.removeSuffix("api/v1/")

    private lateinit var tokenManager: TokenManager
    private var socket: Socket? = null
    private val gson = Gson()

    // ── Shared flows (observed by ChatActivity) ───────────────────────────────
    private val _newMessage = MutableSharedFlow<ChatMessageDto>(extraBufferCapacity = 50)
    val newMessage: SharedFlow<ChatMessageDto> = _newMessage.asSharedFlow()

    private val _typing = MutableSharedFlow<TypingEvent>(extraBufferCapacity = 10)
    val typing: SharedFlow<TypingEvent> = _typing.asSharedFlow()

    private val _statusChanged = MutableSharedFlow<StatusChangedEvent>(extraBufferCapacity = 10)
    val statusChanged: SharedFlow<StatusChangedEvent> = _statusChanged.asSharedFlow()

    data class TypingEvent(val userId: String, val userName: String, val isTyping: Boolean)
    data class StatusChangedEvent(val complaintId: String, val newStatus: String)

    // ── Init ──────────────────────────────────────────────────────────────────
    fun init(tm: TokenManager) {
        tokenManager = tm
    }

    // ── Connect ───────────────────────────────────────────────────────────────
    fun connect() {
        if (socket?.connected() == true) return

        val token = runBlocking { tokenManager.getAccessToken() }

        val options = IO.Options.builder()
            .setAuth(mapOf("token" to token))
            .setReconnection(true)
            .setReconnectionAttempts(5)
            .setReconnectionDelay(1000)
            .build()

        try {
            socket = IO.socket(URI.create(SOCKET_URL), options)
            attachListeners()
            socket?.connect()
            Log.d(TAG, "Connecting to socket at $SOCKET_URL")
        } catch (e: Exception) {
            Log.e(TAG, "Socket connection error: ${e.message}")
        }
    }

    // ── Disconnect ────────────────────────────────────────────────────────────
    fun disconnect() {
        socket?.disconnect()
        socket = null
        Log.d(TAG, "Socket disconnected")
    }

    // ── Join / Leave chat room ─────────────────────────────────────────────────
    fun joinRoom(complaintId: String) {
        socket?.emit("join_room", JSONObject().put("complaintId", complaintId))
        Log.d(TAG, "Joined room: $complaintId")
    }

    fun leaveRoom(complaintId: String) {
        socket?.emit("leave_room", JSONObject().put("complaintId", complaintId))
    }

    // ── Send message via socket (faster than REST for chat) ──────────────────
    fun sendMessage(complaintId: String, message: String, senderId: String, senderName: String) {
        val data = JSONObject().apply {
            put("complaintId", complaintId)
            put("message", message)
            put("senderId", senderId)
            put("senderName", senderName)
        }
        socket?.emit("send_message", data)
    }

    // ── Typing indicators ─────────────────────────────────────────────────────
    fun emitTyping(complaintId: String) {
        socket?.emit("typing", JSONObject().put("complaintId", complaintId))
    }

    fun emitStopTyping(complaintId: String) {
        socket?.emit("stop_typing", JSONObject().put("complaintId", complaintId))
    }

    // ── Listeners ─────────────────────────────────────────────────────────────
    private fun attachListeners() {
        socket?.apply {

            on(Socket.EVENT_CONNECT) {
                Log.d(TAG, "Socket connected ✓")
            }

            on(Socket.EVENT_DISCONNECT) {
                Log.d(TAG, "Socket disconnected")
            }

            on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.e(TAG, "Connection error: ${args.firstOrNull()}")
            }

            on("receive_message") { args ->
                val json = args.firstOrNull() as? JSONObject ?: return@on
                try {
                    val msg = gson.fromJson(json.toString(), ChatMessageDto::class.java)
                    _newMessage.tryEmit(msg)
                } catch (e: Exception) {
                    Log.e(TAG, "Parsing receive_message failed: ${e.message}")
                }
            }

            on("typing") { args ->
                val json = args.firstOrNull() as? JSONObject ?: return@on
                _typing.tryEmit(
                    TypingEvent(
                        userId = json.optString("userId"),
                        userName = json.optString("userName"),
                        isTyping = true
                    )
                )
            }

            on("stop_typing") { args ->
                val json = args.firstOrNull() as? JSONObject ?: return@on
                _typing.tryEmit(
                    TypingEvent(
                        userId = json.optString("userId"),
                        userName = json.optString("userName"),
                        isTyping = false
                    )
                )
            }

            on("complaint_status_changed") { args ->
                val json = args.firstOrNull() as? JSONObject ?: return@on
                _statusChanged.tryEmit(
                    StatusChangedEvent(
                        complaintId = json.optString("complaintId"),
                        newStatus = json.optString("status")
                    )
                )
            }
        }
    }
}
