package com.example.support.notification.domain;

import java.time.LocalDateTime;

public class Notification {

    private Long id;
    private Long receiverId;
    private String type;
    private String title;
    private String content;
    private Long relatedTicketId;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;

    public Notification() {
    }

    public Notification(
            Long id,
            Long receiverId,
            String type,
            String title,
            String content,
            Long relatedTicketId,
            LocalDateTime readAt,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.receiverId = receiverId;
        this.type = type;
        this.title = title;
        this.content = content;
        this.relatedTicketId = relatedTicketId;
        this.readAt = readAt;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getRelatedTicketId() {
        return relatedTicketId;
    }

    public void setRelatedTicketId(Long relatedTicketId) {
        this.relatedTicketId = relatedTicketId;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public void setReadAt(LocalDateTime readAt) {
        this.readAt = readAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}