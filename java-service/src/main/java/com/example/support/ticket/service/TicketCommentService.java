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
import com.example.support.ticket.domain.Ticket;
import com.example.support.ticket.domain.TicketComment;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.CreateTicketCommentCommand;
import com.example.support.ticket.dto.TicketCommentVO;
import com.example.support.ticket.mapper.TicketCommentMapper;
import com.example.support.ticket.mapper.TicketMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TicketCommentService {

    private final TicketMapper ticketMapper;
    private final TicketCommentMapper ticketCommentMapper;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;
    private final AuditLogService auditLogService;

    public TicketCommentService(
            TicketMapper ticketMapper,
            TicketCommentMapper ticketCommentMapper,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker,
            AuditLogService auditLogService
    ) {
        this.ticketMapper = ticketMapper;
        this.ticketCommentMapper = ticketCommentMapper;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public TicketCommentVO addComment(
            Long ticketId,
            Long currentUserId,
            CreateTicketCommentCommand command
    ) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        Ticket ticket = findTicket(ticketId);

        validateTicketCanComment(ticket);
        validateCreateCommand(command);

        boolean internalNote = Boolean.TRUE.equals(command.getInternalNote());

        if (internalNote) {
            permissionChecker.requirePermission(
                    currentUser,
                    PermissionCodes.TICKET_HANDLE
            );
        }

        LocalDateTime now = LocalDateTime.now();

        TicketComment comment = new TicketComment(
                null,
                ticketId,
                command.getContent().trim(),
                internalNote,
                currentUser.getId(),
                now,
                now
        );

        ticketCommentMapper.insert(comment);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_COMMENT_ADDED,
                AuditTargetTypes.TICKET,
                ticketId,
                (internalNote ? "新增内部备注" : "新增普通评论")
                        + "，commentId=" + comment.getId()
                        + ", internalNote=" + internalNote
        );

        return toVO(comment);
    }

    public List<TicketCommentVO> findComments(
            Long ticketId,
            Long currentUserId
    ) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        findTicket(ticketId);

        boolean canViewInternalNotes =
                currentUser.hasPermission(PermissionCodes.TICKET_HANDLE);

        if (canViewInternalNotes) {
            return ticketCommentMapper.findAllByTicketId(ticketId);
        }

        return ticketCommentMapper.findVisibleByTicketId(ticketId);
    }

    private Ticket findTicket(Long ticketId) {
        return ticketMapper.findById(ticketId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "工单不存在"
                ));
    }

    private void validateTicketCanComment(Ticket ticket) {
        if (ticket.getStatus() == TicketStatus.CLOSED
                || ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "已关闭或已取消的工单不能继续评论"
            );
        }
    }

    private void validateCreateCommand(
            CreateTicketCommentCommand command
    ) {
        if (command == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "评论参数不能为空"
            );
        }

        if (command.getContent() == null
                || command.getContent().trim().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "评论内容不能为空"
            );
        }
    }

    private TicketCommentVO toVO(TicketComment comment) {
        return new TicketCommentVO(
                comment.getId(),
                comment.getTicketId(),
                comment.getContent(),
                comment.getInternalNote(),
                comment.getCreatorId(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
