package com.example.support.ticket.mapper;

import com.example.support.ticket.domain.TicketArticleLink;
import com.example.support.ticket.dto.TicketArticleVO;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TicketArticleLinkMapper {

    @Insert("""
            INSERT INTO ticket_article_links (
                ticket_id,
                article_id,
                linked_by,
                created_at
            ) VALUES (
                #{ticketId},
                #{articleId},
                #{linkedBy},
                #{createdAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketArticleLink link);

    @Select("""
            SELECT
                id,
                ticket_id AS ticketId,
                article_id AS articleId,
                linked_by AS linkedBy,
                created_at AS createdAt
            FROM ticket_article_links
            WHERE ticket_id = #{ticketId}
              AND article_id = #{articleId}
            """)
    Optional<TicketArticleLink> findByTicketIdAndArticleId(
            @Param("ticketId") Long ticketId,
            @Param("articleId") Long articleId
    );

    @Delete("""
            DELETE FROM ticket_article_links
            WHERE ticket_id = #{ticketId}
              AND article_id = #{articleId}
            """)
    int deleteByTicketIdAndArticleId(
            @Param("ticketId") Long ticketId,
            @Param("articleId") Long articleId
    );

    @Select("""
            SELECT
                ka.id AS articleId,
                ka.title,
                ka.status,
                ka.category_id AS categoryId,
                tal.linked_by AS linkedBy,
                tal.created_at AS linkedAt
            FROM ticket_article_links tal
            JOIN knowledge_articles ka ON ka.id = tal.article_id
            WHERE tal.ticket_id = #{ticketId}
            ORDER BY tal.created_at ASC, tal.id ASC
            """)
    List<TicketArticleVO> findAllArticlesByTicketId(Long ticketId);

    @Select("""
        SELECT
            ka.id AS articleId,
            ka.title,
            ka.status,
            ka.category_id AS categoryId,
            tal.linked_by AS linkedBy,
            tal.created_at AS linkedAt
        FROM ticket_article_links tal
        JOIN knowledge_articles ka ON ka.id = tal.article_id
        WHERE tal.ticket_id = #{ticketId}
          AND ka.status = 'PUBLISHED'
        ORDER BY tal.created_at ASC, tal.id ASC
        """)
    List<TicketArticleVO> findPublishedArticlesByTicketId(Long ticketId);
}
