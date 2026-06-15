package com.example.chatbotbackend.chat;

import com.example.chatbotbackend.chat.ChatDtos.ConversationResponse;
import com.example.chatbotbackend.chat.ChatDtos.SendMessageRequest;
import com.example.chatbotbackend.chat.ChatDtos.UpdateConversationRequest;
import com.example.chatbotbackend.common.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    private final ChatService chatService;

    public ConversationController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public List<ConversationResponse> list(@CurrentUser UUID userId) {
        return chatService.listConversations(userId);
    }

    @PostMapping
    public ConversationResponse create(@CurrentUser UUID userId) {
        return chatService.createConversation(userId);
    }

    @GetMapping("/{conversationId}")
    public ConversationResponse get(@CurrentUser UUID userId, @PathVariable UUID conversationId) {
        return chatService.getConversation(userId, conversationId);
    }

    @PostMapping("/{conversationId}/messages")
    public ConversationResponse sendMessage(
        @CurrentUser UUID userId,
        @PathVariable UUID conversationId,
        @Valid @RequestBody SendMessageRequest request
    ) {
        return chatService.sendMessage(userId, conversationId, request.content());
    }

    @PatchMapping("/{conversationId}")
    public ConversationResponse update(
        @CurrentUser UUID userId,
        @PathVariable UUID conversationId,
        @RequestBody UpdateConversationRequest request
    ) {
        return chatService.renameConversation(userId, conversationId, request.title());
    }

    @DeleteMapping("/{conversationId}")
    public void delete(@CurrentUser UUID userId, @PathVariable UUID conversationId) {
        chatService.deleteConversation(userId, conversationId);
    }
}
