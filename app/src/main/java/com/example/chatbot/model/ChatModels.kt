package com.example.chatbot.model

data class Conversation(
    val id: String,
    val title: String,
    val lastMessage: String,
    val updatedAt: String,
    val isPinned: Boolean = false,
    val unreadCount: Int = 0,
    val messages: List<ChatMessage> = emptyList()
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val role: MessageRole,
    val content: String,
    val status: MessageStatus = MessageStatus.Sent,
    val createdAt: String
)

enum class MessageRole {
    User,
    Assistant
}

enum class MessageStatus {
    Sending,
    Sent,
    Failed
}