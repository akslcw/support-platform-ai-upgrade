package com.example.support.audit.mapper;

import com.example.support.audit.domain.AuditLog;
import com.example.support.audit.dto.AuditLogQuery;
import com.example.support.audit.dto.AuditLogVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AuditLogMapper {

    @Insert("""
            INSERT INTO audit_logs (
                operator_id,
                action,
                target_type,
                target_id,
                detail,
                created_at
            ) VALUES (
                #{operatorId},
                #{action},
                #{targetType},
                #{targetId},
                #{detail},
                #{createdAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AuditLog auditLog);

    @Select("""
        SELECT COUNT(*)
        FROM audit_logs
        WHERE action = #{action}
          AND target_id = #{targetId}
        """)
    long countByActionAndTargetId(
            @Param("action") String action,
            @Param("targetId") Long targetId
    );

    @Select("""
            <script>
            SELECT
                id,
                operator_id AS operatorId,
                action,
                target_type AS targetType,
                target_id AS targetId,
                detail,
                created_at AS createdAt
            FROM audit_logs
            <where>
                <if test="operatorId != null">
                    AND operator_id = #{operatorId}
                </if>
                <if test="targetType != null">
                    AND target_type = #{targetType}
                </if>
                <if test="targetId != null">
                    AND target_id = #{targetId}
                </if>
                <if test="action != null">
                    AND action = #{action}
                </if>
            </where>
            ORDER BY created_at DESC, id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<AuditLogVO> search(AuditLogQuery query);

    @Select("""
            <script>
            SELECT COUNT(*)
            FROM audit_logs
            <where>
                <if test="operatorId != null">
                    AND operator_id = #{operatorId}
                </if>
                <if test="targetType != null">
                    AND target_type = #{targetType}
                </if>
                <if test="targetId != null">
                    AND target_id = #{targetId}
                </if>
                <if test="action != null">
                    AND action = #{action}
                </if>
            </where>
            </script>
            """)
    long count(AuditLogQuery query);
}
