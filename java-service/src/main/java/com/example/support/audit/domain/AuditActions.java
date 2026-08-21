package com.example.support.audit.domain;

public final class AuditActions {

    public static final String TICKET_CREATED = "TICKET_CREATED";
    public static final String TICKET_ASSIGNED = "TICKET_ASSIGNED";
    public static final String TICKET_STATUS_CHANGED = "TICKET_STATUS_CHANGED";
    public static final String TICKET_COMMENT_ADDED = "TICKET_COMMENT_ADDED";
    public static final String TICKET_ARTICLE_LINKED = "TICKET_ARTICLE_LINKED";
    public static final String TICKET_ARTICLE_UNLINKED = "TICKET_ARTICLE_UNLINKED";
    public static final String TICKET_RATING_CREATED = "TICKET_RATING_CREATED";
    public static final String USER_CREATED = "USER_CREATED";
    public static final String USER_UPDATED = "USER_UPDATED";
    public static final String USER_ENABLED = "USER_ENABLED";
    public static final String USER_DISABLED = "USER_DISABLED";
    public static final String USER_ROLE_ASSIGNED = "USER_ROLE_ASSIGNED";
    public static final String KNOWLEDGE_CATEGORY_CREATED = "KNOWLEDGE_CATEGORY_CREATED";
    public static final String KNOWLEDGE_CATEGORY_UPDATED = "KNOWLEDGE_CATEGORY_UPDATED";
    public static final String KNOWLEDGE_ARTICLE_CREATED = "KNOWLEDGE_ARTICLE_CREATED";
    public static final String KNOWLEDGE_ARTICLE_UPDATED = "KNOWLEDGE_ARTICLE_UPDATED";
    public static final String KNOWLEDGE_ARTICLE_PUBLISHED = "KNOWLEDGE_ARTICLE_PUBLISHED";
    public static final String KNOWLEDGE_ARTICLE_OFFLINED = "KNOWLEDGE_ARTICLE_OFFLINED";
    public static final String TRANSACTION_DEMO = "TRANSACTION_DEMO";

    private AuditActions() {
    }
}
