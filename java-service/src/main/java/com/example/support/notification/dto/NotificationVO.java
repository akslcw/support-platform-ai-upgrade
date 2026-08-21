package com.example.support.notification.dto;

import java.time.LocalDateTime;

public class NotificationVO {

    private Long id;
    private Long receiverId;
    private String type;
    private String title;
    private String content;
    private Long relatedTicketId;
    private LocalDateTime readAt;
    private LocalDateTime createdAt;

    public NotificationVO() {
    }

    public NotificationVO(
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

    public Long getReceiverId() {
        return receiverId;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public Long getRelatedTicketId() {
        return relatedTicketId;
    }

    public LocalDateTime getReadAt() {
        return readAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}