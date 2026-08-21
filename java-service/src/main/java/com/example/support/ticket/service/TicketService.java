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
import com.example.support.knowledge.domain.KnowledgeArticle;
import com.example.support.knowledge.service.KnowledgeArticleService;
import com.example.support.notification.service.NotificationService;
import com.example.support.ticket.domain.*;
import com.example.support.ticket.dto.*;
import com.example.support.ticket.mapper.TicketArticleLinkMapper;
import com.example.support.ticket.mapper.TicketAssignLogMapper;
import com.example.support.ticket.mapper.TicketMapper;
import com.example.support.ticket.mapper.TicketStatusLogMapper;
import com.example.support.user.domain.User;
import com.example.support.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

@Service
public class TicketService {

    private static final Set<String> VALID_PRIORITIES =
            Set.of("LOW", "MEDIUM", "HIGH");

    private final TicketMapper ticketMapper;
    private final TicketStatusLogMapper ticketStatusLogMapper;
    private final TicketStatusFlow ticketStatusFlow;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;
    private final UserMapper userMapper;
    private final TicketAssignLogMapper ticketAssignLogMapper;
    private final NotificationService notificationService;
    private final KnowledgeArticleService knowledgeArticleService;
    private final TicketArticleLinkMapper ticketArticleLinkMapper;
    private final AuditLogService auditLogService;

    public TicketService(
            TicketMapper ticketMapper,
            TicketStatusLogMapper ticketStatusLogMapper,
            TicketStatusFlow ticketStatusFlow,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker,
            UserMapper userMapper,
            TicketAssignLogMapper ticketAssignLogMapper,
            NotificationService notificationService,
            KnowledgeArticleService knowledgeArticleService,
            TicketArticleLinkMapper ticketArticleLinkMapper,
            AuditLogService auditLogService
    ) {
        this.ticketMapper = ticketMapper;
        this.ticketStatusLogMapper = ticketStatusLogMapper;
        this.ticketStatusFlow = ticketStatusFlow;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
        this.userMapper = userMapper;
        this.ticketAssignLogMapper = ticketAssignLogMapper;
        this.notificationService = notificationService;
        this.knowledgeArticleService = knowledgeArticleService;
        this.ticketArticleLinkMapper = ticketArticleLinkMapper;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public TicketVO createTicket(
            Long currentUserId,
            CreateTicketCommand command
    ) {
        CurrentUser currentUser = requireCurrentUser(
                currentUserId,
                PermissionCodes.TICKET_CREATE
        );

        validateCreateCommand(command);

        LocalDateTime now = LocalDateTime.now();

        Ticket ticket = new Ticket(
                null,
                generateTicketNo(),
                command.getTitle().trim(),
                command.getDescription(),
                TicketStatus.DRAFT,
                command.getPriority().trim(),
                currentUser.getId(),
                null,
                now,
                now,
                0
        );

        ticketMapper.insert(ticket);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_CREATED,
                AuditTargetTypes.TICKET,
                ticket.getId(),
                "创建工单，ticketNo=" + ticket.getTicketNo()
        );

        return toVO(ticket);
    }

    public List<TicketVO> findAll() {
        return ticketMapper.findAll()
                .stream()
                .map(this::toVO)
                .toList();
    }

    public TicketVO findById(Long id) {
        return toVO(findTicket(id));
    }

    public List<TicketStatusLogVO> findStatusLogs(Long ticketId) {
        findTicket(ticketId);
        return ticketStatusLogMapper.findByTicketId(ticketId);
    }

    @Transactional
    public TicketVO submit(Long ticketId, Long currentUserId, Integer expectedVersion) {
        return changeStatus(
                ticketId,
                currentUserId,
                TicketAction.SUBMIT,
                PermissionCodes.TICKET_CREATE,
                expectedVersion
        );
    }

    @Transactional
    public TicketVO startProcessing(Long ticketId, Long currentUserId, Integer expectedVersion) {
        return changeStatusByAssignee(
                ticketId,
                currentUserId,
                TicketAction.START_PROCESSING,
                expectedVersion
        );
    }

    @Transactional
    public TicketVO waitUser(Long ticketId, Long currentUserId, Integer expectedVersion) {
        return changeStatusByAssignee(
                ticketId,
                currentUserId,
                TicketAction.WAIT_USER,
                expectedVersion
        );
    }

    @Transactional
    public TicketVO resolve(Long ticketId, Long currentUserId, Integer expectedVersion) {
        return changeStatusByAssignee(
                ticketId,
                currentUserId,
                TicketAction.RESOLVE,
                expectedVersion
        );
    }

    @Transactional
    public TicketVO close(Long ticketId, Long currentUserId, Integer expectedVersion) {
        return changeStatus(
                ticketId,
                currentUserId,
                TicketAction.CLOSE,
                PermissionCodes.TICKET_CLOSE,
                expectedVersion
        );
    }

    @Transactional
    public TicketVO cancel(Long ticketId, Long currentUserId, Integer expectedVersion) {
        return changeStatus(
                ticketId,
                currentUserId,
                TicketAction.CANCEL,
                PermissionCodes.TICKET_CLOSE,
                expectedVersion
        );
    }

    @Transactional
    public TicketVO assign(
            Long ticketId,
            Long currentUserId,
            AssignTicketCommand command
    ) {
        requireCommandAssigneeId(command);
        validateExpectedVersion(command.getVersion());

        CurrentUser currentUser = requireCurrentUser(
                currentUserId,
                PermissionCodes.TICKET_ASSIGN
        );

        Ticket ticket = findTicket(ticketId);
        validateTicketVersion(ticket, command.getVersion());

        User assignee = userMapper.findById(command.getAssigneeId())
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "被指派用户不存在"
                ));

        if (!Boolean.TRUE.equals(assignee.getEnabled())) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "不能将工单指派给已禁用用户"
            );
        }

        if (!currentUserService.hasPermission(
                assignee.getId(),
                PermissionCodes.TICKET_HANDLE
        )) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "目标用户没有处理工单权限"
            );
        }

        TicketStatus nextStatus = ticketStatusFlow.nextStatus(
                ticket.getStatus(),
                TicketAction.ASSIGN
        );

        LocalDateTime now = LocalDateTime.now();
        Long oldAssigneeId = ticket.getAssigneeId();

        int affectedRows = ticketMapper.updateAssigneeAndStatus(
                ticketId,
                assignee.getId(),
                nextStatus,
                now,
                command.getVersion()
        );
        ensureVersionUpdated(affectedRows);

        saveStatusLog(
                ticketId,
                ticket.getStatus(),
                nextStatus,
                TicketAction.ASSIGN,
                currentUser.getId(),
                now
        );

        TicketAssignLog assignLog = new TicketAssignLog(
                null,
                ticketId,
                oldAssigneeId,
                assignee.getId(),
                currentUser.getId(),
                now
        );
        ticketAssignLogMapper.insert(assignLog);

        ticket.setAssigneeId(assignee.getId());
        ticket.setStatus(nextStatus);
        ticket.setUpdatedAt(now);
        ticket.setVersion(ticket.getVersion() + 1);

        notificationService.createTicketAssignedNotification(
                assignee.getId(),
                ticket
        );

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_ASSIGNED,
                AuditTargetTypes.TICKET,
                ticketId,
                "指派负责人，oldAssigneeId=" + oldAssigneeId
                        + ", newAssigneeId=" + assignee.getId()
        );

        return toVO(ticket);
    }

    public List<TicketAssignLogVO> findAssignLogs(Long ticketId) {
        findTicket(ticketId);
        return ticketAssignLogMapper.findByTicketId(ticketId);
    }

    @Transactional
    public TicketArticleVO linkArticle(
            Long ticketId,
            Long currentUserId,
            LinkKnowledgeArticleCommand command
    ) {
        CurrentUser currentUser = requireCurrentUser(
                currentUserId,
                PermissionCodes.TICKET_HANDLE
        );

        Ticket ticket = findTicket(ticketId);
        validateTicketCanLinkArticle(ticket);

        if (command == null || command.getArticleId() == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "文章 ID 不能为空"
            );
        }

        Long articleId = command.getArticleId();

        KnowledgeArticle article =
                knowledgeArticleService.getPublishedArticleForLink(articleId);

        if (ticketArticleLinkMapper
                .findByTicketIdAndArticleId(ticketId, articleId)
                .isPresent()) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "该工单已引用此知识库文章"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        TicketArticleLink link = new TicketArticleLink(
                null,
                ticketId,
                articleId,
                currentUser.getId(),
                now
        );

        ticketArticleLinkMapper.insert(link);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_ARTICLE_LINKED,
                AuditTargetTypes.TICKET,
                ticketId,
                "引用知识库文章，articleId=" + articleId
        );

        return new TicketArticleVO(
                article.getId(),
                article.getTitle(),
                article.getStatus(),
                article.getCategoryId(),
                currentUser.getId(),
                now
        );
    }

    @Transactional
    public void unlinkArticle(
            Long ticketId,
            Long articleId,
            Long currentUserId
    ) {
        CurrentUser currentUser = requireCurrentUser(
                currentUserId,
                PermissionCodes.TICKET_HANDLE
        );

        Ticket ticket = findTicket(ticketId);
        validateTicketCanLinkArticle(ticket);

        if (articleId == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "文章 ID 不能为空"
            );
        }

        int affectedRows = ticketArticleLinkMapper
                .deleteByTicketIdAndArticleId(ticketId, articleId);

        if (affectedRows == 0) {
            throw new BusinessException(
                    ErrorCode.NOT_FOUND,
                    "工单未引用该知识库文章"
            );
        }

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_ARTICLE_UNLINKED,
                AuditTargetTypes.TICKET,
                ticketId,
                "取消引用知识库文章，articleId=" + articleId
        );
    }

    public List<TicketArticleVO> findLinkedArticles(
            Long ticketId,
            Long currentUserId
    ) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        findTicket(ticketId);

        boolean canViewAllLinkedArticles =
                currentUser.hasPermission(PermissionCodes.TICKET_HANDLE)
                        || currentUser.hasPermission(PermissionCodes.KNOWLEDGE_MANAGE);

        if (canViewAllLinkedArticles) {
            return ticketArticleLinkMapper.findAllArticlesByTicketId(ticketId);
        }

        return ticketArticleLinkMapper
                .findPublishedArticlesByTicketId(ticketId);
    }

    public PageResult<TicketVO> searchTickets(TicketQuery query) {
        if (query == null) {
            query = new TicketQuery();
        }

        normalizeAndValidateQuery(query);

        long total = ticketMapper.count(query);

        List<TicketVO> records = ticketMapper.search(query)
                .stream()
                .map(this::toVO)
                .toList();

        return new PageResult<>(
                records,
                total,
                query.getPage(),
                query.getSize()
        );
    }

    private void normalizeAndValidateQuery(TicketQuery query) {
        if (query.getPage() == null) {
            query.setPage(1);
        }

        if (query.getSize() == null) {
            query.setSize(10);
        }

        if (query.getSortBy() == null || query.getSortBy().trim().isEmpty()) {
            query.setSortBy("updatedAt");
        }

        if (query.getSortDirection() == null
                || query.getSortDirection().trim().isEmpty()) {
            query.setSortDirection("DESC");
        }

        if (query.getPage() < 1) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "页码必须大于等于 1"
            );
        }

        if (query.getSize() < 1 || query.getSize() > 50) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "每页数量必须在 1 到 50 之间"
            );
        }

        validateStatus(query);
        validatePriority(query);
        validateUserId(query.getAssigneeId(), "负责人 ID");
        validateUserId(query.getCreatorId(), "创建人 ID");

        if (query.getKeyword() != null) {
            String keyword = query.getKeyword().trim();
            query.setKeyword(keyword.isEmpty() ? null : keyword);
        }

        query.setSortColumn(resolveSortColumn(query.getSortBy()));
        query.setSortDirection(
                resolveSortDirection(query.getSortDirection())
        );

        query.setOffset((query.getPage() - 1) * query.getSize());
    }

    private void validateStatus(TicketQuery query) {
        if (query.getStatus() == null || query.getStatus().trim().isEmpty()) {
            query.setStatus(null);
            return;
        }

        try {
            TicketStatus status = TicketStatus.valueOf(
                    query.getStatus().trim().toUpperCase()
            );

            query.setStatus(status.name());

        } catch (IllegalArgumentException exception) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "工单状态不正确"
            );
        }
    }

    private void validatePriority(TicketQuery query) {
        if (query.getPriority() == null || query.getPriority().trim().isEmpty()) {
            query.setPriority(null);
            return;
        }

        String priority = query.getPriority().trim().toUpperCase();

        if (!VALID_PRIORITIES.contains(priority)) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "优先级只能是 LOW、MEDIUM 或 HIGH"
            );
        }

        query.setPriority(priority);
    }

    private void validateUserId(Long userId, String fieldName) {
        if (userId != null && userId <= 0) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    fieldName + "必须大于 0"
            );
        }
    }

    private void validateExpectedVersion(Integer version) {
        if (version == null || version < 0) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "版本号不能为空且不能小于 0"
            );
        }
    }

    private void validateTicketVersion(
            Ticket ticket,
            Integer expectedVersion
    ) {
        if (!ticket.getVersion().equals(expectedVersion)) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "工单已被其他操作修改，请刷新后重试"
            );
        }
    }

    private void ensureVersionUpdated(int affectedRows) {
        if (affectedRows == 0) {
            throw new BusinessException(
                    ErrorCode.CONFLICT,
                    "工单已被其他操作修改，请刷新后重试"
            );
        }
    }

    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "createdAt" -> "created_at";
            case "updatedAt" -> "updated_at";
            default -> throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "排序字段只能是 createdAt 或 updatedAt"
            );
        };
    }

    private String resolveSortDirection(String sortDirection) {
        if ("ASC".equalsIgnoreCase(sortDirection)) {
            return "ASC";
        }

        if ("DESC".equalsIgnoreCase(sortDirection)) {
            return "DESC";
        }

        throw new BusinessException(
                ErrorCode.INVALID_REQUEST,
                "排序方向只能是 ASC 或 DESC"
        );
    }

    private void validateTicketCanLinkArticle(Ticket ticket) {
        if (ticket.getStatus() == TicketStatus.CLOSED
                || ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "已关闭或已取消的工单不能引用知识库文章"
            );
        }
    }


    private TicketVO changeStatus(
            Long ticketId,
            Long currentUserId,
            TicketAction action,
            String requiredPermission,
            Integer expectedVersion
    ) {
        CurrentUser currentUser = requireCurrentUser(
                currentUserId,
                requiredPermission
        );

        Ticket ticket = findTicket(ticketId);
        validateExpectedVersion(expectedVersion);
        validateTicketVersion(ticket, expectedVersion);

        TicketStatus nextStatus = ticketStatusFlow.nextStatus(
                ticket.getStatus(),
                action
        );

        LocalDateTime now = LocalDateTime.now();

        int affectedRows = ticketMapper.updateStatus(
                ticketId,
                nextStatus,
                now,
                expectedVersion
        );
        ensureVersionUpdated(affectedRows);

        saveStatusLog(
                ticketId,
                ticket.getStatus(),
                nextStatus,
                action,
                currentUser.getId(),
                now
        );

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_STATUS_CHANGED,
                AuditTargetTypes.TICKET,
                ticketId,
                "状态变化，" + ticket.getStatus() + " -> " + nextStatus
                        + ", action=" + action
        );

        ticket.setStatus(nextStatus);
        ticket.setUpdatedAt(now);
        ticket.setVersion(ticket.getVersion() + 1);

        return toVO(ticket);
    }

    private CurrentUser requireCurrentUser(
            Long currentUserId,
            String permissionCode
    ) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        permissionChecker.requirePermission(currentUser, permissionCode);

        return currentUser;
    }

    private Ticket findTicket(Long ticketId) {
        return ticketMapper.findById(ticketId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "工单不存在"
                ));
    }

    private void saveStatusLog(
            Long ticketId,
            TicketStatus fromStatus,
            TicketStatus toStatus,
            TicketAction action,
            Long operatorId,
            LocalDateTime createdAt
    ) {
        TicketStatusLog log = new TicketStatusLog(
                null,
                ticketId,
                fromStatus,
                toStatus,
                action,
                operatorId,
                createdAt
        );

        ticketStatusLogMapper.insert(log);
    }

    private void validateCreateCommand(CreateTicketCommand command) {
        if (command == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "创建工单参数不能为空"
            );
        }

        if (command.getTitle() == null || command.getTitle().trim().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "工单标题不能为空"
            );
        }

        if (command.getPriority() == null
                || !VALID_PRIORITIES.contains(command.getPriority().trim())) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "优先级只能是 LOW、MEDIUM 或 HIGH"
            );
        }
    }

    private void requireCommandAssigneeId(AssignTicketCommand command) {
        if (command == null || command.getAssigneeId() == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "负责人 ID 不能为空"
            );
        }
    }

    private String generateTicketNo() {
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));

        return "TK-" + time;
    }

    private TicketVO toVO(Ticket ticket) {
        return new TicketVO(
                ticket.getId(),
                ticket.getTicketNo(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                ticket.getCreatorId(),
                ticket.getAssigneeId(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt(),
                ticket.getVersion()
        );
    }

    private void requireCurrentAssignee(
            Ticket ticket,
            CurrentUser currentUser
    ) {
        if (ticket.getAssigneeId() == null
                || !ticket.getAssigneeId().equals(currentUser.getId())) {
            throw new BusinessException(
                    ErrorCode.FORBIDDEN,
                    "只有当前负责人可以处理此工单"
            );
        }
    }

    private TicketVO changeStatusByAssignee(
            Long ticketId,
            Long currentUserId,
            TicketAction action,
            Integer expectedVersion
    ) {
        CurrentUser currentUser = requireCurrentUser(
                currentUserId,
                PermissionCodes.TICKET_HANDLE
        );

        Ticket ticket = findTicket(ticketId);
        validateExpectedVersion(expectedVersion);
        validateTicketVersion(ticket, expectedVersion);

        requireCurrentAssignee(ticket, currentUser);

        TicketStatus nextStatus = ticketStatusFlow.nextStatus(
                ticket.getStatus(),
                action
        );

        LocalDateTime now = LocalDateTime.now();

        int affectedRows = ticketMapper.updateStatus(
                ticketId,
                nextStatus,
                now,
                expectedVersion
        );
        ensureVersionUpdated(affectedRows);

        saveStatusLog(
                ticketId,
                ticket.getStatus(),
                nextStatus,
                action,
                currentUser.getId(),
                now
        );

        auditLogService.record(
                currentUser.getId(),
                AuditActions.TICKET_STATUS_CHANGED,
                AuditTargetTypes.TICKET,
                ticketId,
                "状态变化，" + ticket.getStatus() + " -> " + nextStatus
                        + ", action=" + action
        );

        ticket.setStatus(nextStatus);
        ticket.setUpdatedAt(now);
        ticket.setVersion(ticket.getVersion() + 1);

        return toVO(ticket);
    }
}
