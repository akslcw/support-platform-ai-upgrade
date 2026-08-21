package com.example.support.ticket.controller;

import com.example.support.common.pagination.PageResult;
import com.example.support.common.response.ApiResponse;
import com.example.support.ticket.dto.*;
import com.example.support.ticket.service.TicketService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ApiResponse<TicketVO> create(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,

            @RequestBody CreateTicketCommand command
    ) {
        return ApiResponse.success(
                ticketService.createTicket(currentUserId, command)
        );
    }

    @GetMapping
    public ApiResponse<PageResult<TicketVO>> findAll(TicketQuery query) {
        return ApiResponse.success(
                ticketService.searchTickets(query)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<TicketVO> findById(@PathVariable Long id) {
        return ApiResponse.success(ticketService.findById(id));
    }

    @GetMapping("/{id}/status-logs")
    public ApiResponse<List<TicketStatusLogVO>> findStatusLogs(
            @PathVariable Long id
    ) {
        return ApiResponse.success(ticketService.findStatusLogs(id));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<TicketVO> submit(
            @PathVariable Long id,
            @RequestParam Integer version,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.submit(id, currentUserId, version)
        );
    }

    @PostMapping("/{id}/assign")
    public ApiResponse<TicketVO> assign(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,

            @RequestBody AssignTicketCommand command
    ) {
        return ApiResponse.success(
                ticketService.assign(id, currentUserId, command)
        );
    }

    @PostMapping("/{id}/start-processing")
    public ApiResponse<TicketVO> startProcessing(
            @PathVariable Long id,
            @RequestParam Integer version,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.startProcessing(id, currentUserId, version)
        );
    }

    @PostMapping("/{id}/wait-user")
    public ApiResponse<TicketVO> waitUser(
            @PathVariable Long id,
            @RequestParam Integer version,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.waitUser(id, currentUserId, version)
        );
    }

    @PostMapping("/{id}/resolve")
    public ApiResponse<TicketVO> resolve(
            @PathVariable Long id,
            @RequestParam Integer version,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.resolve(id, currentUserId, version)
        );
    }

    @PostMapping("/{id}/close")
    public ApiResponse<TicketVO> close(
            @PathVariable Long id,
            @RequestParam Integer version,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.close(id, currentUserId, version)
        );
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<TicketVO> cancel(
            @PathVariable Long id,
            @RequestParam Integer version,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.cancel(id, currentUserId, version)
        );
    }

    @GetMapping("/{id}/assign-logs")
    public ApiResponse<List<TicketAssignLogVO>> findAssignLogs(
            @PathVariable Long id
    ) {
        return ApiResponse.success(ticketService.findAssignLogs(id));
    }

    @PostMapping("/{ticketId}/articles")
    public ApiResponse<TicketArticleVO> linkArticle(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody LinkKnowledgeArticleCommand command
    ) {
        return ApiResponse.success(
                ticketService.linkArticle(
                        ticketId,
                        currentUserId,
                        command
                )
        );
    }

    @DeleteMapping("/{ticketId}/articles/{articleId}")
    public ApiResponse<Void> unlinkArticle(
            @PathVariable Long ticketId,
            @PathVariable Long articleId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        ticketService.unlinkArticle(
                ticketId,
                articleId,
                currentUserId
        );

        return ApiResponse.success();
    }

    @GetMapping("/{ticketId}/articles")
    public ApiResponse<List<TicketArticleVO>> findLinkedArticles(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketService.findLinkedArticles(
                        ticketId,
                        currentUserId
                )
        );
    }
}
