package com.example.support.ai.dto.reply;

import java.util.List;

public record TicketReplySuggestionResponse(String suggestedReply, List<String> warnings) {
}
