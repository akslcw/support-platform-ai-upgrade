package com.example.support.ai.missing;
import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/tickets")
public class MissingInformationCheckController {
    private final MissingInformationCheckService service;
    public MissingInformationCheckController(MissingInformationCheckService service){this.service=service;}
    @PostMapping("/{ticketId}/ai/missing-information-check")
    public ApiResponse<MissingInformationResponse> check(@PathVariable Long ticketId,@RequestHeader(value="X-User-Id",required=false) Long userId){
        if(ticketId==null||ticketId<=0) throw new IllegalArgumentException("ticketId 必须为正整数");
        return ApiResponse.success(service.check(ticketId,userId));
    }
}
