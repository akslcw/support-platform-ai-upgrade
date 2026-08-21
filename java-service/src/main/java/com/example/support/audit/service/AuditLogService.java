package com.example.support.audit.service;

import com.example.support.audit.domain.AuditLog;
import com.example.support.audit.dto.AuditLogQuery;
import com.example.support.audit.dto.AuditLogVO;
import com.example.support.audit.mapper.AuditLogMapper;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.common.pagination.PageResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogService {

    private final AuditLogMapper auditLogMapper;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;

    public AuditLogService(
            AuditLogMapper auditLogMapper,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker
    ) {
        this.auditLogMapper = auditLogMapper;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
    }

    public void record(
            Long operatorId,
            String action,
            String targetType,
            Long targetId,
            String detail
    ) {
        AuditLog auditLog = new AuditLog(
                null,
                operatorId,
                action,
                targetType,
                targetId,
                detail,
                LocalDateTime.now()
        );

        auditLogMapper.insert(auditLog);
    }

    public PageResult<AuditLogVO> search(
            Long currentUserId,
            AuditLogQuery query
    ) {
        requireAuditView(currentUserId);

        if (query == null) {
            query = new AuditLogQuery();
        }

        normalizeAndValidateQuery(query);

        long total = auditLogMapper.count(query);
        List<AuditLogVO> records = auditLogMapper.search(query);

        return new PageResult<>(
                records,
                total,
                query.getPage(),
                query.getSize()
        );
    }

    private void requireAuditView(Long currentUserId) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(
                currentUser,
                PermissionCodes.AUDIT_VIEW
        );
    }

    private void normalizeAndValidateQuery(AuditLogQuery query) {
        if (query.getPage() == null) {
            query.setPage(1);
        }

        if (query.getSize() == null) {
            query.setSize(10);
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

        if (query.getOperatorId() != null && query.getOperatorId() <= 0
                || query.getTargetId() != null && query.getTargetId() <= 0) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "用户 ID 和目标 ID 必须大于 0"
            );
        }

        query.setTargetType(trimToNull(query.getTargetType()));
        query.setAction(trimToNull(query.getAction()));
        query.setOffset((query.getPage() - 1) * query.getSize());
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
