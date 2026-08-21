package com.example.support.ai;

import com.example.support.ai.dto.TicketClassificationSuggestionResponse;
import com.example.support.ai.dto.TicketSummarySuggestionResponse;
import com.example.support.ai.dto.ReplySuggestionRequest;
import com.example.support.ai.dto.TicketReplySuggestionResponse;
import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/tickets")
public class TicketAiController {
    private final TicketAiService ticketAiService;

    public TicketAiController(TicketAiService ticketAiService) {
        this.ticketAiService = ticketAiService;
    }

    @PostMapping("/{ticketId}/ai/classification-suggestion")
    public ApiResponse<TicketClassificationSuggestionResponse> suggestClassification(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId
    ) {
        if (ticketId == null || ticketId <= 0) {
            throw new IllegalArgumentException("ticketId 必须为正整数");
        }
        return ApiResponse.success(ticketAiService.suggestClassification(ticketId, currentUserId));
    }

    @PostMapping("/{ticketId}/ai/summary")
    public ApiResponse<TicketSummarySuggestionResponse> summarize(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId
    ) {
        if (ticketId == null || ticketId <= 0) throw new IllegalArgumentException("ticketId 必须为正整数");
        return ApiResponse.success(ticketAiService.summarize(ticketId, currentUserId));
    }

    @PostMapping("/{ticketId}/ai/reply-suggestion")
    public ResponseEntity<ApiResponse<?>> suggestReply(@PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @RequestBody(required = false) ReplySuggestionRequest request) {
        if (ticketId == null || ticketId <= 0) throw new IllegalArgumentException("ticketId 必须为正整数");
        if (request != null && request.tone() != null && !request.tone().isBlank()
                && !request.tone().equalsIgnoreCase("PROFESSIONAL") && !request.tone().equalsIgnoreCase("FRIENDLY")) {
            return ResponseEntity.unprocessableEntity().body(ApiResponse.failure("INVALID_TONE", "tone 只能是 PROFESSIONAL 或 FRIENDLY"));
        }
        return ResponseEntity.ok(ApiResponse.success(ticketAiService.suggestReply(ticketId, request, currentUserId)));
    }
}
