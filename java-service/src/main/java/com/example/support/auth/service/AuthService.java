package com.example.support.auth.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.domain.AuditTargetTypes;
import com.example.support.audit.service.AuditLogService;
import com.example.support.auth.dto.AssignRoleCommand;
import com.example.support.auth.dto.PermissionVO;
import com.example.support.auth.dto.RoleVO;
import com.example.support.auth.mapper.PermissionMapper;
import com.example.support.auth.mapper.RoleMapper;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final UserService userService;
    private final AuditLogService auditLogService;

    public AuthService(
            RoleMapper roleMapper,
            PermissionMapper permissionMapper,
            UserService userService,
            AuditLogService auditLogService
    ) {
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.userService = userService;
        this.auditLogService = auditLogService;
    }

    public List<RoleVO> findAllRoles() {
        return roleMapper.findAll();
    }

    public List<PermissionVO> findAllPermissions() {
        return permissionMapper.findAll();
    }

    @Transactional
    public void assignRole(Long currentUserId, AssignRoleCommand command) {
        if (command.getUserId() == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "用户 ID 不能为空");
        }

        if (command.getRoleId() == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "角色 ID 不能为空");
        }

        if (!userService.existsById(command.getUserId())) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }

        RoleVO role = roleMapper.findById(command.getRoleId());

        if (role == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "角色不存在");
        }

        int count = roleMapper.countUserRole(command.getUserId(), command.getRoleId());

        if (count > 0) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "用户已经拥有该角色");
        }

        roleMapper.assignRoleToUser(command.getUserId(), command.getRoleId());

        auditLogService.record(
                currentUserId,
                AuditActions.USER_ROLE_ASSIGNED,
                AuditTargetTypes.USER,
                command.getUserId(),
                "分配角色，roleId=" + command.getRoleId()
        );
    }

    public List<RoleVO> findRolesByUserId(Long userId) {
        if (!userService.existsById(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }

        return roleMapper.findRolesByUserId(userId);
    }

    public List<PermissionVO> findPermissionsByUserId(Long userId) {
        if (!userService.existsById(userId)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "用户不存在");
        }

        return permissionMapper.findPermissionsByUserId(userId);
    }
}
