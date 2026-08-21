package com.example.support.ticket.dto;

import java.time.LocalDateTime;

public class TicketCommentVO {

    private Long id;
    private Long ticketId;
    private String content;
    private Boolean internalNote;
    private Long creatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TicketCommentVO() {
    }

    public TicketCommentVO(
            Long id,
            Long ticketId,
            String content,
            Boolean internalNote,
            Long creatorId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt
    ) {
        this.id = id;
        this.ticketId = ticketId;
        this.content = content;
        this.internalNote = internalNote;
        this.creatorId = creatorId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public String getContent() {
        return content;
    }

    public Boolean getInternalNote() {
        return internalNote;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}