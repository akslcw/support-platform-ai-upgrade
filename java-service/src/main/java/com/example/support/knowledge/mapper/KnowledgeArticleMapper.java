package com.example.support.knowledge.mapper;

import com.example.support.knowledge.domain.KnowledgeArticle;
import com.example.support.knowledge.domain.KnowledgeArticleStatus;
import com.example.support.knowledge.dto.KnowledgeArticleQuery;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Mapper
public interface KnowledgeArticleMapper {

    @Insert("""
            INSERT INTO knowledge_articles (
                title, content, status, category_id,
                creator_id, published_by, published_at,
                created_at, updated_at
            ) VALUES (
                #{title}, #{content}, #{status}, #{categoryId},
                #{creatorId}, #{publishedBy}, #{publishedAt},
                #{createdAt}, #{updatedAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(KnowledgeArticle article);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE id = #{id}
            """)
    Optional<KnowledgeArticle> findById(Long id);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE id = #{id}
              AND status = 'PUBLISHED'
            """)
    Optional<KnowledgeArticle> findPublishedById(Long id);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE title = #{title}
            """)
    Optional<KnowledgeArticle> findByTitle(String title);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            ORDER BY updated_at DESC, id DESC
            """)
    List<KnowledgeArticle> findAll();

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE status = 'PUBLISHED'
            ORDER BY updated_at DESC, id DESC
            """)
    List<KnowledgeArticle> findAllPublished();

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE category_id = #{categoryId}
            ORDER BY updated_at DESC, id DESC
            """)
    List<KnowledgeArticle> findByCategoryId(Long categoryId);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE category_id = #{categoryId}
              AND status = 'PUBLISHED'
            ORDER BY updated_at DESC, id DESC
            """)
    List<KnowledgeArticle> findPublishedByCategoryId(Long categoryId);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE title LIKE CONCAT('%', #{keyword}, '%')
               OR content LIKE CONCAT('%', #{keyword}, '%')
            ORDER BY updated_at DESC, id DESC
            """)
    List<KnowledgeArticle> searchAll(String keyword);

    @Select("""
            SELECT id, title, content, status,
                   category_id AS categoryId,
                   creator_id AS creatorId,
                   published_by AS publishedBy,
                   published_at AS publishedAt,
                   created_at AS createdAt,
                   updated_at AS updatedAt
            FROM knowledge_articles
            WHERE status = 'PUBLISHED'
              AND (
                  title LIKE CONCAT('%', #{keyword}, '%')
                  OR content LIKE CONCAT('%', #{keyword}, '%')
              )
            ORDER BY updated_at DESC, id DESC
            """)
    List<KnowledgeArticle> searchPublished(String keyword);

    @Update("""
            UPDATE knowledge_articles
            SET title = #{title},
                content = #{content},
                category_id = #{categoryId},
                updated_at = #{updatedAt}
            WHERE id = #{id}
            """)
    int update(KnowledgeArticle article);

    @Update("""
            UPDATE knowledge_articles
            SET status = #{status},
                published_by = #{publishedBy},
                published_at = #{publishedAt},
                updated_at = #{updatedAt}
            WHERE id = #{id}
            """)
    int updatePublishStatus(
            @Param("id") Long id,
            @Param("status") KnowledgeArticleStatus status,
            @Param("publishedBy") Long publishedBy,
            @Param("publishedAt") LocalDateTime publishedAt,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    @Update("""
            UPDATE knowledge_articles
            SET status = #{status},
                updated_at = #{updatedAt}
            WHERE id = #{id}
            """)
    int updateOfflineStatus(
            @Param("id") Long id,
            @Param("status") KnowledgeArticleStatus status,
            @Param("updatedAt") LocalDateTime updatedAt
    );

    @Select("""
        <script>
        SELECT
            id,
            title,
            content,
            status,
            category_id AS categoryId,
            creator_id AS creatorId,
            published_by AS publishedBy,
            published_at AS publishedAt,
            created_at AS createdAt,
            updated_at AS updatedAt
        FROM knowledge_articles
        <where>
            <if test="categoryId != null">
                AND category_id = #{categoryId}
            </if>
            <if test="keyword != null">
                AND (
                    title LIKE CONCAT('%', #{keyword}, '%')
                    OR content LIKE CONCAT('%', #{keyword}, '%')
                )
            </if>
            <if test="status != null">
                AND status = #{status}
            </if>
        </where>
        ORDER BY ${sortColumn} ${sortDirection}
        LIMIT #{size} OFFSET #{offset}
        </script>
        """)
    List<KnowledgeArticle> search(KnowledgeArticleQuery query);

    @Select("""
        <script>
        SELECT COUNT(*)
        FROM knowledge_articles
        <where>
            <if test="categoryId != null">
                AND category_id = #{categoryId}
            </if>
            <if test="keyword != null">
                AND (
                    title LIKE CONCAT('%', #{keyword}, '%')
                    OR content LIKE CONCAT('%', #{keyword}, '%')
                )
            </if>
            <if test="status != null">
                AND status = #{status}
            </if>
        </where>
        </script>
        """)
    long count(KnowledgeArticleQuery query);
}