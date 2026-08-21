package com.example.support.ticket.dto;

import com.example.support.ticket.domain.TicketStatus;

import java.time.LocalDateTime;

public class TicketVO {

    private Long id;
    private String ticketNo;
    private String title;
    private String description;
    private TicketStatus status;
    private String priority;
    private Long creatorId;
    private Long assigneeId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer version;

    public TicketVO() {
    }

    public TicketVO(
            Long id,
            String ticketNo,
            String title,
            String description,
            TicketStatus status,
            String priority,
            Long creatorId,
            Long assigneeId,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            Integer version
    ) {
        this.id = id;
        this.ticketNo = ticketNo;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.creatorId = creatorId;
        this.assigneeId = assigneeId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public Long getId() {
        return id;
    }

    public String getTicketNo() {
        return ticketNo;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public Long getCreatorId() {
        return creatorId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Integer getVersion() {
        return version;
    }
}
