package com.example.support.ai.audit;

import com.example.support.common.response.ApiResponse;
import com.example.support.common.pagination.PageResult;
import com.example.support.ticket.service.TicketService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
public class AiCallRecordController {
    private final AiCallRecordService records; private final TicketService tickets;
    public AiCallRecordController(AiCallRecordService records, TicketService tickets){this.records=records;this.tickets=tickets;}
    @GetMapping("/{ticketId}/ai/call-records")
    public ApiResponse<PageResult<AiCallRecordVO>> find(@PathVariable Long ticketId,
            @RequestHeader(value="X-User-Id", required=false) Long currentUserId,
            @RequestParam(required=false) Integer page, @RequestParam(required=false) Integer size){
        tickets.findById(ticketId);
        return ApiResponse.success(records.findByTicket(ticketId,currentUserId,page,size));
    }
}
