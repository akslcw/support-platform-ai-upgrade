package com.example.support.statistics.dto;

public class AssigneeOpenTicketCountVO {

    private Long assigneeId;
    private String assigneeName;
    private Long count;

    public AssigneeOpenTicketCountVO() {
    }

    public AssigneeOpenTicketCountVO(
            Long assigneeId,
            String assigneeName,
            Long count
    ) {
        this.assigneeId = assigneeId;
        this.assigneeName = assigneeName;
        this.count = count;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public String getAssigneeName() {
        return assigneeName;
    }

    public Long getCount() {
        return count;
    }
}