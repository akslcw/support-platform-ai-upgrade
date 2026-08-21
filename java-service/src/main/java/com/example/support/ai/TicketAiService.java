package com.example.support.ai;

import com.example.support.ai.dto.TicketClassificationSuggestionResponse;
import com.example.support.ai.dto.common.TicketContext;
import com.example.support.ai.dto.classification.TicketClassificationResponse;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.ticket.dto.TicketCommentVO;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketCommentService;
import com.example.support.ticket.service.TicketService;
import org.springframework.stereotype.Service;
import com.example.support.ai.audit.AiCallRecordService;
import com.example.support.ai.AiServiceException;
import java.util.Map;

import java.util.List;

@Service
public class TicketAiService {
    private static final List<String> ALLOWED_CATEGORIES = List.of("ACCOUNT", "NETWORK", "SOFTWARE", "OTHER");

    private final TicketService ticketService;
    private final TicketCommentService ticketCommentService;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;
    private final AiClassificationClient aiClassificationClient;
    private final AiSummaryClient aiSummaryClient;
    private final TicketAiContextFactory contextFactory;
    private final AiReplySuggestionClient aiReplySuggestionClient;
    private final AiCallRecordService aiCallRecordService;

    public TicketAiService(TicketService ticketService, TicketCommentService ticketCommentService,
                           CurrentUserService currentUserService, PermissionChecker permissionChecker,
                           AiClassificationClient aiClassificationClient, AiSummaryClient aiSummaryClient,
                           TicketAiContextFactory contextFactory, AiReplySuggestionClient aiReplySuggestionClient,
                           AiCallRecordService aiCallRecordService) {
        this.ticketService = ticketService;
        this.ticketCommentService = ticketCommentService;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
        this.aiClassificationClient = aiClassificationClient;
        this.aiSummaryClient = aiSummaryClient;
        this.contextFactory = contextFactory;
        this.aiReplySuggestionClient = aiReplySuggestionClient;
        this.aiCallRecordService = aiCallRecordService;
    }

    public TicketClassificationSuggestionResponse suggestClassification(Long ticketId, Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(currentUser, PermissionCodes.TICKET_HANDLE);
        TicketVO ticket = ticketService.findById(ticketId);
        TicketContext context = contextFactory.create(ticket, ticketCommentService.findComments(ticketId, currentUserId));
        long start=System.nanoTime();
        try {
        TicketClassificationResponse suggestion = aiClassificationClient.suggestClassification(context, ALLOWED_CATEGORIES);
        aiCallRecordService.record(ticketId,currentUserId,"CLASSIFICATION","SUCCESS","SUGGESTION",elapsed(start),200,null,Map.of("suggestedCategory",suggestion.suggestedCategory(),"confidence",suggestion.confidence()));
        return new TicketClassificationSuggestionResponse(ticketId, suggestion.suggestedCategory(),
                suggestion.reason(), suggestion.confidence(), "AI");
        } catch (AiServiceException error) { aiCallRecordService.record(ticketId,currentUserId,"CLASSIFICATION","FAILURE","NONE",elapsed(start),error instanceof AiServiceException && error.failureType()!=null?error.upstreamStatus():null,error.failureType().name(),null); throw error; }
    }

    public com.example.support.ai.dto.TicketSummarySuggestionResponse summarize(Long ticketId, Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(currentUser, PermissionCodes.TICKET_HANDLE);
        TicketVO ticket = ticketService.findById(ticketId);
        TicketContext context = contextFactory.create(ticket, ticketCommentService.findComments(ticketId, currentUserId));
        long start=System.nanoTime();
        try {
        var summary = aiSummaryClient.summarize(context);
        aiCallRecordService.record(ticketId,currentUserId,"SUMMARY","SUCCESS","SUMMARY",elapsed(start),200,null,Map.of("summaryLength",summary.summary().length(),"keyPointCount",summary.keyPoints().size()));
        return new com.example.support.ai.dto.TicketSummarySuggestionResponse(ticketId, summary.summary(), summary.keyPoints(), "AI");
        } catch (AiServiceException error) { aiCallRecordService.record(ticketId,currentUserId,"SUMMARY","FAILURE","NONE",elapsed(start),error.upstreamStatus(),error.failureType().name(),null); throw error; }
    }

    public com.example.support.ai.dto.TicketReplySuggestionResponse suggestReply(Long ticketId, com.example.support.ai.dto.ReplySuggestionRequest request, Long currentUserId) {
        String tone = request == null || request.tone() == null || request.tone().isBlank() ? "PROFESSIONAL" : request.tone().trim().toUpperCase();
        if (!tone.equals("PROFESSIONAL") && !tone.equals("FRIENDLY")) throw new IllegalArgumentException("tone 只能是 PROFESSIONAL 或 FRIENDLY");
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(currentUser, PermissionCodes.TICKET_HANDLE);
        TicketVO ticket = ticketService.findById(ticketId);
        TicketContext context = contextFactory.createPublic(ticket, ticketCommentService.findComments(ticketId, currentUserId));
        long start=System.nanoTime();
        try {
        var reply = aiReplySuggestionClient.suggestReply(context, tone);
        aiCallRecordService.record(ticketId,currentUserId,"REPLY_SUGGESTION","SUCCESS","REPLY_DRAFT",elapsed(start),200,null,Map.of("replyLength",reply.suggestedReply().length(),"warningCount",reply.warnings().size(),"tone",tone));
        return new com.example.support.ai.dto.TicketReplySuggestionResponse(ticketId, reply.suggestedReply(), reply.warnings(), tone, "AI");
        } catch (AiServiceException error) { aiCallRecordService.record(ticketId,currentUserId,"REPLY_SUGGESTION","FAILURE","NONE",elapsed(start),error.upstreamStatus(),error.failureType().name(),null); throw error; }
    }

    private long elapsed(long start){return Math.max(0,(System.nanoTime()-start)/1_000_000);}
}
