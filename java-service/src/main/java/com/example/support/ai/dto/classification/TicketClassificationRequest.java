package com.example.support.ai.dto.classification;

import com.example.support.ai.dto.common.TicketContext;
import java.util.List;

public record TicketClassificationRequest(TicketContext ticket, List<String> allowedCategories) {
}
