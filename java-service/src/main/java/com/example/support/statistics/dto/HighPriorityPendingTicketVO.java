package com.example.support.statistics.dto;

import com.example.support.ticket.domain.TicketStatus;

import java.time.LocalDateTime;

public class HighPriorityPendingTicketVO {

    private Long id;
    private String ticketNo;
    private String title;
    private TicketStatus status;
    private String priority;
    private Long creatorId;
    private Long assigneeId;
    private LocalDateTime createdAt;

    public HighPriorityPendingTicketVO() {
    }

    public HighPriorityPendingTicketVO(
            Long id,
            String ticketNo,
            String title,
            TicketStatus status,
            String priority,
            Long creatorId,
            Long assigneeId,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.ticketNo = ticketNo;
        this.title = title;
        this.status = status;
        this.priority = priority;
        this.creatorId = creatorId;
        this.assigneeId = assigneeId;
        this.createdAt = createdAt;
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
}