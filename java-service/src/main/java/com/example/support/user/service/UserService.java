package com.example.support.user.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.domain.AuditTargetTypes;
import com.example.support.audit.service.AuditLogService;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.user.domain.User;
import com.example.support.user.dto.CreateUserCommand;
import com.example.support.user.dto.UpdateUserCommand;
import com.example.support.user.dto.UserVO;
import com.example.support.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    public UserService(
            UserMapper userMapper,
            AuditLogService auditLogService
    ) {
        this.userMapper = userMapper;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public UserVO createUser(Long currentUserId, CreateUserCommand command) {
        if (command.getUsername() == null || command.getUsername().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "用户名不能为空");
        }

        if (command.getDisplayName() == null || command.getDisplayName().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "显示名称不能为空");
        }

        String username = command.getUsername().trim();
        String displayName = command.getDisplayName().trim();

        if (userMapper.findByUsername(username).isPresent()) {
            throw new BusinessException(ErrorCode.BUSINESS_ERROR, "用户名已存在");
        }

        LocalDateTime now = LocalDateTime.now();

        User user = new User(
                null,
                username,
                displayName,
                true,
                now,
                now
        );

        userMapper.insert(user);

        auditLogService.record(
                currentUserId,
                AuditActions.USER_CREATED,
                AuditTargetTypes.USER,
                user.getId(),
                "创建用户，username=" + user.getUsername()
        );

        return toVO(user);
    }

    @Transactional
    public UserVO updateUser(
            Long id,
            Long currentUserId,
            UpdateUserCommand command
    ) {
        User user = userMapper.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));

        if (command.getDisplayName() == null || command.getDisplayName().trim().isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "显示名称不能为空");
        }

        user.setDisplayName(command.getDisplayName().trim());

        if (command.getEnabled() != null) {
            user.setEnabled(command.getEnabled());
        }

        user.setUpdatedAt(LocalDateTime.now());

        userMapper.update(user);

        auditLogService.record(
                currentUserId,
                AuditActions.USER_UPDATED,
                AuditTargetTypes.USER,
                user.getId(),
                "更新用户，username=" + user.getUsername()
        );

        return toVO(user);
    }

    public UserVO findById(Long id) {
        User user = userMapper.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "用户不存在"));

        return toVO(user);
    }

    public List<UserVO> findAll() {
        return userMapper.findAll()
                .stream()
                .map(this::toVO)
                .toList();
    }

    @Transactional
    public void enableUser(Long id, Long currentUserId) {
        User user = userMapper.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "用户不存在"
                ));

        int affectedRows = userMapper.enable(id);

        auditLogService.record(
                currentUserId,
                AuditActions.USER_ENABLED,
                AuditTargetTypes.USER,
                id,
                "启用用户，username=" + user.getUsername()
        );
    }

    @Transactional
    public void disableUser(Long id, Long currentUserId) {
        User user = userMapper.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "用户不存在"
                ));

        int affectedRows = userMapper.disable(id);

        auditLogService.record(
                currentUserId,
                AuditActions.USER_DISABLED,
                AuditTargetTypes.USER,
                id,
                "禁用用户，username=" + user.getUsername()
        );
    }

    public boolean existsById(Long id) {
        return userMapper.findById(id).isPresent();
    }

    private UserVO toVO(User user) {
        return new UserVO(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEnabled()
        );
    }
}
