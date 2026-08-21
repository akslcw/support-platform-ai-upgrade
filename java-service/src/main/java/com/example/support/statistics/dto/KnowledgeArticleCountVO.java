package com.example.support.statistics.dto;

public class KnowledgeArticleCountVO {

    private String status;
    private Long count;

    public KnowledgeArticleCountVO() {
    }

    public KnowledgeArticleCountVO(String status, Long count) {
        this.status = status;
        this.count = count;
    }

    public String getStatus() {
        return status;
    }

    public Long getCount() {
        return count;
    }
}