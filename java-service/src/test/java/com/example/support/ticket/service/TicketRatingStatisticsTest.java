package com.example.support.ticket.service;

import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.ticket.dto.AssignTicketCommand;
import com.example.support.ticket.dto.CreateTicketCommand;
import com.example.support.ticket.dto.CreateTicketRatingCommand;
import com.example.support.ticket.dto.TicketRatingQuery;
import com.example.support.ticket.dto.TicketRatingStatisticsVO;
import com.example.support.ticket.dto.TicketVO;
import com.example.support.user.domain.User;
import com.example.support.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class TicketRatingStatisticsTest {

    private static final Long ADMIN_ID = 1L;
    private static final Long HANDLER_ID = 2L;
    private static final Long EMPLOYEE_ID = 3L;

    @Autowired
    private TicketService ticketService;

    @Autowired
    private TicketRatingService ticketRatingService;

    @Autowired
    private UserMapper userMapper;

    @Test
    void admin_shouldGetStatisticsIncludingNewRatings() {
        TicketRatingStatisticsVO before = ticketRatingService.statistics(ADMIN_ID);

        rateNewResolvedTicket(4);
        rateNewResolvedTicket(5);

        TicketRatingStatisticsVO after = ticketRatingService.statistics(ADMIN_ID);
        assertEquals(before.getTotalCount() + 2, after.getTotalCount());
        assertEquals(before.getScore4Count() + 1, after.getScore4Count());
        assertEquals(before.getScore5Count() + 1, after.getScore5Count());

        double expectedAverage = (
                before.getAverageScore() * before.getTotalCount() + 4 + 5
        ) / (before.getTotalCount() + 2);
        assertEquals(expectedAverage, after.getAverageScore(), 0.0001);
    }

    @Test
    void employee_shouldNotViewStatistics() {
        Long employeeWithoutClosePermission =
                createEmployeeWithoutClosePermission();

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> ticketRatingService.statistics(employeeWithoutClosePermission)
        );

        assertEquals(ErrorCode.FORBIDDEN, exception.getErrorCode());
    }

    @Test
    void invalidPaginationOrScoreRange_shouldThrowInvalidRequest() {
        TicketRatingQuery invalidPage = new TicketRatingQuery();
        invalidPage.setPage(0);

        BusinessException pageException = assertThrows(
                BusinessException.class,
                () -> ticketRatingService.search(ADMIN_ID, invalidPage)
        );
        assertEquals(ErrorCode.INVALID_REQUEST, pageException.getErrorCode());

        TicketRatingQuery invalidRange = new TicketRatingQuery();
        invalidRange.setMinScore(5);
        invalidRange.setMaxScore(4);

        BusinessException rangeException = assertThrows(
                BusinessException.class,
                () -> ticketRatingService.search(ADMIN_ID, invalidRange)
        );
        assertEquals(ErrorCode.INVALID_REQUEST, rangeException.getErrorCode());
    }

    private void rateNewResolvedTicket(Integer score) {
        TicketVO openTicket = createOpenTicket();
        TicketVO assignedTicket = ticketService.assign(
                openTicket.getId(), ADMIN_ID, assignCommand(openTicket.getVersion())
        );
        TicketVO processingTicket = ticketService.startProcessing(
                assignedTicket.getId(), HANDLER_ID, assignedTicket.getVersion()
        );
        TicketVO resolvedTicket = ticketService.resolve(
                processingTicket.getId(), HANDLER_ID, processingTicket.getVersion()
        );

        CreateTicketRatingCommand ratingCommand = new CreateTicketRatingCommand();
        ratingCommand.setScore(score);
        ratingCommand.setComment("统计测试评价");
        ticketRatingService.create(resolvedTicket.getId(), EMPLOYEE_ID, ratingCommand);
    }

    private TicketVO createOpenTicket() {
        CreateTicketCommand command = new CreateTicketCommand();
        command.setTitle("评价统计测试-" + System.nanoTime());
        command.setDescription("用于评价统计集成测试");
        command.setPriority("LOW");

        TicketVO draftTicket = ticketService.createTicket(EMPLOYEE_ID, command);
        return ticketService.submit(
                draftTicket.getId(), EMPLOYEE_ID, draftTicket.getVersion()
        );
    }

    private AssignTicketCommand assignCommand(Integer version) {
        AssignTicketCommand command = new AssignTicketCommand();
        command.setAssigneeId(HANDLER_ID);
        command.setVersion(version);
        return command;
    }

    private Long createEmployeeWithoutClosePermission() {
        LocalDateTime now = LocalDateTime.now();
        User user = new User(
                null,
                "rating_employee_" + System.nanoTime(),
                "评价统计测试员工",
                true,
                now,
                now
        );
        userMapper.insert(user);
        return user.getId();
    }
}
