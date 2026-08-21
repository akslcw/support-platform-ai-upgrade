package com.example.support.ai.audit;

import java.time.LocalDateTime;

public record AiCallRecordVO(Long id, String traceId, String feature, String outcome, String resultKind,
                             Long ticketId, Long requestedByUserId, Long durationMs, Integer upstreamStatus,
                             String failureType, String resultMetadata, LocalDateTime createdAt) {}
