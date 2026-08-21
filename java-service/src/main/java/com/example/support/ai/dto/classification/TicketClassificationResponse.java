package com.example.support.ai.dto.classification;

public record TicketClassificationResponse(String suggestedCategory, String reason, double confidence) {
}
