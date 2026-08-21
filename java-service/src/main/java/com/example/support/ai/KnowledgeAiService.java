package com.example.support.ai;

import com.example.support.ai.dto.knowledge.CitationResponse;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerApiRequest;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerApiResponse;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerResponse;
import com.example.support.auth.service.CurrentUserService;
import org.springframework.stereotype.Service;
import com.example.support.ai.audit.AiCallRecordService;
import java.util.Map;

public class KnowledgeAiService {
    private final CurrentUserService currentUserService;
    private final AiKnowledgeClient client;
    private final AiCallRecordService audit;

    public KnowledgeAiService(CurrentUserService currentUserService, AiKnowledgeClient client, AiCallRecordService audit) {
        this.currentUserService = currentUserService;
        this.client = client;
        this.audit = audit;
    }

    public KnowledgeAnswerApiResponse answer(KnowledgeAnswerApiRequest request, Long currentUserId) {
        currentUserService.loadCurrentUser(currentUserId);
        String question = request == null || request.question() == null ? "" : request.question().trim();
        int topK = request == null || request.topK() == null ? 3 : request.topK();
        if (question.isBlank() || question.length() > 2000) throw new IllegalArgumentException("question 不能为空且长度不能超过 2000");
        if (topK < 1 || topK > 5) throw new IllegalArgumentException("topK 必须在 1 到 5 之间");
        long start=System.nanoTime();
        KnowledgeAnswerResponse result;
        try { result = client.answer(question, topK); }
        catch (com.example.support.ai.AiServiceException error) { audit.record(null,currentUserId,"KNOWLEDGE_ANSWER","FAILURE","NONE",elapsed(start),error.upstreamStatus(),error.failureType().name(),null); throw error; }
        var citations = result.citations().stream().map(c -> new CitationResponse(c.documentId(), c.title(), c.chunkIndex(), c.excerpt())).toList();
        if (!result.hasAnswer()) citations = java.util.List.of();
        audit.record(null,currentUserId,"KNOWLEDGE_ANSWER","SUCCESS",result.hasAnswer()?"ANSWER":"NO_ANSWER",elapsed(start),200,null,
                result.hasAnswer()?Map.of("hasAnswer",true,"citationCount",citations.size(),"documentIds",citations.stream().map(CitationResponse::documentId).toList()):Map.of("hasAnswer",false,"citationCount",0));
        return new KnowledgeAnswerApiResponse(result.hasAnswer(), result.answer(), citations, "AI_RAG");
    }
    private long elapsed(long start){return Math.max(0,(System.nanoTime()-start)/1_000_000);}
}
