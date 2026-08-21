package com.example.support.ai.dto;

import java.util.List;

public record TicketReplySuggestionResponse(Long ticketId, String suggestedReply, List<String> warnings, String tone, String source) {
}
