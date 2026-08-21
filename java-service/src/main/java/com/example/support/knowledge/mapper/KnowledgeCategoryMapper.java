package com.example.support.knowledge.mapper;

import com.example.support.knowledge.domain.KnowledgeCategory;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Optional;

@Mapper
public interface KnowledgeCategoryMapper {

    @Insert("""
            INSERT INTO knowledge_categories (
                name,
                description,
                created_by,
                created_at,
                updated_at
            ) VALUES (
                #{name},
                #{description},
                #{createdBy},
                #{createdAt},
                #{updatedAt}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(KnowledgeCategory category);

    @Select("""
            SELECT
                id,
                name,
                description,
                created_by AS createdBy,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM knowledge_categories
            WHERE id = #{id}
            """)
    Optional<KnowledgeCategory> findById(Long id);

    @Select("""
            SELECT
                id,
                name,
                description,
                created_by AS createdBy,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM knowledge_categories
            WHERE name = #{name}
            """)
    Optional<KnowledgeCategory> findByName(String name);

    @Select("""
            SELECT
                id,
                name,
                description,
                created_by AS createdBy,
                created_at AS createdAt,
                updated_at AS updatedAt
            FROM knowledge_categories
            ORDER BY id ASC
            """)
    List<KnowledgeCategory> findAll();

    @Update("""
            UPDATE knowledge_categories
            SET name = #{name},
                description = #{description},
                updated_at = #{updatedAt}
            WHERE id = #{id}
            """)
    int update(KnowledgeCategory category);
}