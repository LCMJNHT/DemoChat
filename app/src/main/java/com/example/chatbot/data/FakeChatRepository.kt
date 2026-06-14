package com.example.chatbot.data

import com.example.chatbot.model.ChatMessage
import com.example.chatbot.model.Conversation
import com.example.chatbot.model.MessageRole

class FakeChatRepository : ChatRepository {
    private val conversations = mutableListOf(
        Conversation(
            id = "conversation-001",
            title = "Product planning",
            lastMessage = "Thanks! Can you help me outline...",
            updatedAt = "9:28 AM",
            isPinned = true,
            unreadCount = 1,
            messages = listOf(
                ChatMessage(
                    id = "message-001",
                    conversationId = "conversation-001",
                    role = MessageRole.Assistant,
                    content = "Hi! I'm your AI assistant. How can I help you with product planning today?",
                    createdAt = "9:24 AM"
                ),
                ChatMessage(
                    id = "message-002",
                    conversationId = "conversation-001",
                    role = MessageRole.User,
                    content = "Can you help me outline the key steps for launching a new SaaS product?",
                    createdAt = "9:25 AM"
                ),
                ChatMessage(
                    id = "message-003",
                    conversationId = "conversation-001",
                    role = MessageRole.Assistant,
                    content = "Absolutely. Start with target users, core value, MVP scope, launch channels, and feedback loops.",
                    createdAt = "9:25 AM"
                )
            )
        ),
        Conversation(
            id = "conversation-002",
            title = "Ideas brainstorm",
            lastMessage = "Here are some creative ideas...",
            updatedAt = "Yesterday",
            messages = listOf(
                ChatMessage(
                    id = "message-004",
                    conversationId = "conversation-002",
                    role = MessageRole.User,
                    content = "Help me brainstorm ideas for a simple AI app.",
                    createdAt = "Yesterday"
                ),
                ChatMessage(
                    id = "message-005",
                    conversationId = "conversation-002",
                    role = MessageRole.Assistant,
                    content = "You can build a study helper, meeting summarizer, writing assistant, or daily planning bot.",
                    createdAt = "Yesterday"
                )
            )
        ),
        Conversation(
            id = "conversation-003",
            title = "Market research",
            lastMessage = "What are the latest trends in...",
            updatedAt = "Yesterday",
            messages = emptyList()
        ),
        Conversation(
            id = "conversation-004",
            title = "Team meeting notes",
            lastMessage = "Summary of our meeting...",
            updatedAt = "Mon",
            messages = emptyList()
        )
    )

    override suspend fun login(account: String, password: String): Boolean {
        return account.isNotBlank() && password.isNotBlank()
    }

    override suspend fun getConversations(): List<Conversation> {
        return conversations.toList()
    }

    override suspend fun getConversation(conversationId: String): Conversation? {
        return conversations.firstOrNull { it.id == conversationId }
    }

    override suspend fun createConversation(): Conversation {
        val conversation = Conversation(
            id = "conversation-${System.currentTimeMillis()}",
            title = "New chat",
            lastMessage = "Start a new conversation",
            updatedAt = "Just now"
        )
        conversations.add(0, conversation)
        return conversation
    }

    override suspend fun sendMessage(conversationId: String, content: String): Conversation? {
        val index = conversations.indexOfFirst { it.id == conversationId }
        if (index == -1) return null

        val old = conversations[index]
        val userMessage = ChatMessage(
            id = "message-${System.currentTimeMillis()}",
            conversationId = conversationId,
            role = MessageRole.User,
            content = content,
            createdAt = "Now"
        )
        val assistantMessage = ChatMessage(
            id = "message-${System.currentTimeMillis()}-assistant",
            conversationId = conversationId,
            role = MessageRole.Assistant,
            content = "I received your message. This is a simulated AI reply. Later this can be replaced by a real backend API.",
            createdAt = "Now"
        )

        val updated = old.copy(
            title = if (old.title == "New chat") content.take(22) else old.title,
            lastMessage = assistantMessage.content,
            updatedAt = "Just now",
            unreadCount = 0,
            messages = old.messages + userMessage + assistantMessage
        )

        conversations.removeAt(index)
        conversations.add(0, updated)
        return updated
    }
}