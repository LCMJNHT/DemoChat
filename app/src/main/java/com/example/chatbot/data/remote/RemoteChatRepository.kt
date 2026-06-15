package com.example.chatbot.data.remote

import com.example.chatbot.data.ChatRepository
import com.example.chatbot.data.session.AuthTokenStore
import com.example.chatbot.model.ChatMessage
import com.example.chatbot.model.Conversation
import com.example.chatbot.model.MessageRole
import com.example.chatbot.model.MessageStatus

class RemoteChatRepository(
    private val apiService: ChatApiService,
    private val tokenStore: AuthTokenStore
) : ChatRepository {
    override suspend fun login(account: String, password: String): Boolean {
        return runCatching {
            val response = apiService.login(LoginRequest(account = account, password = password))
            tokenStore.saveToken(response.token)
            true
        }.getOrDefault(false)
    }

    override suspend fun getConversations(): List<Conversation> {
        return apiService.getConversations().map { it.toModel() }
    }

    override suspend fun getConversation(conversationId: String): Conversation? {
        return runCatching { apiService.getConversation(conversationId).toModel() }.getOrNull()
    }

    override suspend fun createConversation(): Conversation {
        return apiService.createConversation().toModel()
    }

    override suspend fun sendMessage(conversationId: String, content: String): Conversation? {
        return runCatching {
            apiService.sendMessage(conversationId, SendMessageRequest(content = content)).toModel()
        }.getOrNull()
    }
}

private fun ConversationDto.toModel(): Conversation {
    return Conversation(
        id = id,
        title = title,
        lastMessage = lastMessage,
        updatedAt = updatedAt,
        isPinned = isPinned,
        unreadCount = unreadCount,
        messages = messages.map { it.toModel() }
    )
}

private fun ChatMessageDto.toModel(): ChatMessage {
    return ChatMessage(
        id = id,
        conversationId = conversationId,
        role = when (role) {
            "User" -> MessageRole.User
            else -> MessageRole.Assistant
        },
        content = content,
        status = when (status) {
            "Sending" -> MessageStatus.Sending
            "Failed" -> MessageStatus.Failed
            else -> MessageStatus.Sent
        },
        createdAt = createdAt
    )
}
