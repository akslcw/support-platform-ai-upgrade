package com.example.support.ticket.dto;

import java.time.LocalDateTime;

public class TicketAssignLogVO {

    private Long id;
    private Long ticketId;
    private Long oldAssigneeId;
    private Long newAssigneeId;
    private Long operatorId;
    private LocalDateTime createdAt;

    public TicketAssignLogVO() {
    }

    public Long getId() {
        return id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public Long getOldAssigneeId() {
        return oldAssigneeId;
    }

    public Long getNewAssigneeId() {
        return newAssigneeId;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}