package com.example.support.ticket.domain;

import java.time.LocalDateTime;

public class TicketStatusLog {

    private Long id;
    private Long ticketId;
    private TicketStatus fromStatus;
    private TicketStatus toStatus;
    private TicketAction action;
    private Long operatorId;
    private LocalDateTime createdAt;

    public TicketStatusLog() {
    }

    public TicketStatusLog(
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

    public void setId(Long id) {
        this.id = id;
    }

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public TicketStatus getFromStatus() {
        return fromStatus;
    }

    public void setFromStatus(TicketStatus fromStatus) {
        this.fromStatus = fromStatus;
    }

    public TicketStatus getToStatus() {
        return toStatus;
    }

    public void setToStatus(TicketStatus toStatus) {
        this.toStatus = toStatus;
    }

    public TicketAction getAction() {
        return action;
    }

    public void setAction(TicketAction action) {
        this.action = action;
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

    // 用 IDEA Generate 生成全部 Getter / Setter
}