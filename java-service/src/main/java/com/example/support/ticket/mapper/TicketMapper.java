package com.example.support.ticket.mapper;

import com.example.support.ticket.domain.Ticket;
import com.example.support.ticket.domain.TicketStatus;
import com.example.support.ticket.dto.TicketQuery;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface TicketMapper {

    @Insert("""
            INSERT INTO tickets (
                ticket_no,
                title,
                description,
                status,
                priority,
                creator_id,
                assignee_id,
                created_at,
                updated_at,
                version
            ) VALUES (
                #{ticketNo},
                #{title},
                #{description},
                #{status},
                #{priority},
                #{creatorId},
                #{assigneeId},
                #{createdAt},
                #{updatedAt},
                #{version}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Ticket ticket);

    @Select("""
            SELECT
                id,
                ticket_no AS ticketNo,
                title,
                description,
                status,
                priority,
                creator_id AS creatorId,
                assignee_id AS assigneeId,
                created_at AS createdAt,
                updated_at AS updatedAt,
                version
            FROM tickets
            WHERE id = #{id}
            """)
    Optional<Ticket> findById(Long id);

    @Select("""
            SELECT
                id,
                ticket_no AS ticketNo,
                title,
                description,
                status,
                priority,
                creator_id AS creatorId,
                assignee_id AS assigneeId,
                created_at AS createdAt,
                updated_at AS updatedAt,
                version
            FROM tickets
            ORDER BY id DESC
            """)
    List<Ticket> findAll();

    @Update("""
            UPDATE tickets
            SET status = #{status},
                updated_at = #{updatedAt},
                version = version + 1
            WHERE id = #{id}
              AND version = #{expectedVersion}
            """)
    int updateStatus(
            @Param("id") Long id,
            @Param("status") TicketStatus status,
            @Param("updatedAt") LocalDateTime updatedAt,
            @Param("expectedVersion") Integer expectedVersion
    );

    @Update("""
            UPDATE tickets
            SET assignee_id = #{assigneeId},
                status = #{status},
                updated_at = #{updatedAt},
                version = version + 1
            WHERE id = #{id}
              AND version = #{expectedVersion}
            """)
    int updateAssigneeAndStatus(
            @Param("id") Long id,
            @Param("assigneeId") Long assigneeId,
            @Param("status") TicketStatus status,
            @Param("updatedAt") LocalDateTime updatedAt,
            @Param("expectedVersion") Integer expectedVersion
    );

    @Select("""
        <script>
        SELECT
            id,
            ticket_no AS ticketNo,
            title,
            description,
            status,
            priority,
            creator_id AS creatorId,
            assignee_id AS assigneeId,
            created_at AS createdAt,
            updated_at AS updatedAt,
            version
        FROM tickets
        <where>
            <if test="status != null">
                AND status = #{status}
            </if>
            <if test="priority != null">
                AND priority = #{priority}
            </if>
            <if test="assigneeId != null">
                AND assignee_id = #{assigneeId}
            </if>
            <if test="creatorId != null">
                AND creator_id = #{creatorId}
            </if>
            <if test="keyword != null">
                AND (
                    ticket_no LIKE CONCAT('%', #{keyword}, '%')
                    OR title LIKE CONCAT('%', #{keyword}, '%')
                    OR description LIKE CONCAT('%', #{keyword}, '%')
                )
            </if>
        </where>
        ORDER BY ${sortColumn} ${sortDirection}
        LIMIT #{size} OFFSET #{offset}
        </script>
        """)
    List<Ticket> search(TicketQuery query);

    @Select("""
        <script>
        SELECT COUNT(*)
        FROM tickets
        <where>
            <if test="status != null">
                AND status = #{status}
            </if>
            <if test="priority != null">
                AND priority = #{priority}
            </if>
            <if test="assigneeId != null">
                AND assignee_id = #{assigneeId}
            </if>
            <if test="creatorId != null">
                AND creator_id = #{creatorId}
            </if>
            <if test="keyword != null">
                AND (
                    ticket_no LIKE CONCAT('%', #{keyword}, '%')
                    OR title LIKE CONCAT('%', #{keyword}, '%')
                    OR description LIKE CONCAT('%', #{keyword}, '%')
                )
            </if>
        </where>
        </script>
        """)
    long count(TicketQuery query);
}
