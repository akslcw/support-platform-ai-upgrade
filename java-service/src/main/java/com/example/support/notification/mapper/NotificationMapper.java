package com.example.support.notification.mapper;

import com.example.support.notification.domain.Notification;
import com.example.support.notification.dto.NotificationVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("""
            INSERT INTO notifications (
                receiver_id,
                type,
                title,
                content,
                related_ticket_id,
                read_at,
                created_at
            ) VALUES (
                #{receiverId},
                #{type},
                #{title},
                #{content},
                #{relatedTicketId},
                #{readAt},
                #{createdAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Select("""
            SELECT
                id,
                receiver_id AS receiverId,
                type,
                title,
                content,
                related_ticket_id AS relatedTicketId,
                read_at AS readAt,
                created_at AS createdAt
            FROM notifications
            WHERE receiver_id = #{receiverId}
            ORDER BY created_at DESC, id DESC
            """)
    List<NotificationVO> findByReceiverId(Long receiverId);
}