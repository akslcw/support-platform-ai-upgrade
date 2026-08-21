package com.example.support.ai;

import com.example.support.common.web.TraceIdSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AiTraceLogging {
    private static final Logger log = LoggerFactory.getLogger(AiTraceLogging.class);
    private static final ThreadLocal<Map<String, Long>> STARTS = ThreadLocal.withInitial(ConcurrentHashMap::new);
    private AiTraceLogging() {}
    public static String currentTraceId() { return TraceIdSupport.currentOrCreate(); }
    public static long started(String feature, String path) {
        log.info("event=ai_call feature={} upstreamPath={} outcome=started", feature, path);
        long start = System.nanoTime();
        STARTS.get().put(feature, start);
        return start;
    }
    public static void completed(String feature, String path, String outcome, int status, long start) {
        log.info("event=ai_call feature={} upstreamPath={} outcome={} upstreamStatus={} durationMs={}", feature, path, outcome, status, (System.nanoTime()-start)/1_000_000);
        STARTS.get().remove(feature);
    }
    public static void failed(String feature, String path, String exceptionType) {
        Long start = STARTS.get().remove(feature);
        log.warn("event=ai_call feature={} upstreamPath={} outcome=failure exceptionType={} durationMs={}", feature, path, exceptionType, start == null ? -1 : (System.nanoTime()-start)/1_000_000);
    }
}
