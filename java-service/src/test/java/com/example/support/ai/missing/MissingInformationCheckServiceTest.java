package com.example.support.ai.missing;

import com.example.support.ai.TicketAiContextFactory;
import com.example.support.ai.audit.AiCallRecordService;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.service.TicketCommentService;
import com.example.support.ticket.service.TicketService;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MissingInformationCheckServiceTest {
    private TicketVO ticket(){return new TicketVO(3L,"TK-3","VPN","登录不了",TicketStatus.CLOSED,"LOW",3L,2L,LocalDateTime.now(),LocalDateTime.now(),0);}
    @Test void mapsAllowedSuggestionAndKeepsSourceAi(){
        TicketService tickets=mock(TicketService.class); TicketCommentService comments=mock(TicketCommentService.class); CurrentUserService users=mock(CurrentUserService.class); AiMissingInformationClient client=mock(AiMissingInformationClient.class);
        when(users.loadCurrentUser(2L)).thenReturn(new CurrentUser(2L,"agent",true,List.of("TICKET_HANDLE"))); when(tickets.findById(3L)).thenReturn(ticket()); when(comments.findComments(3L,2L)).thenReturn(List.of());
        when(client.check(any())).thenReturn(new MissingInformationResponse(true,List.of(new MissingInformationItem("ERROR_MESSAGE","缺少错误","请提供错误提示")),"AI"));
        var result=new MissingInformationCheckService(tickets,comments,users,new PermissionChecker(),new TicketAiContextFactory(),client,mock(AiCallRecordService.class)).check(3L,2L);
        assertTrue(result.needsMoreInfo()); assertEquals("AI",result.source()); assertEquals("ERROR_MESSAGE",result.missingItems().get(0).field());
        verify(client).check(argThat(request -> request.allowedFields().contains("ERROR_MESSAGE")));
    }
    @Test void permissionFailureDoesNotCallPython(){
        CurrentUserService users=mock(CurrentUserService.class); AiMissingInformationClient client=mock(AiMissingInformationClient.class); when(users.loadCurrentUser(3L)).thenReturn(new CurrentUser(3L,"employee",true,List.of()));
        var service=new MissingInformationCheckService(mock(TicketService.class),mock(TicketCommentService.class),users,new PermissionChecker(),new TicketAiContextFactory(),client,mock(AiCallRecordService.class));
        assertThrows(RuntimeException.class,()->service.check(3L,3L)); verifyNoInteractions(client);
    }
}
