package com.example.support.ticket.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.domain.AuditTargetTypes;
import com.example.support.audit.service.AuditLogService;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.common.pagination.PageResult;
import com.example.support.ticket.domain.Ticket;
import com.example.support.ticket.domain.TicketRating;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.CreateTicketRatingCommand;
import com.example.support.ticket.dto.TicketRatingQuery;
import com.example.support.ticket.dto.TicketRatingStatisticsVO;
import com.example.support.ticket.dto.TicketRatingVO;
import com.example.support.ticket.mapper.TicketMapper;
import com.example.support.ticket.mapper.TicketRatingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TicketRatingService {

    private final TicketMapper ticketMapper;
    private final TicketRatingMapper ticketRatingMapper;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;
    private final AuditLogService auditLogService;

    public TicketRatingService(
            TicketMapper ticketMapper,
            TicketRatingMapper ticketRatingMapper,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker,
            AuditLogService auditLogService
    ) {
        this.ticketMapper = ticketMapper;
        this.ticketRatingMapper = ticketRatingMapper;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public TicketRatingVO create(
            Long ticketId,
            Long currentUserId,
            CreateTicketRatingCommand command
    ) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        validateCreateCommand(command);

        Ticket ticket = findTicket(ticketId);
        if (!ticket.getCreatorId().equals(currentUser.getId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "只有工单创建人可以评价");
        }
        if (ticket.getStatus() != TicketStatus.RESOLVED
                && ticket.getStatus() != TicketStatus.CLOSED) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "只有已解决或已关闭的工单可以评价"
            );
        }
        if (ticketRatingMapper.findByTicketId(ticketId) != null) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "该工单已经评价过");
        }

        LocalDateTime now = LocalDateTime.now();
        TicketRating rating = new TicketRating(
                null,
                ticketId,
                command.getScore(),
                trimToNull(command.getComment()),
                currentUser.getId(),
                now,
                now
        );
        ticketRatingMapper.insert(rating);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_RATING_CREATED,
                AuditTargetTypes.TICKET,
                ticketId,
                "创建工单评价，ratingId=" + rating.getId()
                        + ", score=" + rating.getScore()
        );

        return toVO(rating);
    }

    public TicketRatingVO findByTicketId(Long ticketId, Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        Ticket ticket = findTicket(ticketId);

        boolean canView = ticket.getCreatorId().equals(currentUser.getId())
                || currentUser.hasPermission(PermissionCodes.TICKET_HANDLE)
                || currentUser.hasPermission(PermissionCodes.TICKET_CLOSE);
        if (!canView) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "没有权限查看该评价");
        }

        TicketRating rating = ticketRatingMapper.findByTicketId(ticketId);
        return rating == null ? null : toVO(rating);
    }

    public PageResult<TicketRatingVO> search(
            Long currentUserId,
            TicketRatingQuery query
    ) {
        if (query == null) {
            query = new TicketRatingQuery();
        }
        normalizeAndValidateQuery(query);
        requireTicketClose(currentUserId);

        return new PageResult<>(
                ticketRatingMapper.search(query),
                ticketRatingMapper.count(query),
                query.getPage(),
                query.getSize()
        );
    }

    public TicketRatingStatisticsVO statistics(Long currentUserId) {
        requireTicketClose(currentUserId);
        return ticketRatingMapper.statistics();
    }

    private Ticket findTicket(Long ticketId) {
        if (ticketId == null || ticketId <= 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "工单 ID 必须大于 0");
        }
        return ticketMapper.findById(ticketId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "工单不存在"));
    }

    private void validateCreateCommand(CreateTicketRatingCommand command) {
        if (command == null || command.getScore() == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "评分不能为空");
        }
        if (command.getScore() < 1 || command.getScore() > 5) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "评分必须在 1 到 5 之间");
        }
        if (command.getComment() != null && command.getComment().trim().length() > 500) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "评价内容不能超过 500 个字符");
        }
    }

    private void requireTicketClose(Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(currentUser, PermissionCodes.TICKET_CLOSE);
    }

    private void normalizeAndValidateQuery(TicketRatingQuery query) {
        if (query.getPage() == null) {
            query.setPage(1);
        }
        if (query.getSize() == null) {
            query.setSize(10);
        }
        if (query.getPage() < 1) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "页码必须大于等于 1");
        }
        if (query.getSize() < 1 || query.getSize() > 50) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "每页数量必须在 1 到 50 之间");
        }
        if (query.getCreatorId() != null && query.getCreatorId() <= 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "创建人 ID 必须大于 0");
        }
        validateScore(query.getMinScore(), "最低评分");
        validateScore(query.getMaxScore(), "最高评分");
        if (query.getMinScore() != null && query.getMaxScore() != null
                && query.getMinScore() > query.getMaxScore()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "最低评分不能大于最高评分");
        }
        query.setOffset((query.getPage() - 1) * query.getSize());
    }

    private void validateScore(Integer score, String fieldName) {
        if (score != null && (score < 1 || score > 5)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, fieldName + "必须在 1 到 5 之间");
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private TicketRatingVO toVO(TicketRating rating) {
        return new TicketRatingVO(
                rating.getId(), rating.getTicketId(), rating.getScore(),
                rating.getCommentContent(), rating.getCreatorId(),
                rating.getCreatedAt(), rating.getUpdatedAt()
        );
    }
}
