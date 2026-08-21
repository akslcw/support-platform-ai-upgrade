package com.example.support.auth.mapper;

import com.example.support.auth.dto.PermissionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface PermissionMapper {

    @Select("""
            SELECT id, code, name
            FROM permissions
            ORDER BY id
            """)
    List<PermissionVO> findAll();

    @Select("""
            SELECT DISTINCT p.id, p.code, p.name
            FROM permissions p
            JOIN role_permissions rp ON rp.permission_id = p.id
            JOIN user_roles ur ON ur.role_id = rp.role_id
            WHERE ur.user_id = #{userId}
            ORDER BY p.id
            """)
    List<PermissionVO> findPermissionsByUserId(Long userId);
}