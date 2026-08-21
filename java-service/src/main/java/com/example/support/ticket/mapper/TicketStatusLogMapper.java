package com.example.support.ticket.mapper;

import com.example.support.ticket.domain.TicketStatusLog;
import com.example.support.ticket.dto.TicketStatusLogVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TicketStatusLogMapper {

    @Insert("""
            INSERT INTO ticket_status_logs (
                ticket_id,
                from_status,
                to_status,
                action,
                operator_id,
                created_at
            ) VALUES (
                #{ticketId},
                #{fromStatus},
                #{toStatus},
                #{action},
                #{operatorId},
                #{createdAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketStatusLog log);

    @Select("""
            SELECT
                id,
                ticket_id AS ticketId,
                from_status AS fromStatus,
                to_status AS toStatus,
                action,
                operator_id AS operatorId,
                created_at AS createdAt
            FROM ticket_status_logs
            WHERE ticket_id = #{ticketId}
            ORDER BY id ASC
            """)
    List<TicketStatusLogVO> findByTicketId(Long ticketId);
}