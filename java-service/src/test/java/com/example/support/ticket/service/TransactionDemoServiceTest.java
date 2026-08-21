package com.example.support.ticket.service;

import com.example.support.audit.mapper.AuditLogMapper;
import com.example.support.audit.domain.AuditActions;
import com.example.support.common.exception.BusinessException;
import com.example.support.ticket.domain.Ticket;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.mapper.TicketMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class TransactionDemoServiceTest {

    @Autowired
    private TransactionDemoService transactionDemoService;

    @Autowired
    private TicketMapper ticketMapper;

    @Autowired
    private AuditLogMapper auditLogMapper;

    @Test
    void updateThenFail_shouldRollback() {
        Long ticketId = 2L;
        Long currentUserId = 1L;

        Ticket beforeTicket = ticketMapper.findById(ticketId)
                .orElseThrow();

        TicketStatus originalStatus = beforeTicket.getStatus();

        // 演示方法会尝试把状态改为 OPEN，
        // 所以测试工单原状态不能就是 OPEN。
        assertNotEquals(TicketStatus.OPEN, originalStatus);

        long auditCountBefore = auditLogMapper.countByActionAndTargetId(
                AuditActions.TRANSACTION_DEMO,
                ticketId
        );

        assertThrows(
                BusinessException.class,
                () -> transactionDemoService.updateThenFail(
                        ticketId,
                        currentUserId
                )
        );

        Ticket afterTicket = ticketMapper.findById(ticketId)
                .orElseThrow();

        long auditCountAfter = auditLogMapper.countByActionAndTargetId(
                AuditActions.TRANSACTION_DEMO,
                ticketId
        );

        // 工单状态没有变，说明 update 被回滚。
        assertEquals(originalStatus, afterTicket.getStatus());

        // 审计记录数量没有增加，说明 insert 也被回滚。
        assertEquals(auditCountBefore, auditCountAfter);
    }
}
