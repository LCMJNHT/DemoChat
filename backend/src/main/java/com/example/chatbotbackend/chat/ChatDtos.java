package com.example.chatbotbackend.chat;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public final class ChatDtos {
    private ChatDtos() {
    }

    public record ConversationResponse(
        String id,
        String title,
        String lastMessage,
        String updatedAt,
        boolean isPinned,
        int unreadCount,
        List<MessageResponse> messages
    ) {
    }

    public record MessageResponse(
        String id,
        String conversationId,
        String role,
        String content,
        String status,
        String createdAt
    ) {
    }

    public record SendMessageRequest(@NotBlank String content) {
    }

    public record UpdateConversationRequest(String title) {
    }
}
