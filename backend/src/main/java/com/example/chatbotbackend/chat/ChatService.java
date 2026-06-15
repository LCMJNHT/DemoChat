package com.example.chatbotbackend.chat;

import com.example.chatbotbackend.chat.ChatDtos.ConversationResponse;
import com.example.chatbotbackend.chat.ChatDtos.MessageResponse;
import com.example.chatbotbackend.llm.LlmClient;
import com.example.chatbotbackend.llm.LlmMessage;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME
        .withZone(ZoneId.of("UTC"));

    private final ConversationRepository conversations;
    private final MessageRepository messages;
    private final LlmClient llmClient;

    public ChatService(ConversationRepository conversations, MessageRepository messages, LlmClient llmClient) {
        this.conversations = conversations;
        this.messages = messages;
        this.llmClient = llmClient;
    }

    public List<ConversationResponse> listConversations(UUID userId) {
        return conversations.findByUserIdAndDeletedAtIsNullOrderByUpdatedAtDesc(userId).stream()
            .map(conversation -> toConversationResponse(conversation, List.of()))
            .toList();
    }

    @Transactional
    public ConversationResponse createConversation(UUID userId) {
        ConversationEntity conversation = conversations.save(new ConversationEntity(userId));
        return toConversationResponse(conversation, List.of());
    }

    public ConversationResponse getConversation(UUID userId, UUID conversationId) {
        ConversationEntity conversation = getOwnedConversation(userId, conversationId);
        return toConversationResponse(conversation, messages.findByConversationIdOrderByCreatedAtAsc(conversationId));
    }

    @Transactional
    public ConversationResponse sendMessage(UUID userId, UUID conversationId, String content) {
        ConversationEntity conversation = getOwnedConversation(userId, conversationId);
        MessageEntity userMessage = messages.save(
            new MessageEntity(conversationId, ChatRole.USER, content, MessageStatus.SENT)
        );

        List<MessageEntity> history = messages.findByConversationIdOrderByCreatedAtAsc(conversationId);
        String assistantContent;
        MessageStatus assistantStatus = MessageStatus.SENT;
        try {
            assistantContent = llmClient.chat(history.stream().map(this::toLlmMessage).toList());
        } catch (RuntimeException ex) {
            assistantContent = "AI service is temporarily unavailable. Please retry later.";
            assistantStatus = MessageStatus.FAILED;
        }

        MessageEntity assistantMessage = messages.save(
            new MessageEntity(conversationId, ChatRole.ASSISTANT, assistantContent, assistantStatus)
        );
        conversation.updateAfterAssistantReply(userMessage.getContent(), assistantMessage.getContent());
        conversations.save(conversation);

        return toConversationResponse(conversation, messages.findByConversationIdOrderByCreatedAtAsc(conversationId));
    }

    @Transactional
    public ConversationResponse renameConversation(UUID userId, UUID conversationId, String title) {
        ConversationEntity conversation = getOwnedConversation(userId, conversationId);
        if (title != null && !title.isBlank()) {
            conversation.rename(title);
        }
        return toConversationResponse(conversation, messages.findByConversationIdOrderByCreatedAtAsc(conversationId));
    }

    @Transactional
    public void deleteConversation(UUID userId, UUID conversationId) {
        ConversationEntity conversation = getOwnedConversation(userId, conversationId);
        conversation.markDeleted();
    }

    private ConversationEntity getOwnedConversation(UUID userId, UUID conversationId) {
        return conversations.findByIdAndUserIdAndDeletedAtIsNull(conversationId, userId)
            .orElseThrow(() -> new IllegalArgumentException("Conversation not found"));
    }

    private ConversationResponse toConversationResponse(ConversationEntity conversation, List<MessageEntity> messageList) {
        return new ConversationResponse(
            conversation.getId().toString(),
            conversation.getTitle(),
            conversation.getLastMessage(),
            FORMATTER.format(conversation.getUpdatedAt()),
            conversation.isPinned(),
            0,
            messageList.stream().map(this::toMessageResponse).toList()
        );
    }

    private MessageResponse toMessageResponse(MessageEntity message) {
        return new MessageResponse(
            message.getId().toString(),
            message.getConversationId().toString(),
            message.getRole() == ChatRole.USER ? "User" : "Assistant",
            message.getContent(),
            switch (message.getStatus()) {
                case SENDING -> "Sending";
                case FAILED -> "Failed";
                case SENT -> "Sent";
            },
            FORMATTER.format(message.getCreatedAt())
        );
    }

    private LlmMessage toLlmMessage(MessageEntity message) {
        return new LlmMessage(
            message.getRole() == ChatRole.USER ? "user" : "assistant",
            message.getContent()
        );
    }
}
