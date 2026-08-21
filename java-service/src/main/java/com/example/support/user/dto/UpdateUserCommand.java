package com.example.support.user.dto;

public class UpdateUserCommand {

    private String displayName;
    private Boolean enabled;

    public UpdateUserCommand() {
    }

    public UpdateUserCommand(String displayName, Boolean enabled) {
        this.displayName = displayName;
        this.enabled = enabled;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}