package com.example.support.ai.dto.summary;

import java.util.List;

public record TicketSummaryResponse(String summary, List<String> keyPoints) {
}
