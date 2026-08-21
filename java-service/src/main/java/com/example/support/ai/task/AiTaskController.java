package com.example.support.ai.task;

import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai/tasks")
public class AiTaskController {
    private final AiTaskQueryService service;
    public AiTaskController(AiTaskQueryService service) { this.service = service; }
    @GetMapping("/{taskId}")
    public ApiResponse<AiTaskResultResponse> get(@PathVariable String taskId, @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        return ApiResponse.success(service.get(taskId, userId));
    }
}
