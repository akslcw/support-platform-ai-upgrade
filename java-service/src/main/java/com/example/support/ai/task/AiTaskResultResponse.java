package com.example.support.ai.task;

import com.example.support.ai.dto.knowledge.KnowledgeArticleDraftPreview;

public record AiTaskResultResponse(String taskId, String taskType, String status,
                                   KnowledgeArticleDraftPreview result,
                                   Boolean sourceChanged, AiTaskFailure failure) {}
