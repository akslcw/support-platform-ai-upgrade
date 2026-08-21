package com.example.support.ai.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.support.ai.AiServiceException;
import com.example.support.ai.KnowledgeArticleDraftService;
import com.example.support.ai.dto.knowledge.KnowledgeArticleDraftPreview;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketService;
import org.junit.jupiter.api.*;
import org.mockito.*;
import java.time.LocalDateTime;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AiTaskWorkerTest {
    @Mock AiTaskMapper mapper; @Mock TicketService tickets; @Mock KnowledgeArticleDraftService drafts;
    AiTaskWorker worker;
    final LocalDateTime updated = LocalDateTime.of(2026, 8, 21, 10, 0);
    final AiTask task = new AiTask("task-1", "KNOWLEDGE_ARTICLE_DRAFT", "PENDING", 3L, updated, 2, 2L, "parent", LocalDateTime.now());
    final TicketVO ticket = new TicketVO(3L, "TK-3", "VPN", "desc", TicketStatus.CLOSED, "HIGH", 3L, 2L, updated, updated, 2);
    @BeforeEach void setUp() { MockitoAnnotations.openMocks(this); worker = new AiTaskWorker(mapper, tickets, drafts, new ObjectMapper()); when(mapper.find("task-1")).thenReturn(task); when(mapper.markRunning(anyString(), anyString(), any())).thenReturn(1); when(tickets.findById(3L)).thenReturn(ticket); }
    @Test void successMovesTaskToSucceededWithRestrictedPayload() {
        when(drafts.generate(3L, 2L)).thenReturn(new KnowledgeArticleDraftPreview(3L, "标题", "正文", List.of("VPN"), List.of(), "AI"));
        worker.execute("task-1");
        verify(mapper).markSucceeded(eq("task-1"), contains("draftTitle"), eq(false), any());
    }
    @Test void timeoutMovesTaskToFailedWithSafeMessage() {
        when(drafts.generate(3L, 2L)).thenThrow(AiServiceException.timedOut(new RuntimeException("timeout")));
        worker.execute("task-1");
        verify(mapper).markFailed(eq("task-1"), eq("AI_SERVICE_TIMEOUT"), contains("重新提交"), eq(false), any());
    }
}
