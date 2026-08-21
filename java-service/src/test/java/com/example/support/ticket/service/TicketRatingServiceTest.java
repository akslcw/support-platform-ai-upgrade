package com.example.support.ticket.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.mapper.AuditLogMapper;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.TicketRating;
import com.example.support.ticket.dto.AssignTicketCommand;
import com.example.support.ticket.dto.CreateTicketCommand;
import com.example.support.ticket.dto.CreateTicketRatingCommand;
import com.example.support.ticket.dto.TicketRatingVO;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.mapper.TicketRatingMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class TicketRatingServiceTest {

    private static final Long ADMIN_ID = 1L;
    private static final Long HANDLER_ID = 2L;
    private static final Long CREATOR_ID = 3L;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketRatingService ticketRatingService;

    @Autowired
    private TicketRatingMapper ticketRatingMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Test
    void creator_shouldCreateRatingForResolvedTicket() {
        TicketVO resolvedTicket = createResolvedTicket();
        long auditBefore = ratingAuditCount(resolvedTicket.getId());

        TicketRatingVO rating = ticketRatingService.create(
                resolvedTicket.getId(),
                CREATOR_ID,
                ratingCommand(5, "处理及时")
        );

        assertEquals(5, rating.getScore());
        assertNotNull(rating.getId());
        TicketRatingVO storedRating = ticketRatingService.findByTicketId(
                resolvedTicket.getId(), CREATOR_ID
        );
        assertNotNull(storedRating);
        assertEquals(rating.getId(), storedRating.getId());
        assertEquals(rating.getScore(), storedRating.getScore());
        assertEquals(auditBefore + 1, ratingAuditCount(resolvedTicket.getId()));
    }

    @Test
    void creator_shouldNotRateOpenTicketOrWriteAnyRecord() {
        TicketVO openTicket = createOpenTicket();
        long auditBefore = ratingAuditCount(openTicket.getId());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketRatingService.create(
                        openTicket.getId(), CREATOR_ID, ratingCommand(5, null)
                )
        );

        assertEquals(ErrorCode.BUSINESS_ERROR, exception.getErrorCode());
        assertEquals(null, ticketRatingMapper.findByTicketId(openTicket.getId()));
        assertEquals(auditBefore, ratingAuditCount(openTicket.getId()));
    }

    @Test
    void nonCreator_shouldNotCreateRating() {
        TicketVO resolvedTicket = createResolvedTicket();

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketRatingService.create(
                        resolvedTicket.getId(), HANDLER_ID, ratingCommand(5, null)
                )
        );

        assertEquals(ErrorCode.FORBIDDEN, exception.getErrorCode());
    }

    @Test
    void secondRating_shouldFailAndKeepOnlyOneRatingAndAudit() {
        TicketVO resolvedTicket = createResolvedTicket();
        Long ticketId = resolvedTicket.getId();
        long auditBefore = ratingAuditCount(ticketId);

        ticketRatingService.create(ticketId, CREATOR_ID, ratingCommand(4, null));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketRatingService.create(ticketId, CREATOR_ID, ratingCommand(5, null))
        );

        assertEquals(ErrorCode.BUSINESS_ERROR, exception.getErrorCode());
        TicketRating rating = ticketRatingMapper.findByTicketId(ticketId);
        assertNotNull(rating);
        assertEquals(4, rating.getScore());
        assertEquals(auditBefore + 1, ratingAuditCount(ticketId));
    }

    private TicketVO createResolvedTicket() {
        TicketVO openTicket = createOpenTicket();
        TicketVO assignedTicket = ticketService.assign(
                openTicket.getId(), ADMIN_ID, assignCommand(openTicket.getVersion())
        );
        TicketVO processingTicket = ticketService.startProcessing(
                assignedTicket.getId(), HANDLER_ID, assignedTicket.getVersion()
        );
        return ticketService.resolve(
                processingTicket.getId(), HANDLER_ID, processingTicket.getVersion()
        );
    }

    private TicketVO createOpenTicket() {
        CreateTicketCommand command = new CreateTicketCommand();
        command.setTitle("评价测试-" + System.nanoTime());
        command.setDescription("用于评价服务集成测试");
        command.setPriority("LOW");

        TicketVO draftTicket = ticketService.createTicket(CREATOR_ID, command);
        return ticketService.submit(
                draftTicket.getId(), CREATOR_ID, draftTicket.getVersion()
        );
    }

    private AssignTicketCommand assignCommand(Integer version) {
        AssignTicketCommand command = new AssignTicketCommand();
        command.setAssigneeId(HANDLER_ID);
        command.setVersion(version);
        return command;
    }

    private CreateTicketRatingCommand ratingCommand(Integer score, String comment) {
        CreateTicketRatingCommand command = new CreateTicketRatingCommand();
        command.setScore(score);
        command.setComment(comment);
        return command;
    }

    private long ratingAuditCount(Long ticketId) {
        return auditLogMapper.countByActionAndTargetId(
                AuditActions.TICKET_RATING_CREATED,
                ticketId
        );
    }
}
