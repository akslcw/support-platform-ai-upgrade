package com.example.support.ai.audit;

import com.example.support.ai.AiServiceException;
import com.example.support.common.web.TraceIdSupport;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.common.pagination.PageResult;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger; import org.slf4j.LoggerFactory; import org.slf4j.MDC;
import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Propagation; import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime; import java.util.Map;

@Service
public class AiCallRecordService {
    private static final Logger log= LoggerFactory.getLogger(AiCallRecordService.class);
    private final AiCallRecordMapper mapper; private final ObjectMapper objectMapper; private final CurrentUserService users; private final PermissionChecker permissions;
    public AiCallRecordService(AiCallRecordMapper mapper,ObjectMapper objectMapper,CurrentUserService users,PermissionChecker permissions){this.mapper=mapper;this.objectMapper=objectMapper;this.users=users;this.permissions=permissions;}

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(Long ticketId, Long userId, String feature, String outcome, String resultKind, long durationMs,
                       Integer upstreamStatus, String failureType, Map<String,Object> metadata) {
        try {
            if (durationMs < 0 || feature == null || outcome == null || resultKind == null) throw new IllegalArgumentException("invalid audit fields");
            if ("FAILURE".equals(outcome) && !"NONE".equals(resultKind)) throw new IllegalArgumentException("failure result kind must be NONE");
            if ("SUCCESS".equals(outcome) && failureType != null) throw new IllegalArgumentException("success failure type must be empty");
            String json = metadata == null ? null : objectMapper.writeValueAsString(metadata);
            if (json != null && json.length() > 1000) throw new IllegalArgumentException("audit metadata too long");
            mapper.insert(new AiCallRecord(null, resolveTraceId(), feature, outcome, resultKind, ticketId, userId, durationMs, upstreamStatus, failureType, json, LocalDateTime.now()));
        } catch (Exception error) {
            log.warn("auditRecordFailed=true traceId={} exceptionType={}", resolveTraceId(), error.getClass().getSimpleName());
        }
    }

    public PageResult<AiCallRecordVO> findByTicket(Long ticketId, Long currentUserId, Integer page, Integer size) {
        CurrentUser user=users.loadCurrentUser(currentUserId); permissions.requirePermission(user, PermissionCodes.AUDIT_VIEW);
        if(page==null)page=0; if(size==null)size=20; if(page<0||size<1||size>100) throw new BusinessException(ErrorCode.INVALID_REQUEST,"分页参数不正确");
        long total=mapper.countByTicket(ticketId); return new PageResult<>(mapper.findByTicket(ticketId,size,page*size),total,page,size);
    }
    private String resolveTraceId(){String id=MDC.get("traceId"); return TraceIdSupport.isValid(id)?id:"unknown";}
}
