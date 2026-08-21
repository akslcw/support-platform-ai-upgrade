package com.example.support.ticket.dto;

import com.example.support.ticket.domain.TicketAction;
import com.example.support.ticket.domain.TicketStatus;

import java.time.LocalDateTime;

public class TicketStatusLogVO {

    private Long id;
    private Long ticketId;
    private TicketStatus fromStatus;
    private TicketStatus toStatus;
    private TicketAction action;
    private Long operatorId;
    private LocalDateTime createdAt;

    public TicketStatusLogVO() {
    }

    public TicketStatusLogVO(
            Long id,
            Long ticketId,
            TicketStatus fromStatus,
            TicketStatus toStatus,
            TicketAction action,
            Long operatorId,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.ticketId = ticketId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.action = action;
        this.operatorId = operatorId;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public TicketStatus getFromStatus() {
        return fromStatus;
    }

    public TicketStatus getToStatus() {
        return toStatus;
    }

    public TicketAction getAction() {
        return action;
    }

    public Long getOperatorId() {
        return operatorId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}