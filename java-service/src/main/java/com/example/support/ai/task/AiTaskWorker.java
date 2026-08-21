package com.example.support.ai.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.support.ai.AiServiceException;
import com.example.support.ai.KnowledgeArticleDraftService;
import com.example.support.ai.dto.knowledge.KnowledgeArticleDraftPreview;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class AiTaskWorker {
    private static final Logger log = LoggerFactory.getLogger(AiTaskWorker.class);
    private final AiTaskMapper mapper; private final TicketService ticketService;
    private final KnowledgeArticleDraftService draftService; private final ObjectMapper objectMapper;

    public AiTaskWorker(AiTaskMapper mapper, TicketService ticketService,
                        KnowledgeArticleDraftService draftService, ObjectMapper objectMapper) {
        this.mapper = mapper; this.ticketService = ticketService;
        this.draftService = draftService; this.objectMapper = objectMapper;
    }

    @Async("aiTaskExecutor")
    public void execute(String taskId) {
        String executionTrace = UUID.randomUUID().toString();
        MDC.put("traceId", executionTrace);
        boolean sourceChanged = false;
        try {
            AiTask task = mapper.find(taskId);
            if (task == null || mapper.markRunning(taskId, executionTrace, LocalDateTime.now()) == 0) return;
            TicketVO ticket = ticketService.findById(task.getSourceTicketId());
            sourceChanged = !Objects.equals(task.getSourceTicketVersion(), ticket.getVersion())
                    || !Objects.equals(task.getSourceTicketUpdatedAt(), ticket.getUpdatedAt());
            if (ticket.getStatus() != TicketStatus.RESOLVED && ticket.getStatus() != TicketStatus.CLOSED) {
                mapper.markFailed(taskId, "TASK_SOURCE_NOT_ELIGIBLE", "工单状态已变化，当前不能生成知识库草稿", sourceChanged, LocalDateTime.now());
                return;
            }
            KnowledgeArticleDraftPreview draft = draftService.generate(task.getSourceTicketId(), task.getRequestedByUserId());
            String payload = objectMapper.writeValueAsString(Map.of("sourceTicketId", draft.sourceTicketId(),
                    "draftTitle", draft.draftTitle(), "draftContent", draft.draftContent(),
                    "suggestedTags", draft.suggestedTags(), "warnings", draft.warnings(), "source", draft.source()));
            if (payload.length() > 8000) {
                mapper.markFailed(taskId, "TASK_RESULT_TOO_LARGE", "生成结果过大，未保存完整内容", sourceChanged, LocalDateTime.now());
            } else mapper.markSucceeded(taskId, payload, sourceChanged, LocalDateTime.now());
        } catch (AiServiceException ex) {
            String code = ex.isTimeout() ? "AI_SERVICE_TIMEOUT" : "AI_SERVICE_UNAVAILABLE";
            mapper.markFailed(taskId, code, "文章草稿生成失败，请重新提交。", sourceChanged, LocalDateTime.now());
        } catch (Exception ex) {
            log.error("aiTaskFailed=true taskId={} traceId={} exceptionType={}", taskId, executionTrace, ex.getClass().getSimpleName());
            mapper.markFailed(taskId, "TASK_INTERNAL_ERROR", "文章草稿生成失败，请重新提交。", sourceChanged, LocalDateTime.now());
        } finally { MDC.remove("traceId"); }
    }
}
