package com.example.chatbot.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ChatApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @GET("conversations")
    suspend fun getConversations(): List<ConversationDto>

    @GET("conversations/{conversationId}")
    suspend fun getConversation(@Path("conversationId") conversationId: String): ConversationDto

    @POST("conversations")
    suspend fun createConversation(): ConversationDto

    @POST("conversations/{conversationId}/messages")
    suspend fun sendMessage(
        @Path("conversationId") conversationId: String,
        @Body request: SendMessageRequest
    ): ConversationDto
}

data class LoginRequest(
    val account: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: String,
    val email: String,
    val username: String
)

data class ConversationDto(
    val id: String,
    val title: String,
    val lastMessage: String,
    val updatedAt: String,
    val isPinned: Boolean,
    val unreadCount: Int,
    val messages: List<ChatMessageDto> = emptyList()
)

data class ChatMessageDto(
    val id: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val status: String,
    val createdAt: String
)

data class SendMessageRequest(
    val content: String
)
