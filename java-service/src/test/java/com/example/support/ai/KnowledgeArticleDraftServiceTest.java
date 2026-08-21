package com.example.support.ai;

import com.example.support.ai.dto.common.TicketContext;
import com.example.support.ai.dto.knowledge.KnowledgeArticleDraftResponse;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketCommentService;
import com.example.support.ticket.service.TicketService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.support.ai.audit.AiCallRecordService;

class KnowledgeArticleDraftServiceTest {
    private TicketService tickets;
    private TicketCommentService comments;
    private CurrentUserService users;
    private PermissionChecker permissions;
    private TicketAiContextFactory contexts;
    private AiKnowledgeArticleDraftClient client;
    private KnowledgeArticleDraftService service;

    @BeforeEach
    void setUp() {
        tickets = mock(TicketService.class); comments = mock(TicketCommentService.class);
        users = mock(CurrentUserService.class); permissions = mock(PermissionChecker.class);
        contexts = mock(TicketAiContextFactory.class); client = mock(AiKnowledgeArticleDraftClient.class);
        service = new KnowledgeArticleDraftService(tickets, comments, users, permissions, contexts, client, mock(AiCallRecordService.class));
        when(users.loadCurrentUser(2L)).thenReturn(new CurrentUser(2L, "agent", true, List.of("TICKET_HANDLE")));
    }

    @Test
    void missingTicketDoesNotCallAi() {
        when(tickets.findById(999L)).thenThrow(new BusinessException(com.example.support.common.exception.ErrorCode.NOT_FOUND, "工单不存在"));
        assertThrows(BusinessException.class, () -> service.generate(999L, 2L));
        verifyNoInteractions(client);
    }

    @Test
    void unresolvedTicketDoesNotCallAi() {
        when(tickets.findById(2L)).thenReturn(ticket(TicketStatus.PROCESSING));
        assertThrows(BusinessException.class, () -> service.generate(2L, 2L));
        verifyNoInteractions(client);
        verifyNoInteractions(comments);
    }

    @Test
    void resolvedTicketReturnsPreviewWithoutPersistence() {
        when(tickets.findById(3L)).thenReturn(ticket(TicketStatus.RESOLVED));
        when(comments.findComments(3L, 2L)).thenReturn(List.of());
        TicketContext context = new TicketContext("VPN", "连接超时", List.of("更新版本后恢复"));
        when(contexts.createPublic(any(), any())).thenReturn(context);
        when(client.generate(context)).thenReturn(new KnowledgeArticleDraftResponse("VPN 指南", "## 步骤", List.of("VPN"), List.of()));

        var result = service.generate(3L, 2L);

        assertEquals(3L, result.sourceTicketId());
        assertEquals("AI", result.source());
        verify(client).generate(context);
        verifyNoMoreInteractions(client);
    }

    private TicketVO ticket(TicketStatus status) {
        return new TicketVO(3L, "TK-3", "VPN", "连接超时", status, "MEDIUM", 3L, 2L, null, null, 0);
    }
}
