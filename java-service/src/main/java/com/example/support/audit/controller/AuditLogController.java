package com.example.support.audit.controller;

import com.example.support.audit.dto.AuditLogQuery;
import com.example.support.audit.dto.AuditLogVO;
import com.example.support.audit.service.AuditLogService;
import com.example.support.common.pagination.PageResult;
import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public ApiResponse<PageResult<AuditLogVO>> search(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            AuditLogQuery query
    ) {
        return ApiResponse.success(
                auditLogService.search(currentUserId, query)
        );
    }
}
