package com.example.support.user.controller;

import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.response.ApiResponse;
import com.example.support.user.dto.CreateUserCommand;
import com.example.support.user.dto.UpdateUserCommand;
import com.example.support.user.dto.UserVO;
import com.example.support.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;


    public UserController(UserService userService,
                          CurrentUserService currentUserService,
                          PermissionChecker permissionChecker) {
        this.userService = userService;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
    }

    @GetMapping
    public ApiResponse<List<UserVO>> findAll() {
        return ApiResponse.success(userService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<UserVO> findById(@PathVariable Long id) {
        return ApiResponse.success(userService.findById(id));
    }

    @PostMapping
    public ApiResponse<UserVO> create(
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @RequestBody CreateUserCommand command) {
        requireUserManage(currentUserId);
        return ApiResponse.success(userService.createUser(currentUserId, command));
    }

    @PutMapping("/{id}")
    public ApiResponse<UserVO> update(
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @PathVariable Long id,
            @RequestBody UpdateUserCommand command
    ) {
        requireUserManage(currentUserId);
        return ApiResponse.success(userService.updateUser(id, currentUserId, command));
    }

    @PostMapping("/{id}/enable")
    public ApiResponse<Void> enable(
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @PathVariable Long id) {
        requireUserManage(currentUserId);
        userService.enableUser(id, currentUserId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/disable")
    public ApiResponse<Void> disable(
            @RequestHeader(value = "X-User-Id", required = false) Long currentUserId,
            @PathVariable Long id) {
        requireUserManage(currentUserId);
        userService.disableUser(id, currentUserId);
        return ApiResponse.success();
    }

    private void requireUserManage(Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        permissionChecker.requirePermission(currentUser, PermissionCodes.USER_MANAGE);
    }
}
