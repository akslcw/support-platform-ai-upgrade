package com.example.support.ticket.service;

import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.dto.CreateTicketCommentCommand;
import com.example.support.ticket.dto.CreateTicketCommand;
import com.example.support.ticket.dto.TicketCommentVO;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.user.domain.User;
import com.example.support.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TicketCommentServiceTest {

    private static final Long TICKET_CREATOR_ID = 3L;
    private static final Long HANDLER_USER_ID = 2L;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketCommentService ticketCommentService;

    @Autowired
    private UserMapper userMapper;

    @Test
    void employee_shouldNotSeeInternalNote_butHandlerCanSeeIt() {
        TicketVO ticket = createDraftTicket();
        Long employeeUserId = createEmployeeWithoutHandlePermission();

        ticketCommentService.addComment(
                ticket.getId(),
                employeeUserId,
                createCommentCommand("普通评论", false)
        );
        ticketCommentService.addComment(
                ticket.getId(),
                HANDLER_USER_ID,
                createCommentCommand("内部备注", true)
        );

        List<TicketCommentVO> employeeComments =
                ticketCommentService.findComments(
                        ticket.getId(),
                        employeeUserId
                );

        assertEquals(1, employeeComments.size());
        assertFalse(employeeComments.stream()
                .anyMatch(TicketCommentVO::getInternalNote));

        List<TicketCommentVO> handlerComments =
                ticketCommentService.findComments(
                        ticket.getId(),
                        HANDLER_USER_ID
                );

        assertEquals(2, handlerComments.size());
        assertTrue(handlerComments.stream()
                .anyMatch(TicketCommentVO::getInternalNote));
    }

    @Test
    void employee_shouldNotCreateInternalNote() {
        TicketVO ticket = createDraftTicket();
        Long employeeUserId = createEmployeeWithoutHandlePermission();

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketCommentService.addComment(
                        ticket.getId(),
                        employeeUserId,
                        createCommentCommand("不应创建的内部备注", true)
                )
        );

        assertEquals(ErrorCode.FORBIDDEN, exception.getErrorCode());
    }

    private TicketVO createDraftTicket() {
        CreateTicketCommand command = new CreateTicketCommand();
        command.setTitle("评论测试-" + System.nanoTime());
        command.setDescription("用于评论可见性集成测试");
        command.setPriority("LOW");

        return ticketService.createTicket(TICKET_CREATOR_ID, command);
    }

    private Long createEmployeeWithoutHandlePermission() {
        LocalDateTime now = LocalDateTime.now();
        User employee = new User(
                null,
                "comment_employee_" + System.nanoTime(),
                "评论测试员工",
                true,
                now,
                now
        );

        userMapper.insert(employee);
        return employee.getId();
    }

    private CreateTicketCommentCommand createCommentCommand(
            String content,
            boolean internalNote
    ) {
        CreateTicketCommentCommand command = new CreateTicketCommentCommand();
        command.setContent(content);
        command.setInternalNote(internalNote);
        return command;
    }
}
