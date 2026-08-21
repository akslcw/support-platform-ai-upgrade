package com.example.support.ai.dto.knowledge;

public record CitationResponse(String documentId, String title, int chunkIndex, String excerpt) {
}
