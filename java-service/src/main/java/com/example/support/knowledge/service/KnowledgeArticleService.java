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
import com.example.support.common.pagination.PageResult;
import com.example.support.knowledge.domain.KnowledgeArticle;
import com.example.support.knowledge.domain.KnowledgeArticleStatus;
import com.example.support.knowledge.dto.CreateKnowledgeArticleCommand;
import com.example.support.knowledge.dto.KnowledgeArticleQuery;
import com.example.support.knowledge.dto.KnowledgeArticleVO;
import com.example.support.knowledge.dto.UpdateKnowledgeArticleCommand;
import com.example.support.knowledge.mapper.KnowledgeArticleMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KnowledgeArticleService {

    private final KnowledgeArticleMapper articleMapper;
    private final KnowledgeCategoryService categoryService;
    private final CurrentUserService currentUserService;
    private final PermissionChecker permissionChecker;
    private final AuditLogService auditLogService;

    public KnowledgeArticleService(
            KnowledgeArticleMapper articleMapper,
            KnowledgeCategoryService categoryService,
            CurrentUserService currentUserService,
            PermissionChecker permissionChecker,
            AuditLogService auditLogService
    ) {
        this.articleMapper = articleMapper;
        this.categoryService = categoryService;
        this.currentUserService = currentUserService;
        this.permissionChecker = permissionChecker;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public KnowledgeArticleVO createArticle(
            Long currentUserId,
            CreateKnowledgeArticleCommand command
    ) {
        CurrentUser currentUser = requireKnowledgeManage(currentUserId);
        validateArticleCommand(command);

        String title = command.getTitle().trim();
        categoryService.findCategory(command.getCategoryId());

        if (articleMapper.findByTitle(title).isPresent()) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "文章标题已存在"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        KnowledgeArticle article = new KnowledgeArticle(
                null,
                title,
                command.getContent().trim(),
                KnowledgeArticleStatus.DRAFT,
                command.getCategoryId(),
                currentUser.getId(),
                null,
                null,
                now,
                now
        );

        articleMapper.insert(article);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.KNOWLEDGE_ARTICLE_CREATED,
                AuditTargetTypes.KNOWLEDGE_ARTICLE,
                article.getId(),
                "创建文章，status=" + article.getStatus()
        );
        return toVO(article);
    }

    @Transactional
    public KnowledgeArticleVO updateArticle(
            Long id,
            Long currentUserId,
            UpdateKnowledgeArticleCommand command
    ) {
        CurrentUser currentUser = requireKnowledgeManage(currentUserId);
        validateArticleCommand(command);

        KnowledgeArticle article = findArticle(id);
        String title = command.getTitle().trim();

        categoryService.findCategory(command.getCategoryId());

        articleMapper.findByTitle(title).ifPresent(foundArticle -> {
            if (!foundArticle.getId().equals(id)) {
                throw new BusinessException(
                        ErrorCode.BUSINESS_ERROR,
                        "文章标题已存在"
                );
            }
        });

        article.setTitle(title);
        article.setContent(command.getContent().trim());
        article.setCategoryId(command.getCategoryId());
        article.setUpdatedAt(LocalDateTime.now());

        articleMapper.update(article);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.KNOWLEDGE_ARTICLE_UPDATED,
                AuditTargetTypes.KNOWLEDGE_ARTICLE,
                article.getId(),
                "更新文章，status=" + article.getStatus()
        );
        return toVO(article);
    }

    @Transactional
    public KnowledgeArticleVO publishArticle(
            Long id,
            Long currentUserId
    ) {
        CurrentUser currentUser = requireKnowledgeManage(currentUserId);
        KnowledgeArticle article = findArticle(id);

        if (article.getStatus() == KnowledgeArticleStatus.PUBLISHED) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "已发布文章不能重复发布"
            );
        }

        KnowledgeArticleStatus originalStatus = article.getStatus();
        LocalDateTime now = LocalDateTime.now();

        articleMapper.updatePublishStatus(
                id,
                KnowledgeArticleStatus.PUBLISHED,
                currentUser.getId(),
                now,
                now
        );

        article.setStatus(KnowledgeArticleStatus.PUBLISHED);
        article.setPublishedBy(currentUser.getId());
        article.setPublishedAt(now);
        article.setUpdatedAt(now);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.KNOWLEDGE_ARTICLE_PUBLISHED,
                AuditTargetTypes.KNOWLEDGE_ARTICLE,
                article.getId(),
                "发布文章，status=" + originalStatus
                        + " -> " + KnowledgeArticleStatus.PUBLISHED
        );

        return toVO(article);
    }

    @Transactional
    public KnowledgeArticleVO offlineArticle(
            Long id,
            Long currentUserId
    ) {
        CurrentUser currentUser = requireKnowledgeManage(currentUserId);
        KnowledgeArticle article = findArticle(id);

        if (article.getStatus() != KnowledgeArticleStatus.PUBLISHED) {
            throw new BusinessException(
                    ErrorCode.BUSINESS_ERROR,
                    "只有已发布文章可以下线"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        articleMapper.updateOfflineStatus(
                id,
                KnowledgeArticleStatus.OFFLINE,
                now
        );

        article.setStatus(KnowledgeArticleStatus.OFFLINE);
        article.setUpdatedAt(now);

        auditLogService.record(
                currentUser.getId(),
                AuditActions.KNOWLEDGE_ARTICLE_OFFLINED,
                AuditTargetTypes.KNOWLEDGE_ARTICLE,
                article.getId(),
                "下线文章，status=" + KnowledgeArticleStatus.PUBLISHED
                        + " -> " + KnowledgeArticleStatus.OFFLINE
        );

        return toVO(article);
    }

    public KnowledgeArticleVO findById(
            Long id,
            Long currentUserId
    ) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);

        if (canManageKnowledge(currentUser)) {
            return toVO(findArticle(id));
        }

        KnowledgeArticle article = articleMapper.findPublishedById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "知识库文章不存在"
                ));

        return toVO(article);
    }

    public List<KnowledgeArticleVO> findAll(
            Long categoryId,
            Long currentUserId
    ) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        boolean canManage = canManageKnowledge(currentUser);

        List<KnowledgeArticle> articles;

        if (categoryId == null) {
            articles = canManage
                    ? articleMapper.findAll()
                    : articleMapper.findAllPublished();
        } else {
            categoryService.findCategory(categoryId);

            articles = canManage
                    ? articleMapper.findByCategoryId(categoryId)
                    : articleMapper.findPublishedByCategoryId(categoryId);
        }

        return articles.stream().map(this::toVO).toList();
    }

    public List<KnowledgeArticleVO> search(
            String keyword,
            Long currentUserId
    ) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "搜索关键词不能为空"
            );
        }

        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);
        String cleanKeyword = keyword.trim();

        List<KnowledgeArticle> articles = canManageKnowledge(currentUser)
                ? articleMapper.searchAll(cleanKeyword)
                : articleMapper.searchPublished(cleanKeyword);

        return articles.stream().map(this::toVO).toList();
    }

    public KnowledgeArticle getPublishedArticleForLink(Long articleId) {
        return articleMapper.findPublishedById(articleId)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "知识库文章不存在"
                ));
    }

    public PageResult<KnowledgeArticleVO> searchArticles(
            KnowledgeArticleQuery query,
            Long currentUserId
    ) {
        CurrentUser currentUser =
                currentUserService.loadCurrentUser(currentUserId);

        if (query == null) {
            query = new KnowledgeArticleQuery();
        }

        normalizeAndValidateArticleQuery(query);

        if (!canManageKnowledge(currentUser)) {
            query.setStatus(KnowledgeArticleStatus.PUBLISHED.name());
        }

        long total = articleMapper.count(query);

        List<KnowledgeArticleVO> records = articleMapper.search(query)
                .stream()
                .map(this::toVO)
                .toList();

        return new PageResult<>(
                records,
                total,
                query.getPage(),
                query.getSize()
        );
    }

    private void normalizeAndValidateArticleQuery(
            KnowledgeArticleQuery query
    ) {
        if (query.getPage() == null) {
            query.setPage(1);
        }

        if (query.getSize() == null) {
            query.setSize(10);
        }

        if (query.getSortBy() == null || query.getSortBy().trim().isEmpty()) {
            query.setSortBy("updatedAt");
        }

        if (query.getSortDirection() == null
                || query.getSortDirection().trim().isEmpty()) {
            query.setSortDirection("DESC");
        }

        if (query.getPage() < 1) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "页码必须大于等于 1"
            );
        }

        if (query.getSize() < 1 || query.getSize() > 50) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "每页数量必须在 1 到 50 之间"
            );
        }

        if (query.getCategoryId() != null && query.getCategoryId() <= 0) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "分类 ID 必须大于 0"
            );
        }

        if (query.getKeyword() != null) {
            String keyword = query.getKeyword().trim();
            query.setKeyword(keyword.isEmpty() ? null : keyword);
        }

        query.setSortColumn(resolveArticleSortColumn(query.getSortBy()));
        query.setSortDirection(
                resolveSortDirection(query.getSortDirection())
        );
        query.setOffset((query.getPage() - 1) * query.getSize());
    }

    private String resolveArticleSortColumn(String sortBy) {
        return switch (sortBy) {
            case "createdAt" -> "created_at";
            case "updatedAt" -> "updated_at";
            default -> throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "排序字段只能是 createdAt 或 updatedAt"
            );
        };
    }

    private String resolveSortDirection(String sortDirection) {
        if ("ASC".equalsIgnoreCase(sortDirection)) {
            return "ASC";
        }

        if ("DESC".equalsIgnoreCase(sortDirection)) {
            return "DESC";
        }

        throw new BusinessException(
                ErrorCode.INVALID_REQUEST,
                "排序方向只能是 ASC 或 DESC"
        );
    }

    private KnowledgeArticle findArticle(Long id) {
        return articleMapper.findById(id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.NOT_FOUND,
                        "知识库文章不存在"
                ));
    }

    private CurrentUser requireKnowledgeManage(Long currentUserId) {
        CurrentUser currentUser = currentUserService.loadCurrentUser(currentUserId);

        permissionChecker.requirePermission(
                currentUser,
                PermissionCodes.KNOWLEDGE_MANAGE
        );

        return currentUser;
    }

    private boolean canManageKnowledge(CurrentUser currentUser) {
        return currentUser.hasPermission(PermissionCodes.KNOWLEDGE_MANAGE);
    }

    private void validateArticleCommand(
            CreateKnowledgeArticleCommand command
    ) {
        if (command == null
                || command.getTitle() == null
                || command.getTitle().trim().isEmpty()
                || command.getContent() == null
                || command.getContent().trim().isEmpty()
                || command.getCategoryId() == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "标题、内容和分类不能为空"
            );
        }
    }

    private void validateArticleCommand(
            UpdateKnowledgeArticleCommand command
    ) {
        if (command == null
                || command.getTitle() == null
                || command.getTitle().trim().isEmpty()
                || command.getContent() == null
                || command.getContent().trim().isEmpty()
                || command.getCategoryId() == null) {
            throw new BusinessException(
                    ErrorCode.INVALID_REQUEST,
                    "标题、内容和分类不能为空"
            );
        }
    }

    private KnowledgeArticleVO toVO(KnowledgeArticle article) {
        return new KnowledgeArticleVO(
                article.getId(),
                article.getTitle(),
                article.getContent(),
                article.getStatus(),
                article.getCategoryId(),
                article.getCreatorId(),
                article.getPublishedBy(),
                article.getPublishedAt(),
                article.getCreatedAt(),
                article.getUpdatedAt()
        );
    }
}
