package com.example.support.ai.missing;
import java.util.List;
public record MissingInformationResponse(boolean needsMoreInfo, List<MissingInformationItem> missingItems, String source) {}
