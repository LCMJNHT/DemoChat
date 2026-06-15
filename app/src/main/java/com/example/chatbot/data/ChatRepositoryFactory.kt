package com.example.chatbot.data

import android.content.Context
import com.example.chatbot.data.remote.NetworkModule
import com.example.chatbot.data.remote.RemoteChatRepository
import com.example.chatbot.data.session.AuthTokenStore

object ChatRepositoryFactory {
    fun create(context: Context): ChatRepository {
        val tokenStore = AuthTokenStore(context)
        val apiService = NetworkModule.createChatApiService(tokenStore)
        return RemoteChatRepository(apiService, tokenStore)
    }
}
