package com.example.support.ai;

import com.example.support.ai.dto.knowledge.KnowledgeAnswerApiRequest;
import com.example.support.ai.dto.knowledge.KnowledgeAnswerResponse;
import com.example.support.auth.service.CurrentUserService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.example.support.ai.audit.AiCallRecordService;

class KnowledgeAiServiceTest {

    @Test
    void rejectsInvalidRequestBeforeCallingPython() {
        CurrentUserService users = mock(CurrentUserService.class);
        AiKnowledgeClient client = mock(AiKnowledgeClient.class);
        KnowledgeAiService service = new KnowledgeAiService(users, client, mock(AiCallRecordService.class));
        when(users.loadCurrentUser(2L)).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> service.answer(new KnowledgeAnswerApiRequest(" ", 3), 2L));
        assertThrows(IllegalArgumentException.class,
                () -> service.answer(new KnowledgeAnswerApiRequest("VPN", 0), 2L));
        verifyNoInteractions(client);
    }

    @Test
    void preservesNormalNoAnswerResponseAndDoesNotCreateCitations() {
        CurrentUserService users = mock(CurrentUserService.class);
        AiKnowledgeClient client = mock(AiKnowledgeClient.class);
        KnowledgeAiService service = new KnowledgeAiService(users, client, mock(AiCallRecordService.class));
        when(users.loadCurrentUser(2L)).thenReturn(null);
        when(client.answer("食堂几点开门", 3))
                .thenReturn(new KnowledgeAnswerResponse(false, "未在当前知识库中找到足够依据。", List.of()));

        var response = service.answer(new KnowledgeAnswerApiRequest("食堂几点开门", 3), 2L);

        assertFalse(response.hasAnswer());
        assertEquals("AI_RAG", response.source());
        assertTrue(response.citations().isEmpty());
        verify(client).answer("食堂几点开门", 3);
    }
}
