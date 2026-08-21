package com.example.support.ticket.dto;

public class CreateTicketCommentCommand {

    private String content;
    private Boolean internalNote;

    public CreateTicketCommentCommand() {
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Boolean getInternalNote() {
        return internalNote;
    }

    public void setInternalNote(Boolean internalNote) {
        this.internalNote = internalNote;
    }
}