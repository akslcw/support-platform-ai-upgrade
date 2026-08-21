package com.example.support.common.web;

public class HealthVO {

    private String status;
    private String service;

    public HealthVO(String status, String service) {
        this.status = status;
        this.service = service;
    }

    public String getStatus() {
        return status;
    }

    public String getService() {
        return service;
    }
}
