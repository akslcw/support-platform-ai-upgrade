package com.example.support.ai.audit;

import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AiCallRecordServiceTest {
    @Test
    void writesOnlyWhitelistedMetadataAndLimitsLength() throws Exception {
        AiCallRecordMapper mapper = mock(AiCallRecordMapper.class);
        AiCallRecordService service = new AiCallRecordService(mapper, new ObjectMapper(), mock(CurrentUserService.class), mock(PermissionChecker.class));
        service.record(3L, 2L, "SUMMARY", "SUCCESS", "SUMMARY", 12, 200, null, Map.of("summaryLength", 78, "keyPointCount", 3));
        verify(mapper).insert(argThat(record -> record.getResultMetadata().contains("summaryLength") && !record.getResultMetadata().contains("工单正文")));
        service.record(3L, 2L, "SUMMARY", "SUCCESS", "SUMMARY", 12, null, null, Map.of("body", "x".repeat(1200)));
        verify(mapper, times(1)).insert(any(AiCallRecord.class));
    }

    @Test
    void auditWriteFailureDoesNotEscapeToAiCaller() {
        AiCallRecordMapper mapper = mock(AiCallRecordMapper.class);
        when(mapper.insert(any())).thenThrow(new RuntimeException("db down"));
        AiCallRecordService service = new AiCallRecordService(mapper, new ObjectMapper(), mock(CurrentUserService.class), mock(PermissionChecker.class));
        service.record(3L, 2L, "SUMMARY", "SUCCESS", "SUMMARY", 12, 200, null, Map.of("summaryLength", 1));
        verify(mapper).insert(any(AiCallRecord.class));
    }
}
