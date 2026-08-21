package com.example.support.auth.domain;

import java.util.List;

public class CurrentUser {

    private Long id;
    private String username;
    private Boolean enabled;
    private List<String> permissions;

    public CurrentUser() {
    }

    public CurrentUser(Long id, String username, Boolean enabled, List<String> permissions) {
        this.id = id;
        this.username = username;
        this.enabled = enabled;
        this.permissions = permissions;
    }

    public boolean hasPermission(String permissionCode) {
        if (permissionCode == null || permissions == null) {
            return false;
        }

        return permissions.contains(permissionCode);
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public List<String> getPermissions() {
        return permissions;
    }
}