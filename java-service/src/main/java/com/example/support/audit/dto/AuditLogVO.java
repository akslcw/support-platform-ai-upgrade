package com.example.support.audit.dto;

import java.time.LocalDateTime;

public class AuditLogVO {

    private final Long id;
    private final Long operatorId;
    private final String action;
    private final String targetType;
    private final Long targetId;
    private final String detail;
    private final LocalDateTime createdAt;

    public AuditLogVO(
            Long id,
            Long operatorId,
            String action,
            String targetType,
            Long targetId,
            String detail,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.operatorId = operatorId;
        this.action = action;
        this.targetType = targetType;
        this.targetId = targetId;
        this.detail = detail;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public Long getOperatorId() { return operatorId; }
    public String getAction() { return action; }
    public String getTargetType() { return targetType; }
    public Long getTargetId() { return targetId; }
    public String getDetail() { return detail; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
