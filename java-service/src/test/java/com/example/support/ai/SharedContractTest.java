package com.example.support.ai;

import com.example.support.ai.dto.classification.TicketClassificationResponse;
import com.example.support.ai.dto.common.ErrorResponse;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerResponse;
import com.example.support.ai.dto.reply.TicketReplySuggestionResponse;
import com.example.support.ai.dto.summary.TicketSummaryResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Validates that Java DTOs stay compatible with the shared ../contracts/ fixtures
 * consumed by python-ai-service tests.
 */
class SharedContractTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Path contractsDir = Path.of("..", "contracts").normalize();

    private <T> T readShared(String filename, Class<T> type) throws Exception {
        Path file = contractsDir.resolve(filename);
        assertTrue(Files.exists(file), "Missing shared contract file: " + file.toAbsolutePath());
        return mapper.readValue(Files.readString(file), type);
    }

    @Test
    void classificationSharedContractDeserializesCleanly() throws Exception {
        TicketClassificationResponse res = readShared("classification-success.json", TicketClassificationResponse.class);
        assertEquals("NETWORK", res.suggestedCategory());
        assertFalse(res.reason().isBlank());
        assertTrue(res.confidence() >= 0.0 && res.confidence() <= 1.0);
    }

    @Test
    void summarySharedContractDeserializesCleanly() throws Exception {
        TicketSummaryResponse res = readShared("summary-success.json", TicketSummaryResponse.class);
        assertFalse(res.summary().isBlank());
        assertEquals(3, res.keyPoints().size());
    }

    @Test
    void replySuggestionSharedContractDeserializesCleanly() throws Exception {
        TicketReplySuggestionResponse res = readShared("reply-suggestion-success.json", TicketReplySuggestionResponse.class);
        assertFalse(res.suggestedReply().isBlank());
        assertEquals(1, res.warnings().size());
    }

    @Test
    void ragNoAnswerSharedContractDeserializesCleanly() throws Exception {
        KnowledgeAnswerResponse res = readShared("rag-no-answer.json", KnowledgeAnswerResponse.class);
        assertFalse(res.hasAnswer());
        assertTrue(res.citations().isEmpty());
    }

    @Test
    void ragAnswerSharedContractDeserializesCleanly() throws Exception {
        KnowledgeAnswerResponse res = readShared("rag-answer.json", KnowledgeAnswerResponse.class);
        assertTrue(res.hasAnswer());
        assertEquals(1, res.citations().size());
        assertEquals("doc-vpn-001", res.citations().get(0).documentId());
    }

    @Test
    void errorSharedContractDeserializesCleanly() throws Exception {
        ErrorResponse res = readShared("error.json", ErrorResponse.class);
        assertEquals("VALIDATION_ERROR", res.error().code());
        assertFalse(res.error().message().isBlank());
    }
}
