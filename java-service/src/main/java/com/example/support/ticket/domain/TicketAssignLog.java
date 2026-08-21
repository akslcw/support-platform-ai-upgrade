package com.example.support.ticket.domain;

import java.time.LocalDateTime;

public class TicketAssignLog {

    private Long id;
    private Long ticketId;
    private Long oldAssigneeId;
    private Long newAssigneeId;
    private Long operatorId;
    private LocalDateTime createdAt;

    public TicketAssignLog() {
    }

    public TicketAssignLog(
            Long id,
            Long ticketId,
            Long oldAssigneeId,
            Long newAssigneeId,
            Long operatorId,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.ticketId = ticketId;
        this.oldAssigneeId = oldAssigneeId;
        this.newAssigneeId = newAssigneeId;
        this.operatorId = operatorId;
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

    public Long getOldAssigneeId() {
        return oldAssigneeId;
    }

    public void setOldAssigneeId(Long oldAssigneeId) {
        this.oldAssigneeId = oldAssigneeId;
    }

    public Long getNewAssigneeId() {
        return newAssigneeId;
    }

    public void setNewAssigneeId(Long newAssigneeId) {
        this.newAssigneeId = newAssigneeId;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(Long operatorId) {
        this.operatorId = operatorId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}