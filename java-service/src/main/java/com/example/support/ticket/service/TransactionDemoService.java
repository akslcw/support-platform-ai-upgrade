package com.example.support.ticket.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.domain.AuditTargetTypes;
import com.example.support.audit.service.AuditLogService;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.mapper.TicketMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TransactionDemoService {

    private final TicketMapper ticketMapper;
    private final AuditLogService auditLogService;

    public TransactionDemoService(
            TicketMapper ticketMapper,
            AuditLogService auditLogService
    ) {
        this.ticketMapper = ticketMapper;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public void updateThenFail(
            Long ticketId,
            Long currentUserId
    ) {
        Integer expectedVersion = ticketMapper.findById(ticketId)
                .orElseThrow()
                .getVersion();

        ticketMapper.updateStatus(
                ticketId,
                TicketStatus.OPEN,
                LocalDateTime.now(),
                expectedVersion
        );

        auditLogService.record(
                currentUserId,
                AuditActions.TRANSACTION_DEMO,
                AuditTargetTypes.TICKET,
                ticketId,
                "用于验证事务回滚"
        );

        throw new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "故意抛出异常，验证事务回滚"
        );
    }
}
