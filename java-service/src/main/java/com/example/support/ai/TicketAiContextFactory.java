package com.example.support.ai;

import com.example.support.ai.dto.common.TicketContext;
import com.example.support.ticket.dto.TicketCommentVO;
import com.example.support.ticket.dto.TicketVO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class TicketAiContextFactory {
    private static final int COMMENT_BUDGET = 12000;

    public TicketContext create(TicketVO ticket, List<TicketCommentVO> comments) {
        return create(ticket, comments, false);
    }

    public TicketContext createPublic(TicketVO ticket, List<TicketCommentVO> comments) {
        return create(ticket, comments, true);
    }

    private TicketContext create(TicketVO ticket, List<TicketCommentVO> comments, boolean publicOnly) {
        List<String> selectedReversed = new ArrayList<>();
        int remaining = COMMENT_BUDGET;
        for (int index = comments.size() - 1; index >= 0; index--) {
            String content = comments.get(index).getContent();
            if (publicOnly && Boolean.TRUE.equals(comments.get(index).getInternalNote())) continue;
            if (content == null || content.length() > remaining) continue;
            selectedReversed.add(content);
            remaining -= content.length();
        }
        List<String> selected = new ArrayList<>();
        for (int index = selectedReversed.size() - 1; index >= 0; index--) selected.add(selectedReversed.get(index));
        return new TicketContext(ticket.getTitle(), ticket.getDescription(), selected);
    }
}
