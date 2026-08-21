package com.example.support.user.dto;

public class UserVO {

    private Long id;
    private String username;
    private String displayName;
    private Boolean enabled;

    public UserVO() {
    }

    public UserVO(Long id, String username, String displayName, Boolean enabled) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Boolean getEnabled() {
        return enabled;
    }
}