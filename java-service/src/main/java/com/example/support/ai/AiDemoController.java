package com.example.support.ai;

import com.example.support.ai.dto.AiEchoResponse;
import com.example.support.ai.dto.EchoRequest;
import com.example.support.ai.dto.EchoResponse;
import com.example.support.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/demo")
public class AiDemoController {

    private final AiDemoClient aiDemoClient;

    public AiDemoController(AiDemoClient aiDemoClient) {
        this.aiDemoClient = aiDemoClient;
    }

    @PostMapping("/echo")
    public ResponseEntity<ApiResponse<?>> echo(@RequestBody EchoRequest request) {
        if (request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().body(
                    ApiResponse.failure("INVALID_REQUEST", "message 不能为空")
            );
        }

        AiEchoResponse aiResponse = aiDemoClient.echo(request.message().trim());
        EchoResponse response = new EchoResponse(
                aiResponse.message(),
                aiResponse.reply(),
                aiResponse.service()
        );
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
