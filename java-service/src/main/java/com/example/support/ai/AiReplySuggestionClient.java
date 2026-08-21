package com.example.support.ai;

import com.example.support.ai.config.AiServiceProperties;
import com.example.support.ai.dto.common.TicketContext;
import com.example.support.ai.dto.reply.TicketReplySuggestionRequest;
import com.example.support.ai.dto.reply.TicketReplySuggestionResponse;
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
public class AiReplySuggestionClient {
    private final ObjectMapper mapper;
    private final HttpClient client;
    private final URI uri;
    private final Duration timeout;

    public AiReplySuggestionClient(ObjectMapper mapper, AiServiceProperties properties) {
        this.mapper = mapper;
        this.client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(properties.connectTimeout()).build();
        String base = properties.baseUrl().endsWith("/") ? properties.baseUrl().substring(0, properties.baseUrl().length() - 1) : properties.baseUrl();
        this.uri = URI.create(base + "/api/v1/ai/ticket-reply-suggestion");
        this.timeout = properties.requestTimeout();
    }

    public TicketReplySuggestionResponse suggestReply(TicketContext ticket, String tone) {
        try {
            String body = mapper.writeValueAsString(new TicketReplySuggestionRequest(ticket, tone));
            long started = AiTraceLogging.started("replySuggestion", "/api/v1/ai/ticket-reply-suggestion");
            HttpResponse<String> response = client.send(HttpRequest.newBuilder(uri).timeout(timeout).header("Content-Type", "application/json")
                    .header(com.example.support.common.web.TraceIdSupport.HEADER_NAME, AiTraceLogging.currentTraceId())
                    .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) { AiTraceLogging.completed("replySuggestion", "/api/v1/ai/ticket-reply-suggestion", "failure", response.statusCode(), started); throw AiServiceException.unexpectedStatus(response.statusCode()); }
            AiTraceLogging.completed("replySuggestion", "/api/v1/ai/ticket-reply-suggestion", "success", response.statusCode(), started);
            return mapper.readValue(response.body(), TicketReplySuggestionResponse.class);
        } catch (HttpTimeoutException e) { AiTraceLogging.failed("replySuggestion", "/api/v1/ai/ticket-reply-suggestion", e.getClass().getSimpleName()); throw AiServiceException.timedOut(e); }
        catch (ConnectException e) { AiTraceLogging.failed("replySuggestion", "/api/v1/ai/ticket-reply-suggestion", e.getClass().getSimpleName()); throw AiServiceException.connectionFailed(e); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); throw AiServiceException.connectionFailed(e); }
        catch (JsonProcessingException e) { throw AiServiceException.invalidResponse(e); }
        catch (IOException e) { throw AiServiceException.connectionFailed(e); }
    }
}
