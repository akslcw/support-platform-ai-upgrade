package com.example.support.ai;

import com.example.support.ai.task.AiTaskSubmissionResponse;
import com.example.support.ai.task.AiTaskSubmissionService;
import com.example.support.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class KnowledgeArticleDraftController {
    private final AiTaskSubmissionService service;

    public KnowledgeArticleDraftController(AiTaskSubmissionService service) { this.service = service; }

    @PostMapping({"/{ticketId}/ai/knowledge-article-draft-tasks", "/{ticketId}/ai/knowledge-article-draft"})
    public ResponseEntity<ApiResponse<AiTaskSubmissionResponse>> generate(
            @PathVariable Long ticketId,
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId) {
        if (ticketId == null || ticketId <= 0) throw new IllegalArgumentException("ticketId 必须为正整数");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(ApiResponse.success(service.submitKnowledgeArticleDraft(ticketId, currentUserId)));
    }
}
