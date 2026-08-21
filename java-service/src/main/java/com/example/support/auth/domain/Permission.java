package com.example.support.auth.domain;

import java.time.LocalDateTime;

public class Permission {
    private Long id;
    private String code;
    private String name;
    private LocalDateTime createdAt;

    public Permission() {
    }

    public Permission(Long id,
                      String code,
                      String name,
                      LocalDateTime createdAt) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
