package com.example.support;

import com.example.support.ai.config.AiServiceProperties;
import com.example.support.ai.AiKnowledgeClient;
import com.example.support.ai.KnowledgeAiService;
import com.example.support.auth.service.CurrentUserService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication
@EnableConfigurationProperties(AiServiceProperties.class)
public class SupportPlatformApplication {

    @Bean
    public KnowledgeAiService knowledgeAiService(CurrentUserService currentUserService, AiKnowledgeClient client, com.example.support.ai.audit.AiCallRecordService audit) {
        return new KnowledgeAiService(currentUserService, client, audit);
    }

    public static void main(String[] args) {
        SpringApplication.run(SupportPlatformApplication.class, args);
    }
}
