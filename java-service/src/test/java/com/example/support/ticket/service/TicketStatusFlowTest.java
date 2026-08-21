package com.example.support.ticket.service;

import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.domain.TicketAction;
import com.example.support.ticket.domain.TicketStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TicketStatusFlowTest {

    private final TicketStatusFlow flow = new TicketStatusFlow();

    @Test
    void draftSubmit_shouldBecomeOpen() {
        assertEquals(
                TicketStatus.OPEN,
                flow.nextStatus(TicketStatus.DRAFT, TicketAction.SUBMIT)
        );
    }

    @Test
    void openAssign_shouldBecomeAssigned() {
        assertEquals(
                TicketStatus.ASSIGNED,
                flow.nextStatus(TicketStatus.OPEN, TicketAction.ASSIGN)
        );
    }

    @Test
    void processingResolve_shouldBecomeResolved() {
        assertEquals(
                TicketStatus.RESOLVED,
                flow.nextStatus(TicketStatus.PROCESSING, TicketAction.RESOLVE)
        );
    }

    @Test
    void waitingUserStartProcessing_shouldBecomeProcessing() {
        assertEquals(
                TicketStatus.PROCESSING,
                flow.nextStatus(
                        TicketStatus.WAITING_USER,
                        TicketAction.START_PROCESSING
                )
        );
    }

    @Test
    void resolvedClose_shouldBecomeClosed() {
        assertEquals(
                TicketStatus.CLOSED,
                flow.nextStatus(TicketStatus.RESOLVED, TicketAction.CLOSE)
        );
    }

    @Test
    void closedSubmit_shouldThrowBusinessError() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> flow.nextStatus(TicketStatus.CLOSED, TicketAction.SUBMIT)
        );

        assertEquals(ErrorCode.BUSINESS_ERROR, exception.getErrorCode());
    }

    @Test
    void draftResolve_shouldThrowBusinessError() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> flow.nextStatus(TicketStatus.DRAFT, TicketAction.RESOLVE)
        );

        assertEquals(ErrorCode.BUSINESS_ERROR, exception.getErrorCode());
    }

    @Test
    void nullStatus_shouldThrowInvalidRequest() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> flow.nextStatus(null, TicketAction.SUBMIT)
        );

        assertEquals(ErrorCode.INVALID_REQUEST, exception.getErrorCode());
    }

    @Test
    void nullAction_shouldThrowInvalidRequest() {
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> flow.nextStatus(TicketStatus.DRAFT, null)
        );

        assertEquals(ErrorCode.INVALID_REQUEST, exception.getErrorCode());
    }
}
