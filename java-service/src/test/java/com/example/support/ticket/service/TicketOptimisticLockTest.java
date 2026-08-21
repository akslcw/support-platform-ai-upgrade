package com.example.support.ticket.service;

import com.example.support.audit.mapper.AuditLogMapper;
import com.example.support.audit.domain.AuditActions;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.Ticket;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.CreateTicketCommand;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.mapper.TicketMapper;
import com.example.support.ticket.mapper.TicketStatusLogMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class TicketOptimisticLockTest {

    private static final Long EMPLOYEE_USER_ID = 3L;
    private static final String STATUS_CHANGED_ACTION =
            AuditActions.TICKET_STATUS_CHANGED;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private TicketStatusLogMapper ticketStatusLogMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Test
    void oldVersion_shouldThrowConflictAndNotWriteLogs() {
        TicketVO createdTicket = createDraftTicket();
        Long ticketId = createdTicket.getId();
        Integer oldVersion = createdTicket.getVersion();

        long statusLogCountBefore = ticketStatusLogMapper
                .findByTicketId(ticketId)
                .size();
        long auditLogCountBefore = auditLogMapper.countByActionAndTargetId(
                STATUS_CHANGED_ACTION,
                ticketId
        );

        TicketVO submittedTicket = ticketService.submit(
                ticketId,
                EMPLOYEE_USER_ID,
                oldVersion
        );

        assertEquals(TicketStatus.OPEN, submittedTicket.getStatus());
        assertEquals(oldVersion + 1, submittedTicket.getVersion());

        long statusLogCountAfterSuccess = ticketStatusLogMapper
                .findByTicketId(ticketId)
                .size();
        long auditLogCountAfterSuccess = auditLogMapper.countByActionAndTargetId(
                STATUS_CHANGED_ACTION,
                ticketId
        );

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.submit(
                        ticketId,
                        EMPLOYEE_USER_ID,
                        oldVersion
                )
        );

        assertEquals(ErrorCode.CONFLICT, exception.getErrorCode());

        Ticket ticketAfterConflict = ticketMapper.findById(ticketId)
                .orElseThrow();
        assertEquals(TicketStatus.OPEN, ticketAfterConflict.getStatus());
        assertEquals(oldVersion + 1, ticketAfterConflict.getVersion());
        assertEquals(
                statusLogCountBefore + 1,
                statusLogCountAfterSuccess
        );
        assertEquals(
                auditLogCountBefore + 1,
                auditLogCountAfterSuccess
        );
        assertEquals(
                statusLogCountAfterSuccess,
                ticketStatusLogMapper.findByTicketId(ticketId).size()
        );
        assertEquals(
                auditLogCountAfterSuccess,
                auditLogMapper.countByActionAndTargetId(
                        STATUS_CHANGED_ACTION,
                        ticketId
                )
        );
    }

    private TicketVO createDraftTicket() {
        CreateTicketCommand command = new CreateTicketCommand();
        command.setTitle("乐观锁测试工单-" + System.nanoTime());
        command.setDescription("用于验证旧版本不会写入日志");
        command.setPriority("LOW");

        return ticketService.createTicket(EMPLOYEE_USER_ID, command);
    }
}
