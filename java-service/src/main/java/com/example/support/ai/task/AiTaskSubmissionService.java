package com.example.support.ai.task;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketService;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.RejectedExecutionException;

@Service
public class AiTaskSubmissionService {
    private final TicketService ticketService;
    private final CurrentUserService userService;
    private final PermissionChecker permissionChecker;
    private final AiTaskMapper mapper;
    private final AiTaskWorker worker;

    public AiTaskSubmissionService(TicketService ticketService, CurrentUserService userService,
                                   PermissionChecker permissionChecker, AiTaskMapper mapper,
                                   AiTaskWorker worker) {
        this.ticketService = ticketService; this.userService = userService;
        this.permissionChecker = permissionChecker; this.mapper = mapper; this.worker = worker;
    }

    public AiTaskSubmissionResponse submitKnowledgeArticleDraft(Long ticketId, Long userId) {
        CurrentUser user = userService.loadCurrentUser(userId);
        permissionChecker.requirePermission(user, PermissionCodes.TICKET_HANDLE);
        TicketVO ticket = ticketService.findById(ticketId);
        if (ticket.getStatus() != TicketStatus.RESOLVED && ticket.getStatus() != TicketStatus.CLOSED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "只有已解决或已关闭的工单可以生成知识库草稿");
        }
        String id = UUID.randomUUID().toString();
        AiTask task = new AiTask(id, AiTaskType.KNOWLEDGE_ARTICLE_DRAFT.name(), AiTaskStatus.PENDING.name(),
                ticketId, ticket.getUpdatedAt(), ticket.getVersion(), userId,
                traceId(), LocalDateTime.now());
        mapper.insert(task);
        try {
            worker.execute(id);
        } catch (RejectedExecutionException ex) {
            mapper.markFailed(id, "TASK_QUEUE_FULL", "异步任务队列繁忙，请稍后重新提交", false, LocalDateTime.now());
            throw new TaskQueueFullException();
        }
        return new AiTaskSubmissionResponse(id, task.getTaskType(), task.getStatus());
    }

    private String traceId() {
        String trace = MDC.get("traceId");
        return trace == null || trace.isBlank() ? UUID.randomUUID().toString() : trace;
    }
}
