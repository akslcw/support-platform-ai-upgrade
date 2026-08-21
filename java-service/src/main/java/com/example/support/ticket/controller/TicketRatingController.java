package com.example.support.ticket.controller;

import com.example.support.common.pagination.PageResult;
import com.example.support.common.response.ApiResponse;
import com.example.support.ticket.dto.CreateTicketRatingCommand;
import com.example.support.ticket.dto.TicketRatingQuery;
import com.example.support.ticket.dto.TicketRatingStatisticsVO;
import com.example.support.ticket.dto.TicketRatingVO;
import com.example.support.ticket.service.TicketRatingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketRatingController {

    private final TicketRatingService ticketRatingService;

    public TicketRatingController(TicketRatingService ticketRatingService) {
        this.ticketRatingService = ticketRatingService;
    }

    @PostMapping("/api/tickets/{ticketId}/rating")
    public ApiResponse<TicketRatingVO> create(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody CreateTicketRatingCommand command
    ) {
        return ApiResponse.success(
                ticketRatingService.create(ticketId, currentUserId, command)
        );
    }

    @GetMapping("/api/tickets/{ticketId}/rating")
    public ApiResponse<TicketRatingVO> findByTicketId(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketRatingService.findByTicketId(ticketId, currentUserId)
        );
    }

    @GetMapping("/api/ticket-ratings")
    public ApiResponse<PageResult<TicketRatingVO>> search(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            TicketRatingQuery query
    ) {
        return ApiResponse.success(
                ticketRatingService.search(currentUserId, query)
        );
    }

    @GetMapping("/api/ticket-ratings/statistics")
    public ApiResponse<TicketRatingStatisticsVO> statistics(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(ticketRatingService.statistics(currentUserId));
    }
}
