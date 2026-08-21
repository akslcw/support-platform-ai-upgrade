package com.example.support.ai.dto.common;

import java.util.List;

public record TicketContext(String title, String description, List<String> comments) {
}
