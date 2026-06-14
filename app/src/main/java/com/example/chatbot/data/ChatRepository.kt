package com.example.chatbot.data

import com.example.chatbot.model.Conversation

interface ChatRepository {
    suspend fun login(account: String, password: String): Boolean
    suspend fun getConversations(): List<Conversation>
    suspend fun getConversation(conversationId: String): Conversation?
    suspend fun createConversation(): Conversation
    suspend fun sendMessage(conversationId: String, content: String): Conversation?
}
