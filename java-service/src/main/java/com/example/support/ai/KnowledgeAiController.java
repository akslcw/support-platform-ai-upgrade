package com.example.support.ai;

import com.example.support.ai.dto.knowledge.KnowledgeAnswerApiRequest;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerApiResponse;
import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/knowledge/ai")
public class KnowledgeAiController {
    private final KnowledgeAiService service;

    public KnowledgeAiController(KnowledgeAiService service) { this.service = service; }

    @PostMapping("/answer")
    public ApiResponse<KnowledgeAnswerApiResponse> answer(
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @RequestBody KnowledgeAnswerApiRequest request) {
        return ApiResponse.success(service.answer(request, currentUserId));
    }
}
