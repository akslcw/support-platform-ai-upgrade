package com.example.support.ticket.mapper;

import com.example.support.ticket.domain.TicketRating;
import com.example.support.ticket.dto.TicketRatingQuery;
import com.example.support.ticket.dto.TicketRatingStatisticsVO;
import com.example.support.ticket.dto.TicketRatingVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketRatingMapper {

    @Insert("""
            INSERT INTO ticket_ratings (
                ticket_id, score, comment_content, creator_id, created_at, updated_at
            ) VALUES (
                #{ticketId}, #{score}, #{commentContent}, #{creatorId}, #{createdAt}, #{updatedAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketRating ticketRating);

    @Select("""
            SELECT
                id,
                ticket_id AS ticketId,
                score,
                comment_content AS commentContent,
                creator_id AS creatorId,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM ticket_ratings
            WHERE ticket_id = #{ticketId}
            """)
    TicketRating findByTicketId(Long ticketId);

    @Select("""
            <script>
            SELECT
                id,
                ticket_id AS ticketId,
                score,
                comment_content AS comment,
                creator_id AS creatorId,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM ticket_ratings
            <where>
                <if test="minScore != null">
                    AND score &gt;= #{minScore}
                </if>
                <if test="maxScore != null">
                    AND score &lt;= #{maxScore}
                </if>
                <if test="creatorId != null">
                    AND creator_id = #{creatorId}
                </if>
            </where>
            ORDER BY created_at DESC, id DESC
            LIMIT #{size} OFFSET #{offset}
            </script>
            """)
    List<TicketRatingVO> search(TicketRatingQuery query);

    @Select("""
            <script>
            SELECT COUNT(*)
            FROM ticket_ratings
            <where>
                <if test="minScore != null">
                    AND score &gt;= #{minScore}
                </if>
                <if test="maxScore != null">
                    AND score &lt;= #{maxScore}
                </if>
                <if test="creatorId != null">
                    AND creator_id = #{creatorId}
                </if>
            </where>
            </script>
            """)
    long count(TicketRatingQuery query);

    @Select("""
            SELECT
                COUNT(*) AS totalCount,
                COALESCE(AVG(score), 0) AS averageScore,
                COALESCE(SUM(CASE WHEN score = 1 THEN 1 ELSE 0 END), 0) AS score1Count,
                COALESCE(SUM(CASE WHEN score = 2 THEN 1 ELSE 0 END), 0) AS score2Count,
                COALESCE(SUM(CASE WHEN score = 3 THEN 1 ELSE 0 END), 0) AS score3Count,
                COALESCE(SUM(CASE WHEN score = 4 THEN 1 ELSE 0 END), 0) AS score4Count,
                COALESCE(SUM(CASE WHEN score = 5 THEN 1 ELSE 0 END), 0) AS score5Count
            FROM ticket_ratings
            """)
    TicketRatingStatisticsVO statistics();
}
