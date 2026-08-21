package com.example.support.auth.mapper;

import com.example.support.auth.dto.RoleVO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoleMapper {

    @Select("""
            SELECT id, code, name
            FROM roles
            ORDER BY id
            """)
    List<RoleVO> findAll();

    @Insert("""
            INSERT INTO user_roles (user_id, role_id)
            VALUES (#{userId}, #{roleId})
            """)
    int assignRoleToUser(
            @Param("userId") Long userId,
            @Param("roleId") Long roleId);

    @Select("""
            SELECT r.id, r.code, r.name
            FROM roles r
            JOIN user_roles ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId}
            ORDER BY r.id
            """)
    List<RoleVO> findRolesByUserId(Long userId);

    @Select("""
        SELECT r.id, r.code, r.name
        FROM roles r
        WHERE r.id = #{id}
        """)
    RoleVO findById(Long id);

    @Select("""
        SELECT COUNT(*)
        FROM user_roles
        WHERE user_id = #{userId}
          AND role_id = #{roleId}
        """)
    int countUserRole(
            @Param("userId") Long userId,
            @Param("roleId") Long roleId);
}
