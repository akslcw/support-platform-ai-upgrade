package com.example.support.ai.missing;
import com.example.support.ai.dto.common.TicketContext;
import java.util.List;
public record MissingInformationRequest(TicketContext ticket, List<String> allowedFields) {}
