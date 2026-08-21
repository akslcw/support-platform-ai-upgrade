package com.example.support.notification.service;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.notification.domain.Notification;
import com.example.support.notification.dto.NotificationVO;
import com.example.support.notification.mapper.NotificationMapper;
import com.example.support.ticket.domain.Ticket;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private static final String TICKET_ASSIGNED = "TICKET_ASSIGNED";

    private final NotificationMapper notificationMapper;
    private final CurrentUserService currentUserService;

    public NotificationService(
            NotificationMapper notificationMapper,
            CurrentUserService currentUserService
    ) {
        this.notificationMapper = notificationMapper;
        this.currentUserService = currentUserService;
    }

    public void createTicketAssignedNotification(
            Long receiverId,
            Ticket ticket
    ) {
        Notification notification = new Notification(
                null,
                receiverId,
                TICKET_ASSIGNED,
                "你有一张新的待处理工单",
                "工单 " + ticket.getTicketNo()
                        + " 已指派给你：" + ticket.getTitle(),
                ticket.getId(),
                null,
                LocalDateTime.now()
        );

        notificationMapper.insert(notification);
    }

    public List<NotificationVO> findMyNotifications(Long currentUserId) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        return notificationMapper.findByReceiverId(currentUser.getId());
    }
}