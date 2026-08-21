package com.example.support.ticket.controller;

import com.example.support.common.response.ApiResponse;
import com.example.support.ticket.dto.CreateTicketCommentCommand;
import com.example.support.ticket.dto.TicketCommentVO;
import com.example.support.ticket.service.TicketCommentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/comments")
public class TicketCommentController {

    private final TicketCommentService ticketCommentService;

    public TicketCommentController(TicketCommentService ticketCommentService) {
        this.ticketCommentService = ticketCommentService;
    }

    @PostMapping
    public ApiResponse<TicketCommentVO> addComment(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody CreateTicketCommentCommand command
    ) {
        return ApiResponse.success(
                ticketCommentService.addComment(
                        ticketId,
                        currentUserId,
                        command
                )
        );
    }

    @GetMapping
    public ApiResponse<List<TicketCommentVO>> findComments(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                ticketCommentService.findComments(ticketId, currentUserId)
        );
    }
}