package com.example.support.ai;

import com.example.support.ai.config.AiServiceProperties;
import com.example.support.ai.dto.classification.TicketClassificationRequest;
import com.example.support.ai.dto.classification.TicketClassificationResponse;
import com.example.support.ai.dto.common.TicketContext;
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
import java.util.List;

@Component
public class AiClassificationClient {
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final URI uri;
    private final Duration requestTimeout;

    public AiClassificationClient(ObjectMapper objectMapper, AiServiceProperties properties) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(properties.connectTimeout()).build();
        String baseUrl = properties.baseUrl().endsWith("/")
                ? properties.baseUrl().substring(0, properties.baseUrl().length() - 1)
                : properties.baseUrl();
        this.uri = URI.create(baseUrl + "/api/v1/ai/ticket-classification");
        this.requestTimeout = properties.requestTimeout();
    }

    public TicketClassificationResponse suggestClassification(TicketContext ticket, List<String> allowedCategories) {
        try {
            String body = objectMapper.writeValueAsString(new TicketClassificationRequest(ticket, allowedCategories));
            long started = AiTraceLogging.started("classification", "/api/v1/ai/ticket-classification");
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(requestTimeout)
                    .header("Content-Type", "application/json")
                    .header(com.example.support.common.web.TraceIdSupport.HEADER_NAME, AiTraceLogging.currentTraceId())
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                AiTraceLogging.completed("classification", "/api/v1/ai/ticket-classification", "failure", response.statusCode(), started);
                throw AiServiceException.unexpectedStatus(response.statusCode());
            }
            AiTraceLogging.completed("classification", "/api/v1/ai/ticket-classification", "success", response.statusCode(), started);
            return objectMapper.readValue(response.body(), TicketClassificationResponse.class);
        } catch (HttpTimeoutException exception) {
            AiTraceLogging.failed("classification", "/api/v1/ai/ticket-classification", exception.getClass().getSimpleName());
            throw AiServiceException.timedOut(exception);
        } catch (ConnectException exception) {
            AiTraceLogging.failed("classification", "/api/v1/ai/ticket-classification", exception.getClass().getSimpleName());
            throw AiServiceException.connectionFailed(exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw AiServiceException.connectionFailed(exception);
        } catch (JsonProcessingException exception) {
            throw AiServiceException.invalidResponse(exception);
        } catch (IOException exception) {
            throw AiServiceException.connectionFailed(exception);
        }
    }
}
