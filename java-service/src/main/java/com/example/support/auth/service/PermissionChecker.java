package com.example.support.auth.service;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import org.springframework.stereotype.Service;

@Service
public class PermissionChecker {

    public void requirePermission(CurrentUser currentUser, String permissionCode) {
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "当前用户不能为空");
        }

        if (permissionCode == null || permissionCode.trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "权限编码不能为空");
        }

        if (!currentUser.hasPermission(permissionCode)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "没有权限执行该操作");
        }
    }
}