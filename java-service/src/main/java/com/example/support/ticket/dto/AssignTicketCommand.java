package com.example.support.ticket.dto;

public class AssignTicketCommand {

    private Long assigneeId;
    private Integer version;

    public AssignTicketCommand() {
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
