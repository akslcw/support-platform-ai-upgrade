package com.example.support.knowledge.service;

import com.example.support.audit.domain.AuditActions;
import com.example.support.audit.domain.AuditTargetTypes;
import com.example.support.audit.service.AuditLogService;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.domain.PermissionCodes;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.knowledge.domain.KnowledgeCategory;
import com.example.support.knowledge.dto.CreateKnowledgeCategoryCommand;
import com.example.support.knowledge.dto.KnowledgeCategoryVO;
import com.example.support.knowledge.dto.UpdateKnowledgeCategoryCommand;
import com.example.support.knowledge.mapper.KnowledgeCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeCategoryService {

    private final KnowledgeCategoryMapper categoryMapper;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;
    private final AuditLogService auditLogService;

    public KnowledgeCategoryService(
            KnowledgeCategoryMapper categoryMapper,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker,
            AuditLogService auditLogService
    ) {
        this.categoryMapper = categoryMapper;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public KnowledgeCategoryVO createCategory(
            Long currentUserId,
            CreateKnowledgeCategoryCommand command
    ) {
        CurrentUser currentUser = requireKnowledgeManage(currentUserId);
        validateCommand(command.getName());

        String name = command.getName().trim();

        if (categoryMapper.findByName(name).isPresent()) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "分类名称已存在"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        KnowledgeCategory category = new KnowledgeCategory(
                null,
                name,
                command.getDescription(),
                currentUser.getId(),
                now,
                now
        );

        categoryMapper.insert(category);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.KNOWLEDGE_CATEGORY_CREATED,
                AuditTargetTypes.KNOWLEDGE_CATEGORY,
                category.getId(),
                "创建分类，name=" + category.getName()
        );
        return toVO(category);
    }

    @Transactional
    public KnowledgeCategoryVO updateCategory(
            Long id,
            Long currentUserId,
            UpdateKnowledgeCategoryCommand command
    ) {
        CurrentUser currentUser = requireKnowledgeManage(currentUserId);
        validateCommand(command.getName());

        KnowledgeCategory category = findCategory(id);
        String name = command.getName().trim();

        categoryMapper.findByName(name).ifPresent(foundCategory -> {
            if (!foundCategory.getId().equals(id)) {
                throw new BusinessException(
                        ErrorCode.BUSINESS_ERROR,
                        "分类名称已存在"
                );
            }
        });

        category.setName(name);
        category.setDescription(command.getDescription());
        category.setUpdatedAt(LocalDateTime.now());

        categoryMapper.update(category);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.KNOWLEDGE_CATEGORY_UPDATED,
                AuditTargetTypes.KNOWLEDGE_CATEGORY,
                category.getId(),
                "更新分类，name=" + category.getName()
        );
        return toVO(category);
    }

    public List<KnowledgeCategoryVO> findAll() {
        return categoryMapper.findAll()
                .stream()
                .map(this::toVO)
                .toList();
    }

    public KnowledgeCategory findCategory(Long id) {
        return categoryMapper.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "知识库分类不存在"
                ));
    }

    private CurrentUser requireKnowledgeManage(Long currentUserId) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        permissionChecker.requirePermission(
                currentUser,
                PermissionCodes.KNOWLEDGE_MANAGE
        );

        return currentUser;
    }

    private void validateCommand(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "分类名称不能为空"
            );
        }
    }

    private KnowledgeCategoryVO toVO(KnowledgeCategory category) {
        return new KnowledgeCategoryVO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedBy(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
