package com.example.support.common.web;

import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/api/health")
    public ApiResponse<HealthVO> health() {
        HealthVO healthVO = new HealthVO("UP", "enterprise-support-platform");
        return ApiResponse.success(healthVO);
    }

    @GetMapping("/api/health/business-error")
    public ApiResponse<HealthVO> healthBusinessError(){
        throw new BusinessException(ErrorCode.BUSINESS_ERROR, "测试业务异常");
    }

    @GetMapping("/api/health/invalid-request")
    public ApiResponse<Void> invalidRequest() {
        throw new IllegalArgumentException("测试参数错误");
    }
}
