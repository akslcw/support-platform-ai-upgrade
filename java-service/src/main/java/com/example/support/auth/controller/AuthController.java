package com.example.support.auth.controller;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.dto.AssignRoleCommand;
import com.example.support.auth.dto.PermissionVO;
import com.example.support.auth.dto.RoleVO;
import com.example.support.auth.service.AuthService;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;

    public AuthController(
            AuthService authService,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker
    ) {
        this.authService = authService;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
    }

    @GetMapping("/api/roles")
    public ApiResponse<List<RoleVO>> findAllRoles() {
        return ApiResponse.success(authService.findAllRoles());
    }

    @GetMapping("/api/permissions")
    public ApiResponse<List<PermissionVO>> findAllPermissions() {
        return ApiResponse.success(authService.findAllPermissions());
    }

    @PostMapping("/api/users/{userId}/roles")
    public ApiResponse<Void> assignRole(
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @PathVariable Long userId,
            @RequestBody AssignRoleCommand command
    ) {
        requireRoleManage(currentUserId);

        command.setUserId(userId);
        authService.assignRole(currentUserId, command);
        return ApiResponse.success();
    }

    @GetMapping("/api/users/{userId}/roles")
    public ApiResponse<List<RoleVO>> findRolesByUserId(@PathVariable Long userId) {
        return ApiResponse.success(authService.findRolesByUserId(userId));
    }

    @GetMapping("/api/users/{userId}/permissions")
    public ApiResponse<List<PermissionVO>> findPermissionsByUserId(@PathVariable Long userId) {
        return ApiResponse.success(authService.findPermissionsByUserId(userId));
    }

    private void requireRoleManage(Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(currentUser, PermissionCodes.ROLE_MANAGE);
    }
}
