package com.example.support.ai.dto;

public record TicketClassificationSuggestionResponse(Long ticketId, String suggestedCategory, String reason, Double confidence, String source) {
}
