package com.example.support.ticket.dto;

import java.time.LocalDateTime;

public class TicketRatingVO {
    private Long id;
    private Long ticketId;
    private Integer score;
    private String comment;
    private Long creatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public TicketRatingVO() {
    }

    public TicketRatingVO(Long id, Long ticketId,
                        Integer score, String comment, Long creatorId,
                        LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.score = score;
        this.comment = comment;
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

    public Integer getScore() {
        return score;
    }

    public String getComment() {
        return comment;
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
