package com.example.support.ai;

import com.example.support.ai.config.AiServiceProperties;
import com.example.support.ai.dto.common.TicketContext;
import com.example.support.common.response.ApiResponse;
import com.example.support.common.web.GlobalExceptionHandler;
import com.example.support.common.web.TraceIdSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Real-HTTP fault-injection tests verifying Java's degradation boundary when
 * python-ai-service is unreachable, slow, failing with 5xx, or returning malformed JSON.
 */
class FaultInjectionBoundaryTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final GlobalExceptionHandler exceptionHandler = new GlobalExceptionHandler();
    private final TicketContext sampleTicket = new TicketContext("VPN 故障", "客户端连接超时", List.of("已重启网络"));
    private HttpServer server;

    @AfterEach
    void tearDown() {
        MDC.clear();
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    @Test
    void connectionRefusedMapsToSafe502WithoutLeakingInternals() throws IOException {
        int unusedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            unusedPort = socket.getLocalPort();
        }
        AiClassificationClient client = new AiClassificationClient(
                mapper,
                new AiServiceProperties("http://127.0.0.1:" + unusedPort, Duration.ofMillis(300), Duration.ofMillis(500))
        );

        AiServiceException ex = assertThrows(AiServiceException.class,
                () -> client.suggestClassification(sampleTicket, List.of("NETWORK")));
        assertEquals(AiFailureType.CONNECTION_FAILED, ex.failureType());

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleAiServiceException(ex);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals("AI_SERVICE_UNAVAILABLE", response.getBody().code());
        assertFalse(response.getBody().message().contains("127.0.0.1"));
    }

    @Test
    void upstreamTimeoutMapsToSafe504() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/ai/ticket-classification", exchange -> {
            try {
                Thread.sleep(600);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            byte[] body = "{}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        AiClassificationClient client = new AiClassificationClient(
                mapper,
                new AiServiceProperties(baseUrl(), Duration.ofMillis(300), Duration.ofMillis(150))
        );

        AiServiceException ex = assertThrows(AiServiceException.class,
                () -> client.suggestClassification(sampleTicket, List.of("NETWORK")));
        assertEquals(AiFailureType.TIMEOUT, ex.failureType());
        assertTrue(ex.isTimeout());

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleAiServiceException(ex);
        assertEquals(HttpStatus.GATEWAY_TIMEOUT, response.getStatusCode());
        assertEquals("AI_SERVICE_TIMEOUT", response.getBody().code());
    }

    @Test
    void upstream500MapsToSafe502AndPropagatesTraceId() throws IOException {
        AtomicReference<String> receivedTraceId = new AtomicReference<>();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/ai/ticket-classification", exchange -> {
            receivedTraceId.set(exchange.getRequestHeaders().getFirst(TraceIdSupport.HEADER_NAME));
            byte[] body = "{\"error\":{\"code\":\"INTERNAL\",\"message\":\"secret-stacktrace\"}}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(500, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        MDC.put(TraceIdSupport.MDC_KEY, "trace-fault-500");
        AiClassificationClient client = new AiClassificationClient(
                mapper,
                new AiServiceProperties(baseUrl(), Duration.ofMillis(300), Duration.ofSeconds(1))
        );

        AiServiceException ex = assertThrows(AiServiceException.class,
                () -> client.suggestClassification(sampleTicket, List.of("NETWORK")));
        assertEquals(AiFailureType.UPSTREAM_ERROR, ex.failureType());
        assertEquals(500, ex.upstreamStatus());
        assertEquals("trace-fault-500", receivedTraceId.get());

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleAiServiceException(ex);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertFalse(response.getBody().message().contains("secret-stacktrace"));
    }

    @Test
    void malformedJsonResponseMapsToSafe502() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/ai/ticket-classification", exchange -> {
            byte[] body = "not-valid-json{{{".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();

        AiClassificationClient client = new AiClassificationClient(
                mapper,
                new AiServiceProperties(baseUrl(), Duration.ofMillis(300), Duration.ofSeconds(1))
        );

        AiServiceException ex = assertThrows(AiServiceException.class,
                () -> client.suggestClassification(sampleTicket, List.of("NETWORK")));
        assertEquals(AiFailureType.INVALID_RESPONSE, ex.failureType());

        ResponseEntity<ApiResponse<Void>> response = exceptionHandler.handleAiServiceException(ex);
        assertEquals(HttpStatus.BAD_GATEWAY, response.getStatusCode());
        assertEquals("AI_SERVICE_UNAVAILABLE", response.getBody().code());
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }
}
