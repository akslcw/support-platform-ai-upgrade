package com.example.support.auth.service;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.dto.PermissionVO;
import com.example.support.auth.mapper.PermissionMapper;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.user.domain.User;
import com.example.support.user.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CurrentUserService {

    private final UserMapper userMapper;
    private final PermissionMapper permissionMapper;

    public CurrentUserService(
            UserMapper userMapper,
            PermissionMapper permissionMapper
    ) {
        this.userMapper = userMapper;
        this.permissionMapper = permissionMapper;
    }

    public CurrentUser loadCurrentUser(Long userId) {
        if (userId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "当前用户不能为空");
        }

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "当前用户不存在"));

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "当前用户已被禁用");
        }

        List<String> permissions = permissionMapper.findPermissionsByUserId(userId)
                .stream()
                .map(PermissionVO::getCode)
                .toList();

        return new CurrentUser(
                user.getId(),
                user.getUsername(),
                user.getEnabled(),
                permissions
        );
    }

    public boolean hasPermission(Long userId, String permissionCode) {
        if (userId == null || permissionCode == null || permissionCode.trim().isEmpty()) {
            return false;
        }

        User user = userMapper.findById(userId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "用户不存在"
                ));

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            return false;
        }

        return permissionMapper.findPermissionsByUserId(userId)
                .stream()
                .anyMatch(permission -> permissionCode.equals(permission.getCode()));
    }
}