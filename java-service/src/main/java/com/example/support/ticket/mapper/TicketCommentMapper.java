package com.example.support.ticket.mapper;

import com.example.support.ticket.domain.TicketComment;
import com.example.support.ticket.dto.TicketCommentVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketCommentMapper {

    @Insert("""
            INSERT INTO ticket_comments (
                ticket_id,
                content,
                internal_note,
                creator_id,
                created_at,
                updated_at
            ) VALUES (
                #{ticketId},
                #{content},
                #{internalNote},
                #{creatorId},
                #{createdAt},
                #{updatedAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketComment comment);

    @Select("""
            SELECT
                id,
                ticket_id AS ticketId,
                content,
                internal_note AS internalNote,
                creator_id AS creatorId,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM ticket_comments
            WHERE ticket_id = #{ticketId}
            ORDER BY created_at ASC, id ASC
            """)
    List<TicketCommentVO> findAllByTicketId(Long ticketId);

    @Select("""
            SELECT
                id,
                ticket_id AS ticketId,
                content,
                internal_note AS internalNote,
                creator_id AS creatorId,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM ticket_comments
            WHERE ticket_id = #{ticketId}
              AND internal_note = FALSE
            ORDER BY created_at ASC, id ASC
            """)
    List<TicketCommentVO> findVisibleByTicketId(Long ticketId);
}