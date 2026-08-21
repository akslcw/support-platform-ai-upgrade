package com.example.support.statistics.dto;

public class TicketStatusCountVO {

    private String status;
    private Long count;

    public TicketStatusCountVO() {
    }

    public TicketStatusCountVO(String status, Long count) {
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