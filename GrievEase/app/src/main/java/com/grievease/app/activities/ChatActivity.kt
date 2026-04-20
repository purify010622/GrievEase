package com.grievease.app.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.grievease.app.GrievEaseApp
import com.grievease.app.R
import com.grievease.app.adapters.ChatAdapter
import com.grievease.app.databinding.ActivityChatBinding
import com.grievease.app.network.ChatMessageDto
import com.grievease.app.socket.SocketManager
import com.grievease.app.utils.AnimUtils
import com.grievease.app.viewmodels.ChatViewModel
import com.grievease.app.viewmodels.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.runBlocking

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var complaintId: String

    private val viewModel: ChatViewModel by viewModels {
        (application as GrievEaseApp).vmFactory
    }

    private var typingDebounceJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        complaintId = intent.getStringExtra("complaint_id") ?: run { finish(); return }
        val complaintTitle = intent.getStringExtra("complaint_title") ?: ""

        binding.tvComplaintRef.text = "#${complaintId.takeLast(8).uppercase()}"

        setupRecycler()
        setupInput()
        setupNavigation()
        observeMessages()
        observeSocketMessages()
        observeTyping()

        // Load history + join socket room
        viewModel.loadMessages(complaintId)
        SocketManager.connect()
        SocketManager.joinRoom(complaintId)
    }

    private fun setupRecycler() {
        chatAdapter = ChatAdapter(mutableListOf())
        binding.rvMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity).apply { stackFromEnd = true }
            adapter = chatAdapter
        }
    }

    private fun setupNavigation() {
        binding.btnBack.setOnClickListener {
            finish()
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right)
        }
    }

    private fun setupInput() {
        binding.fabSend.setOnClickListener {
            AnimUtils.buttonPress(it)
            val text = binding.etMessage.text.toString().trim()
            if (text.isEmpty()) return@setOnClickListener

            binding.etMessage.setText("")
            typingDebounceJob?.cancel()
            SocketManager.emitStopTyping(complaintId)

            // REST persist (socket also broadcasts in server.js on send_message event)
            viewModel.sendMessage(complaintId, text)
        }

        // Typing indicator
        binding.etMessage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (!s.isNullOrEmpty()) {
                    SocketManager.emitTyping(complaintId)
                    typingDebounceJob?.cancel()
                    typingDebounceJob = MainScope().launch {
                        delay(1000)
                        SocketManager.emitStopTyping(complaintId)
                    }
                } else {
                    SocketManager.emitStopTyping(complaintId)
                }
            }
        })
    }

    private fun observeMessages() {
        // Initial history load
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.messages.collect { state ->
                    when (state) {
                        is UiState.Loading -> {
                            binding.shimmerChat?.startShimmer()
                            binding.shimmerChat?.visibility = View.VISIBLE
                        }
                        is UiState.Success -> {
                            binding.shimmerChat?.stopShimmer()
                            binding.shimmerChat?.visibility = View.GONE
                            // History loaded — liveMessages now active
                        }
                        is UiState.Error -> {
                            binding.shimmerChat?.stopShimmer()
                            binding.shimmerChat?.visibility = View.GONE
                        }
                        else -> {}
                    }
                }
            }
        }

        // Live message list (history + new socket messages via viewModel.onSocketMessage)
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.liveMessages.collect { messages ->
                    val myId = runBlocking { (application as GrievEaseApp).tokenManager.getUserId() }
                    val mapped = messages.map { dto ->
                        com.grievease.app.models.ChatMessage(
                            id         = dto.id,
                            message    = dto.message,
                            senderId   = dto.sender.id,
                            senderName = dto.sender.name,
                            timestamp  = dto.createdAt.take(16).replace("T", " "),
                            type       = if (dto.sender.id == myId)
                                             com.grievease.app.models.MessageType.SENT
                                         else
                                             com.grievease.app.models.MessageType.RECEIVED
                        )
                    }
                    chatAdapter.setMessages(mapped)
                    if (messages.isNotEmpty()) {
                        binding.rvMessages.scrollToPosition(messages.size - 1)
                    }
                }
            }
        }
    }

    private fun observeSocketMessages() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                SocketManager.newMessage.collectLatest { msg ->
                    if (msg.complaintId == complaintId) {
                        viewModel.onSocketMessage(msg)
                    }
                }
            }
        }
    }

    private fun observeTyping() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                SocketManager.typing.collectLatest { event ->
                    runOnUiThread {
                        binding.typingIndicator?.visibility = if (event.isTyping) View.VISIBLE else View.GONE
                        binding.tvTypingName?.text = "${event.userName} is typing..."
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        typingDebounceJob?.cancel()
        SocketManager.leaveRoom(complaintId)
        super.onDestroy()
    }
}
