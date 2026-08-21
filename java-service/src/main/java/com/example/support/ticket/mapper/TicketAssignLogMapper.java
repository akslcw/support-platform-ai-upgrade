package com.example.support.ticket.mapper;

import com.example.support.ticket.domain.TicketAssignLog;
import com.example.support.ticket.dto.TicketAssignLogVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketAssignLogMapper {

    @Insert("""
            INSERT INTO ticket_assign_logs (
                ticket_id,
                old_assignee_id,
                new_assignee_id,
                operator_id,
                created_at
            ) VALUES (
                #{ticketId},
                #{oldAssigneeId},
                #{newAssigneeId},
                #{operatorId},
                #{createdAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketAssignLog log);

    @Select("""
            SELECT
                id,
                ticket_id AS ticketId,
                old_assignee_id AS oldAssigneeId,
                new_assignee_id AS newAssigneeId,
                operator_id AS operatorId,
                created_at AS createdAt
            FROM ticket_assign_logs
            WHERE ticket_id = #{ticketId}
            ORDER BY id ASC
            """)
    List<TicketAssignLogVO> findByTicketId(Long ticketId);
}