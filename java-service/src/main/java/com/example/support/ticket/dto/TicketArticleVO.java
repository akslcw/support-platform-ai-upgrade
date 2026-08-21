package com.example.support.ticket.dto;

import com.example.support.knowledge.domain.KnowledgeArticleStatus;

import java.time.LocalDateTime;

public class TicketArticleVO {

    private Long articleId;
    private String title;
    private KnowledgeArticleStatus status;
    private Long categoryId;
    private Long linkedBy;
    private LocalDateTime linkedAt;

    public TicketArticleVO() {
    }

    public TicketArticleVO(Long articleId, String title, KnowledgeArticleStatus status, Long categoryId, Long linkedBy, LocalDateTime linkedAt) {
        this.articleId = articleId;
        this.title = title;
        this.status = status;
        this.categoryId = categoryId;
        this.linkedBy = linkedBy;
        this.linkedAt = linkedAt;
    }

    public Long getArticleId() {
        return articleId;
    }

    public String getTitle() {
        return title;
    }

    public KnowledgeArticleStatus getStatus() {
        return status;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Long getLinkedBy() {
        return linkedBy;
    }

    public LocalDateTime getLinkedAt() {
        return linkedAt;
    }
}