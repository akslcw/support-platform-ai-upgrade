package com.example.support.ai.missing;

import com.example.support.ai.*;
import com.example.support.ai.audit.AiCallRecordService;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.*;
import com.example.support.ticket.service.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class MissingInformationCheckService {
    private final TicketService tickets; private final TicketCommentService comments; private final CurrentUserService users; private final PermissionChecker permissions; private final TicketAiContextFactory contexts; private final AiMissingInformationClient client; private final AiCallRecordService audit;
    public MissingInformationCheckService(TicketService tickets, TicketCommentService comments, CurrentUserService users, PermissionChecker permissions, TicketAiContextFactory contexts, AiMissingInformationClient client, AiCallRecordService audit){this.tickets=tickets;this.comments=comments;this.users=users;this.permissions=permissions;this.contexts=contexts;this.client=client;this.audit=audit;}
    public MissingInformationResponse check(Long ticketId, Long userId){
        var user=users.loadCurrentUser(userId); permissions.requirePermission(user, PermissionCodes.TICKET_HANDLE);
        var ticket=tickets.findById(ticketId); var context=contexts.createPublic(ticket, comments.findComments(ticketId,userId));
        var allowed=Arrays.stream(AllowedMissingInformationField.values()).map(Enum::name).toList(); long start=System.nanoTime();
        try { var result=client.check(new MissingInformationRequest(context,allowed)); audit.record(ticketId,userId,"MISSING_INFORMATION_CHECK","SUCCESS",result.needsMoreInfo()?"MISSING_INFORMATION":"NO_MISSING_INFORMATION",elapsed(start),200,null,Map.of("missingCount",result.missingItems().size())); return new MissingInformationResponse(result.needsMoreInfo(),result.missingItems(),"AI"); }
        catch(AiServiceException error){ audit.record(ticketId,userId,"MISSING_INFORMATION_CHECK","FAILURE","NONE",elapsed(start),error.upstreamStatus(),error.failureType().name(),null); throw error; }
    }
    private long elapsed(long start){return Math.max(0,(System.nanoTime()-start)/1_000_000);}
}
