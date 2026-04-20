package com.grievease.app.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.grievease.app.databinding.ItemChatMessageBinding
import com.grievease.app.models.ChatMessage
import com.grievease.app.models.MessageType
import com.grievease.app.utils.AnimUtils

class ChatAdapter(
    private var messages: MutableList<ChatMessage> = mutableListOf()
) : RecyclerView.Adapter<ChatAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemChatMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val message = messages[position]

        with(holder.binding) {
            // Hide all containers first
            sentContainer.visibility = View.GONE
            receivedContainer.visibility = View.GONE
            tvSystemMessage.visibility = View.GONE

            when (message.type) {
                MessageType.SENT -> {
                    sentContainer.visibility = View.VISIBLE
                    tvSentMessage.text = message.message
                    tvSentTime.text = message.timestamp
                    AnimUtils.slideUp(sentContainer, translationY = 20f)
                }
                MessageType.RECEIVED -> {
                    receivedContainer.visibility = View.VISIBLE
                    tvSenderName.text = message.senderName
                    tvReceivedMessage.text = message.message
                    tvReceivedTime.text = message.timestamp
                    AnimUtils.slideUp(receivedContainer, translationY = 20f)
                }
                MessageType.SYSTEM -> {
                    tvSystemMessage.visibility = View.VISIBLE
                    tvSystemMessage.text = message.message
                    AnimUtils.fadeIn(tvSystemMessage)
                }
                MessageType.DATE_SEPARATOR -> {
                    tvSystemMessage.visibility = View.VISIBLE
                    tvSystemMessage.text = message.message
                }
            }
        }
    }

    override fun getItemCount() = messages.size

    fun setMessages(newMessages: List<ChatMessage>) {
        messages.clear()
        messages.addAll(newMessages)
        notifyDataSetChanged()
    }

    fun addMessage(message: ChatMessage) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}
