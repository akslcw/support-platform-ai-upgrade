package com.example.support.ai;

import com.example.support.ai.dto.common.TicketContext;
import com.example.support.ai.dto.knowledge.KnowledgeArticleDraftPreview;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketCommentService;
import com.example.support.ticket.service.TicketService;
import org.springframework.stereotype.Service;
import com.example.support.ai.audit.AiCallRecordService;

@Service
public class KnowledgeArticleDraftService {
    private final TicketService ticketService;
    private final TicketCommentService commentService;
    private final CurrentUserService userService;
    private final PermissionChecker permissionChecker;
    private final TicketAiContextFactory contextFactory;
    private final AiKnowledgeArticleDraftClient client;
    private final AiCallRecordService audit;

    public KnowledgeArticleDraftService(TicketService ticketService, TicketCommentService commentService,
                                        CurrentUserService userService, PermissionChecker permissionChecker,
                                        TicketAiContextFactory contextFactory, AiKnowledgeArticleDraftClient client, AiCallRecordService audit) {
        this.ticketService = ticketService;
        this.commentService = commentService;
        this.userService = userService;
        this.permissionChecker = permissionChecker;
        this.contextFactory = contextFactory;
        this.client = client;
        this.audit = audit;
    }

    public KnowledgeArticleDraftPreview generate(Long ticketId, Long currentUserId) {
        CurrentUser user = userService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(user, PermissionCodes.TICKET_HANDLE);
        TicketVO ticket = ticketService.findById(ticketId);
        if (ticket.getStatus() != TicketStatus.RESOLVED && ticket.getStatus() != TicketStatus.CLOSED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "只有已解决或已关闭的工单可以生成知识库草稿");
        }
        TicketContext context = contextFactory.createPublic(ticket, commentService.findComments(ticketId, currentUserId));
        long start=System.nanoTime();
        com.example.support.ai.dto.knowledge.KnowledgeArticleDraftResponse draft;
        try { draft=client.generate(context); }
        catch (com.example.support.ai.AiServiceException error) { audit.record(ticketId,currentUserId,"KNOWLEDGE_ARTICLE_DRAFT","FAILURE","NONE",elapsed(start),error.upstreamStatus(),error.failureType().name(),null); throw error; }
        audit.record(ticketId,currentUserId,"KNOWLEDGE_ARTICLE_DRAFT","SUCCESS","ARTICLE_DRAFT",elapsed(start),200,null,
                java.util.Map.of("titleLength",draft.draftTitle().length(),"contentLength",draft.draftContent().length(),"tagCount",draft.suggestedTags().size(),"warningCount",draft.warnings().size()));
        return new KnowledgeArticleDraftPreview(ticketId, draft.draftTitle(), draft.draftContent(),
                draft.suggestedTags(), draft.warnings(), "AI");
    }
    private long elapsed(long start){return Math.max(0,(System.nanoTime()-start)/1_000_000);}
}
