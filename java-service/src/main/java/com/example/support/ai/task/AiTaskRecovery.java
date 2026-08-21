package com.example.support.ai.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class AiTaskRecovery {
    private static final Logger log = LoggerFactory.getLogger(AiTaskRecovery.class);
    private final AiTaskMapper mapper;
    public AiTaskRecovery(AiTaskMapper mapper) { this.mapper = mapper; }
    @EventListener(ApplicationReadyEvent.class)
    public void failOrphans() {
        try { log.info("aiTaskRecovery=true failedOrphanCount={}", mapper.failOrphans(LocalDateTime.now())); }
        catch (Exception ex) { log.warn("aiTaskRecoverySkipped=true exceptionType={}", ex.getClass().getSimpleName()); }
    }
}
