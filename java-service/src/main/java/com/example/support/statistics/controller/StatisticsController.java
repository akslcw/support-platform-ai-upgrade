package com.example.support.statistics.controller;

import com.example.support.common.response.ApiResponse;
import com.example.support.statistics.dto.AssigneeOpenTicketCountVO;
import com.example.support.statistics.dto.HighPriorityPendingTicketVO;
import com.example.support.statistics.dto.KnowledgeArticleCountVO;
import com.example.support.statistics.dto.ThisWeekTicketCountVO;
import com.example.support.statistics.dto.TicketStatusCountVO;
import com.example.support.statistics.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    public StatisticsController(StatisticsService statisticsService) {
        this.statisticsService = statisticsService;
    }

    @GetMapping("/tickets/by-status")
    public ApiResponse<List<TicketStatusCountVO>> countTicketsByStatus(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                statisticsService.countTicketsByStatus(currentUserId)
        );
    }

    @GetMapping("/tickets/open-by-assignee")
    public ApiResponse<List<AssigneeOpenTicketCountVO>>
    countOpenTicketsByAssignee(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                statisticsService.countOpenTicketsByAssignee(currentUserId)
        );
    }

    @GetMapping("/tickets/created-this-week")
    public ApiResponse<ThisWeekTicketCountVO> countTicketsCreatedThisWeek(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                statisticsService.countTicketsCreatedThisWeek(currentUserId)
        );
    }

    @GetMapping("/knowledge/articles")
    public ApiResponse<List<KnowledgeArticleCountVO>>
    countKnowledgeArticles(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                statisticsService.countKnowledgeArticles(currentUserId)
        );
    }

    @GetMapping("/tickets/high-priority-pending")
    public ApiResponse<List<HighPriorityPendingTicketVO>>
    findHighPriorityPendingTickets(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                statisticsService.findHighPriorityPendingTickets(currentUserId)
        );
    }
}