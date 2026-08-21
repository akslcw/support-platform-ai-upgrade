package com.example.support.ai;

import com.example.support.ai.config.AiServiceProperties;
import com.example.support.ai.dto.AiEchoRequest;
import com.example.support.ai.dto.AiEchoResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

@Component
public class AiDemoClient {

    private static final Logger log = LoggerFactory.getLogger(AiDemoClient.class);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final URI echoUri;

    @Autowired
    public AiDemoClient(ObjectMapper objectMapper, AiServiceProperties properties) {
        this(
                objectMapper,
                HttpClient.newBuilder()
                        .version(HttpClient.Version.HTTP_1_1)
                        .connectTimeout(properties.connectTimeout())
                        .build(),
                URI.create(removeTrailingSlash(properties.baseUrl()) + "/api/v1/ai/demo/echo"),
                properties.requestTimeout()
        );
        log.info("AI 演示客户端已配置：baseUrl={}, connectTimeout={}, requestTimeout={}",
                properties.baseUrl(), properties.connectTimeout(), properties.requestTimeout());
    }

    AiDemoClient(ObjectMapper objectMapper, HttpClient httpClient, URI echoUri) {
        this(objectMapper, httpClient, echoUri, Duration.ofSeconds(5));
    }

    AiDemoClient(ObjectMapper objectMapper, HttpClient httpClient, URI echoUri, Duration requestTimeout) {
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
        this.echoUri = echoUri;
        this.requestTimeout = requestTimeout;
    }

    private final Duration requestTimeout;

    public AiEchoResponse echo(String message) {
        String requestBody = writeRequestBody(message);
        long started = AiTraceLogging.started("echo", "/api/v1/ai/demo/echo");
        HttpRequest request = HttpRequest.newBuilder()
                .uri(echoUri)
                .timeout(requestTimeout)
                .header("Content-Type", "application/json")
                .header(com.example.support.common.web.TraceIdSupport.HEADER_NAME, AiTraceLogging.currentTraceId())
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = send(request);
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            AiTraceLogging.completed("echo", "/api/v1/ai/demo/echo", "failure", response.statusCode(), started);
            throw AiServiceException.unexpectedStatus(response.statusCode());
        }
        AiTraceLogging.completed("echo", "/api/v1/ai/demo/echo", "success", response.statusCode(), started);

        try {
            return objectMapper.readValue(response.body(), AiEchoResponse.class);
        } catch (JsonProcessingException exception) {
            throw AiServiceException.invalidResponse(exception);
        }
    }

    private static String removeTrailingSlash(String baseUrl) {
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private String writeRequestBody(String message) {
        try {
            return objectMapper.writeValueAsString(new AiEchoRequest(message));
        } catch (JsonProcessingException exception) {
            throw AiServiceException.invalidResponse(exception);
        }
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (HttpTimeoutException exception) {
            throw AiServiceException.timedOut(exception);
        } catch (ConnectException exception) {
            throw AiServiceException.connectionFailed(exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw AiServiceException.connectionFailed(exception);
        } catch (IOException exception) {
            throw AiServiceException.connectionFailed(exception);
        }
    }
}
