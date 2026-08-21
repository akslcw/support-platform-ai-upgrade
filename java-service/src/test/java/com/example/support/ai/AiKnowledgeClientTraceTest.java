package com.example.support.ai;

import com.example.support.ai.config.AiServiceProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiKnowledgeClientTraceTest {
    @Test
    void forwardsCurrentTraceIdToPython() throws Exception {
        AtomicReference<String> received = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/v1/ai/knowledge-answer", exchange -> {
            received.set(exchange.getRequestHeaders().getFirst("X-Trace-Id"));
            byte[] body = "{\"hasAnswer\":false,\"answer\":\"无答案\",\"citations\":[]}".getBytes();
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        try {
            MDC.put("traceId", "trace-demo-001");
            var properties = new AiServiceProperties("http://127.0.0.1:" + server.getAddress().getPort(), Duration.ofSeconds(1), Duration.ofSeconds(2));
            new AiKnowledgeClient(new ObjectMapper(), properties).answer("问题", 3);
            assertEquals("trace-demo-001", received.get());
        } finally {
            MDC.remove("traceId");
            server.stop(0);
        }
    }
}
