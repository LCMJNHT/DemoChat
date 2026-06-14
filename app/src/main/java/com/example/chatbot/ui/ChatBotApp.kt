package com.example.chatbot.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.chatbot.data.FakeChatRepository
import com.example.chatbot.model.Conversation
import kotlinx.coroutines.launch

private sealed interface AppScreen {
    data object Login : AppScreen
    data object ChatList : AppScreen
    data class ChatDetail(val conversationId: String) : AppScreen
}

@Composable
fun ChatBotApp(repository: FakeChatRepository = remember { FakeChatRepository() }) {
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Login) }
    var conversations by remember { mutableStateOf<List<Conversation>>(emptyList()) }

    fun refreshConversations() {
        scope.launch {
            conversations = repository.getConversations()
        }
    }

    when (val currentScreen = screen) {
        AppScreen.Login -> LoginScreen(
            onLogin = { account, password, onError ->
                scope.launch {
                    val success = repository.login(account, password)
                    if (success) {
                        conversations = repository.getConversations()
                        screen = AppScreen.ChatList
                    } else {
                        onError("Please enter account and password")
                    }
                }
            }
        )

        AppScreen.ChatList -> ChatListScreen(
            conversations = conversations,
            onOpenConversation = { conversationId ->
                screen = AppScreen.ChatDetail(conversationId)
            },
            onCreateConversation = {
                scope.launch {
                    val conversation = repository.createConversation()
                    conversations = repository.getConversations()
                    screen = AppScreen.ChatDetail(conversation.id)
                }
            }
        )

        is AppScreen.ChatDetail -> {
            val conversation = conversations.firstOrNull { it.id == currentScreen.conversationId }
            if (conversation == null) {
                LaunchedEffect(currentScreen.conversationId) {
                    conversations = repository.getConversations()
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
                            repository.sendMessage(conversation.id, content)
                            conversations = repository.getConversations()
                        }
                    }
                )
            }
        }
    }
}

