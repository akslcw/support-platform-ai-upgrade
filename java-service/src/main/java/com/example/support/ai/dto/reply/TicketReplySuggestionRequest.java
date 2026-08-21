package com.example.support.ai.dto.reply;

import com.example.support.ai.dto.common.TicketContext;

public record TicketReplySuggestionRequest(TicketContext ticket, String tone) {
}
