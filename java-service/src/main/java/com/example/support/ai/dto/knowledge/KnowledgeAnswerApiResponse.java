package com.example.support.ai.dto.knowledge;

import java.util.List;

public record KnowledgeAnswerApiResponse(boolean hasAnswer, String answer, List<CitationResponse> citations, String source) {
}
