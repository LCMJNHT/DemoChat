package com.example.chatbot.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.chatbot.data.ChatRepository
import com.example.chatbot.data.ChatRepositoryFactory
import com.example.chatbot.data.FakeChatRepository
import com.example.chatbot.model.Conversation
import kotlinx.coroutines.launch

private sealed interface AppScreen {
    data object Login : AppScreen
    data object ChatList : AppScreen
    data class ChatDetail(val conversationId: String) : AppScreen
}

@Composable
fun ChatBotApp(repository: ChatRepository? = null) {
    val context = LocalContext.current
    val activeRepository = repository ?: remember {
        ChatRepositoryFactory.create(context.applicationContext)
    }
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Login) }
    var conversations by remember { mutableStateOf<List<Conversation>>(emptyList()) }

    fun refreshConversations() {
        scope.launch {
            conversations = activeRepository.getConversations()
        }
    }

    fun upsertConversation(conversation: Conversation) {
        conversations = listOf(conversation) + conversations.filterNot { it.id == conversation.id }
    }

    when (val currentScreen = screen) {
        AppScreen.Login -> LoginScreen(
            onLogin = { account, password, onError ->
                scope.launch {
                    val success = activeRepository.login(account, password)
                    if (success) {
                        conversations = activeRepository.getConversations()
                        screen = AppScreen.ChatList
                    } else {
                        onError("Login failed. Check your account or server connection.")
                    }
                }
            }
        )

        AppScreen.ChatList -> ChatListScreen(
            conversations = conversations,
            onOpenConversation = { conversationId ->
                scope.launch {
                    activeRepository.getConversation(conversationId)?.let { upsertConversation(it) }
                    screen = AppScreen.ChatDetail(conversationId)
                }
            },
            onCreateConversation = {
                scope.launch {
                    val conversation = activeRepository.createConversation()
                    upsertConversation(conversation)
                    screen = AppScreen.ChatDetail(conversation.id)
                }
            }
        )

        is AppScreen.ChatDetail -> {
            val conversation = conversations.firstOrNull { it.id == currentScreen.conversationId }
            if (conversation == null) {
                LaunchedEffect(currentScreen.conversationId) {
                    conversations = activeRepository.getConversations()
                    screen = AppScreen.ChatList
                }
            } else {
                ChatDetailScreen(
                    conversation = conversation,
                    onBack = {
                        refreshConversations()
                        screen = AppScreen.ChatList
                    },
                    onSend = { content ->
                        scope.launch {
                            activeRepository.sendMessage(conversation.id, content)
                            conversations = activeRepository.getConversations()
                        }
                    }
                )
            }
        }
    }
}
