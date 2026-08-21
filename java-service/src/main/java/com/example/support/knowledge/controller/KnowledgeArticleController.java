package com.example.support.knowledge.controller;

import com.example.support.common.pagination.PageResult;
import com.example.support.common.response.ApiResponse;
import com.example.support.knowledge.dto.CreateKnowledgeArticleCommand;
import com.example.support.knowledge.dto.KnowledgeArticleQuery;
import com.example.support.knowledge.dto.KnowledgeArticleVO;
import com.example.support.knowledge.dto.UpdateKnowledgeArticleCommand;
import com.example.support.knowledge.service.KnowledgeArticleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge/articles")
public class KnowledgeArticleController {

    private final KnowledgeArticleService articleService;

    public KnowledgeArticleController(KnowledgeArticleService articleService) {
        this.articleService = articleService;
    }

    @PostMapping
    public ApiResponse<KnowledgeArticleVO> create(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody CreateKnowledgeArticleCommand command
    ) {
        return ApiResponse.success(
                articleService.createArticle(currentUserId, command)
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<KnowledgeArticleVO> update(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody UpdateKnowledgeArticleCommand command
    ) {
        return ApiResponse.success(
                articleService.updateArticle(id, currentUserId, command)
        );
    }

    @PostMapping("/{id}/publish")
    public ApiResponse<KnowledgeArticleVO> publish(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                articleService.publishArticle(id, currentUserId)
        );
    }

    @PostMapping("/{id}/offline")
    public ApiResponse<KnowledgeArticleVO> offline(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                articleService.offlineArticle(id, currentUserId)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<KnowledgeArticleVO> findById(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                articleService.findById(id, currentUserId)
        );
    }

    @GetMapping
    public ApiResponse<PageResult<KnowledgeArticleVO>> findAll(
            KnowledgeArticleQuery query,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        return ApiResponse.success(
                articleService.searchArticles(query, currentUserId)
        );
    }

    @GetMapping("/search")
    public ApiResponse<PageResult<KnowledgeArticleVO>> search(
            @RequestParam String keyword,
            KnowledgeArticleQuery query,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId
    ) {
        query.setKeyword(keyword);

        return ApiResponse.success(
                articleService.searchArticles(query, currentUserId)
        );
    }
}