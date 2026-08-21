package com.example.support.statistics.service;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.statistics.dto.AssigneeOpenTicketCountVO;
import com.example.support.statistics.dto.HighPriorityPendingTicketVO;
import com.example.support.statistics.dto.KnowledgeArticleCountVO;
import com.example.support.statistics.dto.ThisWeekTicketCountVO;
import com.example.support.statistics.dto.TicketStatusCountVO;
import com.example.support.statistics.mapper.StatisticsMapper;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class StatisticsService {

    private final StatisticsMapper statisticsMapper;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;

    public StatisticsService(
            StatisticsMapper statisticsMapper,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker
    ) {
        this.statisticsMapper = statisticsMapper;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
    }

    public List<TicketStatusCountVO> countTicketsByStatus(
            Long currentUserId
    ) {
        requireAuditView(currentUserId);
        return statisticsMapper.countTicketsByStatus();
    }

    public List<AssigneeOpenTicketCountVO> countOpenTicketsByAssignee(
            Long currentUserId
    ) {
        requireAuditView(currentUserId);
        return statisticsMapper.countOpenTicketsByAssignee();
    }

    public ThisWeekTicketCountVO countTicketsCreatedThisWeek(
            Long currentUserId
    ) {
        requireAuditView(currentUserId);

        LocalDate today = LocalDate.now();

        LocalDateTime start = today
                .with(DayOfWeek.MONDAY)
                .atStartOfDay();

        LocalDateTime end = start.plusWeeks(1);

        long count = statisticsMapper.countTicketsCreatedBetween(
                start,
                end
        );

        return new ThisWeekTicketCountVO(start, end, count);
    }

    public List<KnowledgeArticleCountVO> countKnowledgeArticles(
            Long currentUserId
    ) {
        requireAuditView(currentUserId);
        return statisticsMapper.countKnowledgeArticlesByStatus();
    }

    public List<HighPriorityPendingTicketVO> findHighPriorityPendingTickets(
            Long currentUserId
    ) {
        requireAuditView(currentUserId);
        return statisticsMapper.findHighPriorityPendingTickets();
    }

    private void requireAuditView(Long currentUserId) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        permissionChecker.requirePermission(
                currentUser,
                PermissionCodes.AUDIT_VIEW
        );
    }
}