package com.example.support.statistics.mapper;

import com.example.support.statistics.dto.AssigneeOpenTicketCountVO;
import com.example.support.statistics.dto.HighPriorityPendingTicketVO;
import com.example.support.statistics.dto.KnowledgeArticleCountVO;
import com.example.support.statistics.dto.TicketStatusCountVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface StatisticsMapper {

    @Select("""
            SELECT
                status,
                COUNT(*) AS count
            FROM tickets
            GROUP BY status
            ORDER BY status
            """)
    List<TicketStatusCountVO> countTicketsByStatus();

    @Select("""
            SELECT
                u.id AS assigneeId,
                u.display_name AS assigneeName,
                COUNT(t.id) AS count
            FROM tickets t
            JOIN users u ON u.id = t.assignee_id
            WHERE t.assignee_id IS NOT NULL
              AND t.status NOT IN ('CLOSED', 'CANCELLED')
            GROUP BY u.id, u.display_name
            ORDER BY count DESC, u.id ASC
            """)
    List<AssigneeOpenTicketCountVO> countOpenTicketsByAssignee();

    @Select("""
            SELECT COUNT(*)
            FROM tickets
            WHERE created_at >= #{start}
              AND created_at < #{end}
            """)
    long countTicketsCreatedBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Select("""
            SELECT
                status,
                COUNT(*) AS count
            FROM knowledge_articles
            GROUP BY status
            ORDER BY status
            """)
    List<KnowledgeArticleCountVO> countKnowledgeArticlesByStatus();

    @Select("""
            SELECT
                id,
                ticket_no AS ticketNo,
                title,
                status,
                priority,
                creator_id AS creatorId,
                assignee_id AS assigneeId,
                created_at AS createdAt
            FROM tickets
            WHERE priority = 'HIGH'
              AND status NOT IN ('CLOSED', 'CANCELLED', 'RESOLVED')
            ORDER BY created_at ASC, id ASC
            LIMIT 20
            """)
    List<HighPriorityPendingTicketVO> findHighPriorityPendingTickets();
}