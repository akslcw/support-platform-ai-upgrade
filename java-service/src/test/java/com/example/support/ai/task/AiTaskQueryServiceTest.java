package com.example.support.ai.task;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.support.auth.domain.CurrentUser;
import com.example.support.auth.service.CurrentUserService;
import com.example.support.auth.service.PermissionChecker;
import com.example.support.common.exception.BusinessException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class AiTaskQueryServiceTest {
    @Test void requesterCanReadPendingWithoutResult() {
        AiTaskMapper mapper = mock(AiTaskMapper.class); CurrentUserService users = mock(CurrentUserService.class); PermissionChecker checker = mock(PermissionChecker.class);
        AiTask task = new AiTask("t", "KNOWLEDGE_ARTICLE_DRAFT", "PENDING", 3L, null, 1, 2L, "p", null);
        when(mapper.find("t")).thenReturn(task); when(users.loadCurrentUser(2L)).thenReturn(new CurrentUser(2L, "agent", true, List.of()));
        var result = new AiTaskQueryService(mapper, users, checker, new ObjectMapper()).get("t", 2L);
        org.junit.jupiter.api.Assertions.assertEquals("PENDING", result.status()); org.junit.jupiter.api.Assertions.assertNull(result.result());
        verifyNoInteractions(checker);
    }
    @Test void missingTaskIsNotFound() {
        AiTaskMapper mapper = mock(AiTaskMapper.class); when(mapper.find("missing")).thenReturn(null);
        assertThrows(BusinessException.class, () -> new AiTaskQueryService(mapper, mock(CurrentUserService.class), mock(PermissionChecker.class), new ObjectMapper()).get("missing", 2L));
    }
}
