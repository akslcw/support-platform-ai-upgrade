package com.example.support.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.support.ai.dto.TicketClassificationSuggestionResponse;
import com.example.support.ai.dto.common.ErrorResponse;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerResponse;
import org.junit.jupiter.api.Test;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;

class ContractFixtureTest {
    private final ObjectMapper mapper = new ObjectMapper();
    private <T> T read(String name, Class<T> type) throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/contracts/" + name)) { assertNotNull(in); return mapper.readValue(in, type); }
    }
    @Test void classificationFixtureKeepsCategoryType() throws Exception { var x=read("classification-success.json", TicketClassificationSuggestionResponse.class); assertEquals("NETWORK",x.suggestedCategory()); assertTrue(x.confidence()>=0 && x.confidence()<=1); }
    @Test void classificationFixtureRequiresReason() throws Exception { var x=read("classification-success.json", TicketClassificationSuggestionResponse.class); assertFalse(x.reason().isBlank()); }
    @Test void ragNoAnswerFixtureIsNormalBusinessResult() throws Exception { var x=read("rag-no-answer.json", KnowledgeAnswerResponse.class); assertFalse(x.hasAnswer()); assertTrue(x.citations().isEmpty()); }
    @Test void ragNoAnswerFixtureHasAnswerText() throws Exception { var x=read("rag-no-answer.json", KnowledgeAnswerResponse.class); assertFalse(x.answer().isBlank()); }
    @Test void errorFixtureKeepsNestedErrorShape() throws Exception { var x=read("error.json", ErrorResponse.class); assertEquals("VALIDATION_ERROR",x.error().code()); }
    @Test void timeoutMapsToStableInternalType() { var x=AiServiceException.timedOut(new RuntimeException("hidden")); assertTrue(x.isTimeout()); assertEquals(AiFailureType.TIMEOUT,x.failureType()); }
}
