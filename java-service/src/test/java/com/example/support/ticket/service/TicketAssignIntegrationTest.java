package com.example.support.ticket.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.mapper.AuditLogMapper;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.notification.dto.NotificationVO;
import com.example.support.notification.mapper.NotificationMapper;
import com.example.support.ticket.domain.TicketAction;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.AssignTicketCommand;
import com.example.support.ticket.dto.CreateTicketCommand;
import com.example.support.ticket.dto.TicketAssignLogVO;
import com.example.support.ticket.dto.TicketStatusLogVO;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.ticket.mapper.TicketAssignLogMapper;
import com.example.support.ticket.mapper.TicketStatusLogMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TicketAssignIntegrationTest {

    private static final Long ADMIN_USER_ID = 1L;
    private static final Long EMPLOYEE_USER_ID = 3L;
    private static final Long ASSIGNEE_USER_ID = 2L;
    private static final String ASSIGNED_NOTIFICATION_TYPE = "TICKET_ASSIGNED";

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketStatusLogMapper ticketStatusLogMapper;

    @Autowired
    private TicketAssignLogMapper ticketAssignLogMapper;

    @Autowired
    private NotificationMapper notificationMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Test
    void assign_shouldUpdateTicketAndCreateAllBusinessRecords() {
        TicketVO openTicket = createAndSubmitTicket();
        Long ticketId = openTicket.getId();

        long statusLogCountBefore = statusLogs(ticketId).size();
        long assignLogCountBefore = assignLogs(ticketId).size();
        long notificationCountBefore = assignedNotificationCount(ticketId);
        long auditCountBefore = assignedAuditCount(ticketId);

        TicketVO assignedTicket = ticketService.assign(
                ticketId,
                ADMIN_USER_ID,
                assignCommand(openTicket.getVersion())
        );

        assertEquals(TicketStatus.ASSIGNED, assignedTicket.getStatus());
        assertEquals(ASSIGNEE_USER_ID, assignedTicket.getAssigneeId());
        assertEquals(openTicket.getVersion() + 1, assignedTicket.getVersion());

        List<TicketStatusLogVO> statusLogs = statusLogs(ticketId);
        assertEquals(statusLogCountBefore + 1, statusLogs.size());
        assertTrue(statusLogs.stream()
                .anyMatch(log -> log.getAction() == TicketAction.ASSIGN));

        List<TicketAssignLogVO> assignLogs = assignLogs(ticketId);
        assertEquals(assignLogCountBefore + 1, assignLogs.size());
        assertTrue(assignLogs.stream()
                .anyMatch(log -> ASSIGNEE_USER_ID.equals(log.getNewAssigneeId())));

        assertEquals(
                notificationCountBefore + 1,
                assignedNotificationCount(ticketId)
        );
        assertTrue(notificationMapper.findByReceiverId(ASSIGNEE_USER_ID)
                .stream()
                .anyMatch(notification -> isAssignmentNotification(
                        notification,
                        ticketId
                )));

        assertEquals(auditCountBefore + 1, assignedAuditCount(ticketId));
    }

    @Test
    void assignWithOldVersion_shouldNotCreateAnyNewBusinessRecord() {
        TicketVO openTicket = createAndSubmitTicket();
        Long ticketId = openTicket.getId();
        Integer oldVersion = openTicket.getVersion();

        TicketVO assignedTicket = ticketService.assign(
                ticketId,
                ADMIN_USER_ID,
                assignCommand(oldVersion)
        );

        long statusLogCountBeforeConflict = statusLogs(ticketId).size();
        long assignLogCountBeforeConflict = assignLogs(ticketId).size();
        long notificationCountBeforeConflict = assignedNotificationCount(ticketId);
        long auditCountBeforeConflict = assignedAuditCount(ticketId);

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketService.assign(
                        ticketId,
                        ADMIN_USER_ID,
                        assignCommand(oldVersion)
                )
        );

        assertEquals(ErrorCode.CONFLICT, exception.getErrorCode());

        TicketVO ticketAfterConflict = ticketService.findById(ticketId);
        assertEquals(TicketStatus.ASSIGNED, ticketAfterConflict.getStatus());
        assertEquals(ASSIGNEE_USER_ID, ticketAfterConflict.getAssigneeId());
        assertEquals(assignedTicket.getVersion(), ticketAfterConflict.getVersion());
        assertEquals(statusLogCountBeforeConflict, statusLogs(ticketId).size());
        assertEquals(assignLogCountBeforeConflict, assignLogs(ticketId).size());
        assertEquals(
                notificationCountBeforeConflict,
                assignedNotificationCount(ticketId)
        );
        assertEquals(auditCountBeforeConflict, assignedAuditCount(ticketId));
    }

    private TicketVO createAndSubmitTicket() {
        CreateTicketCommand command = new CreateTicketCommand();
        command.setTitle("指派测试-" + System.nanoTime());
        command.setDescription("用于指派一致性集成测试");
        command.setPriority("LOW");

        TicketVO draftTicket = ticketService.createTicket(
                EMPLOYEE_USER_ID,
                command
        );

        return ticketService.submit(
                draftTicket.getId(),
                EMPLOYEE_USER_ID,
                draftTicket.getVersion()
        );
    }

    private AssignTicketCommand assignCommand(Integer version) {
        AssignTicketCommand command = new AssignTicketCommand();
        command.setAssigneeId(ASSIGNEE_USER_ID);
        command.setVersion(version);
        return command;
    }

    private List<TicketStatusLogVO> statusLogs(Long ticketId) {
        return ticketStatusLogMapper.findByTicketId(ticketId);
    }

    private List<TicketAssignLogVO> assignLogs(Long ticketId) {
        return ticketAssignLogMapper.findByTicketId(ticketId);
    }

    private long assignedAuditCount(Long ticketId) {
        return auditLogMapper.countByActionAndTargetId(
                AuditActions.TICKET_ASSIGNED,
                ticketId
        );
    }

    private long assignedNotificationCount(Long ticketId) {
        return notificationMapper.findByReceiverId(ASSIGNEE_USER_ID)
                .stream()
                .filter(notification -> isAssignmentNotification(
                        notification,
                        ticketId
                ))
                .count();
    }

    private boolean isAssignmentNotification(
            NotificationVO notification,
            Long ticketId
    ) {
        return ASSIGNEE_USER_ID.equals(notification.getReceiverId())
                && ASSIGNED_NOTIFICATION_TYPE.equals(notification.getType())
                && ticketId.equals(notification.getRelatedTicketId());
    }
}
