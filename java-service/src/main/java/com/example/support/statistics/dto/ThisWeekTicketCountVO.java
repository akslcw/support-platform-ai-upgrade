package com.example.support.statistics.dto;

import java.time.LocalDateTime;

public class ThisWeekTicketCountVO {

    private LocalDateTime start;
    private LocalDateTime end;
    private Long count;

    public ThisWeekTicketCountVO() {
    }

    public ThisWeekTicketCountVO(
            LocalDateTime start,
            LocalDateTime end,
            Long count
    ) {
        this.start = start;
        this.end = end;
        this.count = count;
    }

    public LocalDateTime getStart() {
        return start;
    }

    public LocalDateTime getEnd() {
        return end;
    }

    public Long getCount() {
        return count;
    }
}