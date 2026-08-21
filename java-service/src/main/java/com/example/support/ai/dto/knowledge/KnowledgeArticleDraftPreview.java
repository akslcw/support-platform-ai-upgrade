package com.example.support.ai.dto.knowledge;

import java.util.List;

public record KnowledgeArticleDraftPreview(Long sourceTicketId, String draftTitle,
                                           String draftContent, List<String> suggestedTags,
                                           List<String> warnings, String source) {}
