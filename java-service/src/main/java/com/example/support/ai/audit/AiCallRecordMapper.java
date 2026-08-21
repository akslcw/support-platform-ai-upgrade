package com.example.support.ai.audit;

import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AiCallRecordMapper {
    @Insert("INSERT INTO ai_call_records(trace_id,feature,outcome,result_kind,ticket_id,requested_by_user_id,duration_ms,upstream_status,failure_type,result_metadata,created_at) VALUES(#{traceId},#{feature},#{outcome},#{resultKind},#{ticketId},#{requestedByUserId},#{durationMs},#{upstreamStatus},#{failureType},#{resultMetadata},#{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id") int insert(AiCallRecord record);

    @Select("SELECT id,trace_id AS traceId,feature,outcome,result_kind AS resultKind,ticket_id AS ticketId,requested_by_user_id AS requestedByUserId,duration_ms AS durationMs,upstream_status AS upstreamStatus,failure_type AS failureType,result_metadata AS resultMetadata,created_at AS createdAt FROM ai_call_records WHERE ticket_id=#{ticketId} ORDER BY created_at DESC,id DESC LIMIT #{size} OFFSET #{offset}")
    List<AiCallRecordVO> findByTicket(@Param("ticketId") Long ticketId, @Param("size") int size, @Param("offset") int offset);
    @Select("SELECT COUNT(*) FROM ai_call_records WHERE ticket_id=#{ticketId}") long countByTicket(@Param("ticketId") Long ticketId);
}
