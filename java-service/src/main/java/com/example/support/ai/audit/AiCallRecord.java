package com.example.support.ai.audit;

import java.time.LocalDateTime;

public class AiCallRecord {
    private Long id; private String traceId; private String feature; private String outcome; private String resultKind;
    private Long ticketId; private Long requestedByUserId; private Long durationMs; private Integer upstreamStatus;
    private String failureType; private String resultMetadata; private LocalDateTime createdAt;
    public AiCallRecord() {}
    public AiCallRecord(Long id, String traceId, String feature, String outcome, String resultKind, Long ticketId,
                        Long requestedByUserId, Long durationMs, Integer upstreamStatus, String failureType,
                        String resultMetadata, LocalDateTime createdAt) {
        this.id=id; this.traceId=traceId; this.feature=feature; this.outcome=outcome; this.resultKind=resultKind;
        this.ticketId=ticketId; this.requestedByUserId=requestedByUserId; this.durationMs=durationMs; this.upstreamStatus=upstreamStatus;
        this.failureType=failureType; this.resultMetadata=resultMetadata; this.createdAt=createdAt;
    }
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getTraceId(){return traceId;} public String getFeature(){return feature;} public String getOutcome(){return outcome;} public String getResultKind(){return resultKind;}
    public Long getTicketId(){return ticketId;} public Long getRequestedByUserId(){return requestedByUserId;} public Long getDurationMs(){return durationMs;} public Integer getUpstreamStatus(){return upstreamStatus;}
    public String getFailureType(){return failureType;} public String getResultMetadata(){return resultMetadata;} public LocalDateTime getCreatedAt(){return createdAt;}
}
