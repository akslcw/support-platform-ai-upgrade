package com.example.support.ai.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ai.dto.knowledge.KnowledgeArticleDraftPreview;
import org.springframework.stereotype.Service;
import java.util.Map;

@Service
public class AiTaskQueryService {
    private final AiTaskMapper mapper; private final CurrentUserService userService;
    private final PermissionChecker permissionChecker; private final ObjectMapper objectMapper;
    public AiTaskQueryService(AiTaskMapper mapper, CurrentUserService userService, PermissionChecker permissionChecker, ObjectMapper objectMapper) {
        this.mapper = mapper; this.userService = userService; this.permissionChecker = permissionChecker; this.objectMapper = objectMapper;
    }
    public AiTaskResultResponse get(String taskId, Long userId) {
        AiTask task = mapper.find(taskId);
        if (task == null) throw new BusinessException(ErrorCode.NOT_FOUND, "AI 任务不存在");
        CurrentUser user = userService.loadCurrentUser(userId);
        if (!task.getRequestedByUserId().equals(user.getId())) permissionChecker.requirePermission(user, PermissionCodes.AUDIT_VIEW);
        if (AiTaskStatus.SUCCEEDED.name().equals(task.getStatus())) {
            try {
                Map<?, ?> data = objectMapper.readValue(task.getResultPayload(), Map.class);
                KnowledgeArticleDraftPreview preview = new KnowledgeArticleDraftPreview(((Number) data.get("sourceTicketId")).longValue(), (String) data.get("draftTitle"), (String) data.get("draftContent"), (java.util.List<String>) data.get("suggestedTags"), (java.util.List<String>) data.get("warnings"), (String) data.get("source"));
                return new AiTaskResultResponse(task.getId(), task.getTaskType(), task.getStatus(), preview, task.isSourceChanged(), null);
            } catch (Exception ex) { throw new BusinessException(ErrorCode.INTERNAL_ERROR, "任务结果格式损坏"); }
        }
        if (AiTaskStatus.FAILED.name().equals(task.getStatus())) return new AiTaskResultResponse(task.getId(), task.getTaskType(), task.getStatus(), null, task.isSourceChanged(), new AiTaskFailure(task.getFailureCode(), task.getFailureMessage()));
        return new AiTaskResultResponse(task.getId(), task.getTaskType(), task.getStatus(), null, null, null);
    }
}
