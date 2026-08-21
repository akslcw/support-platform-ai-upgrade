package com.example.support.user.mapper;

import com.example.support.user.domain.User;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;
@Mapper
public interface UserMapper {

    @Insert("""
            INSERT INTO users (username, display_name, enabled, created_at, updated_at)
            VALUES (#{username}, #{displayName}, #{enabled}, #{createdAt}, #{updatedAt})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);

    @Update("""
        UPDATE users
        SET display_name = #{displayName},
            enabled = #{enabled},
            updated_at = #{updatedAt}
        WHERE id = #{id}
        """)
    int update(User user);

    @Select("""
            SELECT id, username, display_name AS displayName, enabled, created_at AS createdAt, updated_at AS updatedAt
            FROM users
            WHERE id = #{id}
            """)
    Optional<User> findById(Long id);

    @Select("""
            SELECT id, username, display_name AS displayName, enabled, created_at AS createdAt, updated_at AS updatedAt
            FROM users
            ORDER BY id
            """)
    List<User> findAll();

    @Update("""
            UPDATE users
            SET enabled = TRUE, updated_at = NOW()
            WHERE id = #{id}
            """)
    int enable(Long id);

    @Update("""
            UPDATE users
            SET enabled = FALSE, updated_at = NOW()
            WHERE id = #{id}
            """)
    int disable(Long id);

    @Select("""
            SELECT id, username, display_name AS displayName, enabled, created_at AS createdAt, updated_at AS updatedAt
            FROM users
            WHERE username = #{username}
            """)
    Optional<User> findByUsername(String username);
}