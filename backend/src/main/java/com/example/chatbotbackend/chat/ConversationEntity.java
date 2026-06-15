package com.example.chatbotbackend.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "conversations")
public class ConversationEntity {
    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String title;

    @Column(name = "last_message", nullable = false)
    private String lastMessage;

    @Column(name = "is_pinned", nullable = false)
    private boolean pinned;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected ConversationEntity() {
    }

    public ConversationEntity(UUID userId) {
        Instant now = Instant.now();
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.title = "New chat";
        this.lastMessage = "Start a new conversation";
        this.pinned = false;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public boolean isPinned() {
        return pinned;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void markDeleted() {
        this.deletedAt = Instant.now();
    }

    public void rename(String title) {
        this.title = title;
        this.updatedAt = Instant.now();
    }

    public void updateAfterAssistantReply(String userContent, String assistantContent) {
        if ("New chat".equals(title)) {
            this.title = userContent.length() > 22 ? userContent.substring(0, 22) : userContent;
        }
        this.lastMessage = assistantContent;
        this.updatedAt = Instant.now();
    }
}
