package com.example.support.notification.controller;

import com.example.support.common.response.ApiResponse;
import com.example.support.notification.dto.NotificationVO;
import com.example.support.notification.service.NotificationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/me")
    public ApiResponse<List<NotificationVO>> findMyNotifications(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                notificationService.findMyNotifications(currentUserId)
        );
    }
}