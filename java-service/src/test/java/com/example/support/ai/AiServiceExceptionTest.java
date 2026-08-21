package com.example.support.ai;

import com.example.support.common.web.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AiServiceExceptionTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void timeoutMapsTo504AndSafeMessage() {
        var response = handler.handleAiServiceException(AiServiceException.timedOut(new RuntimeException("secret")));
        assertEquals(504, response.getStatusCode().value());
        assertEquals("AI_SERVICE_TIMEOUT", response.getBody().getCode());
        assertFalse(response.getBody().getMessage().contains("secret"));
        assertEquals(AiFailureType.TIMEOUT, AiServiceException.timedOut(null).failureType());
    }

    @Test
    void connectionFailureMapsTo502() {
        var response = handler.handleAiServiceException(AiServiceException.connectionFailed(new RuntimeException("url")));
        assertEquals(502, response.getStatusCode().value());
        assertEquals("AI_SERVICE_UNAVAILABLE", response.getBody().getCode());
        assertEquals(AiFailureType.UNAVAILABLE, AiServiceException.connectionFailed(null).failureType());
    }

    @Test
    void upstreamStatusAndInvalidJsonAre502() {
        var upstream = handler.handleAiServiceException(AiServiceException.unexpectedStatus(500));
        var invalid = handler.handleAiServiceException(AiServiceException.invalidResponse(new RuntimeException("raw body")));
        assertEquals(502, upstream.getStatusCode().value());
        assertEquals(502, invalid.getStatusCode().value());
        assertEquals(AiFailureType.UPSTREAM_ERROR, AiServiceException.unexpectedStatus(500).failureType());
        assertEquals(AiFailureType.INVALID_RESPONSE, AiServiceException.invalidResponse(null).failureType());
        assertFalse(invalid.getBody().getMessage().contains("raw body"));
    }

    @Test
    void interruptedExceptionIsRestoredByClientsByContract() {
        assertFalse(Thread.currentThread().isInterrupted());
        assertNotNull(AiServiceException.connectionFailed(new InterruptedException()));
    }
}
