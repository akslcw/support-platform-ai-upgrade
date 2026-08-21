package com.example.support.ai.dto;

import java.util.List;

public record TicketSummarySuggestionResponse(Long ticketId, String summary, List<String> keyPoints, String source) {
}
