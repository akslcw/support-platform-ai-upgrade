package com.example.support.common.web;

import org.slf4j.MDC;

import java.util.UUID;
import java.util.regex.Pattern;

public final class TraceIdSupport {
    public static final String HEADER_NAME = "X-Trace-Id";
    private static final Pattern VALID = Pattern.compile("^[A-Za-z0-9-]{8,64}$");
    private TraceIdSupport() {}

    public static boolean isValid(String value) { return value != null && VALID.matcher(value).matches(); }
    public static String resolveOrCreate(String value) { return isValid(value) ? value : UUID.randomUUID().toString(); }
    public static String currentOrCreate() {
        String current = MDC.get("traceId");
        return isValid(current) ? current : UUID.randomUUID().toString();
    }
}
