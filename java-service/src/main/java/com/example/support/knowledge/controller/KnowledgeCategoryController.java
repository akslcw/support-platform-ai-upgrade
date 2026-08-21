package com.example.support.knowledge.controller;

import com.example.support.common.response.ApiResponse;
import com.example.support.knowledge.dto.CreateKnowledgeCategoryCommand;
import com.example.support.knowledge.dto.KnowledgeCategoryVO;
import com.example.support.knowledge.dto.UpdateKnowledgeCategoryCommand;
import com.example.support.knowledge.service.KnowledgeCategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge/categories")
public class KnowledgeCategoryController {

    private final KnowledgeCategoryService categoryService;

    public KnowledgeCategoryController(
            KnowledgeCategoryService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ApiResponse<KnowledgeCategoryVO> createCategory(
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody CreateKnowledgeCategoryCommand command
    ) {
        return ApiResponse.success(
                categoryService.createCategory(currentUserId, command)
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<KnowledgeCategoryVO> updateCategory(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false)
            Long currentUserId,
            @RequestBody UpdateKnowledgeCategoryCommand command
    ) {
        return ApiResponse.success(
                categoryService.updateCategory(id, currentUserId, command)
        );
    }

    @GetMapping
    public ApiResponse<List<KnowledgeCategoryVO>> findAll() {
        return ApiResponse.success(categoryService.findAll());
    }
}