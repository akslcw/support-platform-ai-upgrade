package com.example.support.ticket.service;

import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.TicketAction;
import com.example.support.ticket.domain.TicketStatus;
import org.springframework.stereotype.Service;

@Service
public class TicketStatusFlow {

    public TicketStatus nextStatus(
            TicketStatus currentStatus,
            TicketAction action
    ) {
        if (currentStatus == null || action == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "工单状态和操作不能为空"
            );
        }

        return switch (currentStatus) {
            case DRAFT -> switch (action) {
                case SUBMIT -> TicketStatus.OPEN;
                case CANCEL -> TicketStatus.CANCELLED;
                default -> throw illegalFlow(currentStatus, action);
            };

            case OPEN -> switch (action) {
                case ASSIGN -> TicketStatus.ASSIGNED;
                case CANCEL -> TicketStatus.CANCELLED;
                default -> throw illegalFlow(currentStatus, action);
            };

            case ASSIGNED -> switch (action) {
                case START_PROCESSING -> TicketStatus.PROCESSING;
                case CANCEL -> TicketStatus.CANCELLED;
                default -> throw illegalFlow(currentStatus, action);
            };

            case PROCESSING -> switch (action) {
                case WAIT_USER -> TicketStatus.WAITING_USER;
                case RESOLVE -> TicketStatus.RESOLVED;
                case CANCEL -> TicketStatus.CANCELLED;
                default -> throw illegalFlow(currentStatus, action);
            };

            case WAITING_USER -> switch (action) {
                case START_PROCESSING -> TicketStatus.PROCESSING;
                default -> throw illegalFlow(currentStatus, action);
            };

            case RESOLVED -> switch (action) {
                case CLOSE -> TicketStatus.CLOSED;
                default -> throw illegalFlow(currentStatus, action);
            };

            case CLOSED, CANCELLED ->
                    throw illegalFlow(currentStatus, action);
        };
    }

    private BusinessException illegalFlow(
            TicketStatus currentStatus,
            TicketAction action
    ) {
        return new BusinessException(
                ErrorCode.BUSINESS_ERROR,
                "当前状态 " + currentStatus + " 不允许执行操作 " + action
        );
    }
}