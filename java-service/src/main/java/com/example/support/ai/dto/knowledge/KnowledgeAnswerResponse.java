package com.example.support.ai.dto.knowledge;

import com.example.support.ai.dto.common.Citation;
import java.util.List;

public record KnowledgeAnswerResponse(boolean hasAnswer, String answer, List<Citation> citations) {
}
