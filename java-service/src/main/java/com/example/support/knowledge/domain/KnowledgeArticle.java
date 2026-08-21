package com.example.support.knowledge.domain;

import java.time.LocalDateTime;

public class KnowledgeArticle {

    private Long id;
    private String title;
    private String content;
    private KnowledgeArticleStatus status;
    private Long categoryId;
    private Long creatorId;
    private Long publishedBy;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public KnowledgeArticle() {
    }

    public KnowledgeArticle(
            Long id, String title, String content,
            KnowledgeArticleStatus status, Long categoryId,
            Long creatorId, Long publishedBy, LocalDateTime publishedAt,
            LocalDateTime createdAt, LocalDateTime updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.status = status;
        this.categoryId = categoryId;
        this.creatorId = creatorId;
        this.publishedBy = publishedBy;
        this.publishedAt = publishedAt;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public KnowledgeArticleStatus getStatus() { return status; }
    public Long getCategoryId() { return categoryId; }
    public Long getCreatorId() { return creatorId; }
    public Long getPublishedBy() { return publishedBy; }
    public LocalDateTime getPublishedAt() { return publishedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void setId(Long id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public void setStatus(KnowledgeArticleStatus status) { this.status = status; }
    public void setPublishedBy(Long publishedBy) { this.publishedBy = publishedBy; }
    public void setPublishedAt(LocalDateTime publishedAt) { this.publishedAt = publishedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}