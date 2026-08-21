package com.example.support.ticket.domain;

import java.time.LocalDateTime;

public class TicketArticleLink {

    private Long id;
    private Long ticketId;
    private Long articleId;
    private Long linkedBy;
    private LocalDateTime createdAt;

    public TicketArticleLink() {
    }

    public TicketArticleLink(Long id, Long ticketId, Long articleId, Long linkedBy, LocalDateTime createdAt) {
        this.id = id;
        this.ticketId = ticketId;
        this.articleId = articleId;
        this.linkedBy = linkedBy;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Long getLinkedBy() {
        return linkedBy;
    }

    public void setLinkedBy(Long linkedBy) {
        this.linkedBy = linkedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
