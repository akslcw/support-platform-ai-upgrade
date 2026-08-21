package com.example.support.ai;

import com.example.support.ai.config.AiServiceProperties;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerRequest;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerResponse;
import com.example.support.ai.dto.common.Citation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

@Component
public class AiKnowledgeClient {
    private final ObjectMapper mapper;
    private final HttpClient client;
    private final URI uri;
    private final Duration timeout;

    public AiKnowledgeClient(ObjectMapper mapper, AiServiceProperties properties) {
        this.mapper = mapper;
        this.client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(properties.connectTimeout()).build();
        String base = properties.baseUrl().endsWith("/") ? properties.baseUrl().substring(0, properties.baseUrl().length() - 1) : properties.baseUrl();
        this.uri = URI.create(base + "/api/v1/ai/knowledge-answer");
        this.timeout = properties.requestTimeout();
    }

    public KnowledgeAnswerResponse answer(String question, Integer topK) {
        try {
            String body = mapper.writeValueAsString(new KnowledgeAnswerRequest(question, topK));
            long started = AiTraceLogging.started("knowledgeAnswer", "/api/v1/ai/knowledge-answer");
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(timeout).header("Content-Type", "application/json")
                    .header(com.example.support.common.web.TraceIdSupport.HEADER_NAME, AiTraceLogging.currentTraceId())
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) { AiTraceLogging.completed("knowledgeAnswer", "/api/v1/ai/knowledge-answer", "failure", response.statusCode(), started); throw AiServiceException.unexpectedStatus(response.statusCode()); }
            AiTraceLogging.completed("knowledgeAnswer", "/api/v1/ai/knowledge-answer", "success", response.statusCode(), started);
            return mapper.readValue(response.body(), KnowledgeAnswerResponse.class);
        } catch (HttpTimeoutException e) { AiTraceLogging.failed("knowledgeAnswer", "/api/v1/ai/knowledge-answer", e.getClass().getSimpleName()); throw AiServiceException.timedOut(e); }
        catch (ConnectException e) { AiTraceLogging.failed("knowledgeAnswer", "/api/v1/ai/knowledge-answer", e.getClass().getSimpleName()); throw AiServiceException.connectionFailed(e); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw AiServiceException.connectionFailed(e); }
        catch (JsonProcessingException e) { throw AiServiceException.invalidResponse(e); }
        catch (IOException e) { throw AiServiceException.connectionFailed(e); }
    }
}
