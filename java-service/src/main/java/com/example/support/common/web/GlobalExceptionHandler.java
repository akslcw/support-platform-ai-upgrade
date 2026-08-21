package com.example.support.common.web;

import com.example.support.ai.AiServiceException;
import com.example.support.common.exception.BusinessException;
import com.example.support.common.exception.ErrorCode;
import com.example.support.common.response.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(AiServiceException.class)
    public ResponseEntity<ApiResponse<Void>> handleAiServiceException(AiServiceException exception) {
        HttpStatus status = exception.isTimeout()
                ? HttpStatus.GATEWAY_TIMEOUT
                : HttpStatus.BAD_GATEWAY;
        String code = exception.isTimeout() ? "AI_SERVICE_TIMEOUT" : "AI_SERVICE_UNAVAILABLE";

        log.warn("AI 上游调用失败：status={}, failureType={}, upstreamStatus={}, exceptionType={}",
                status.value(), exception.failureType(), exception.upstreamStatus(), exception.getClass().getSimpleName());
        return ResponseEntity.status(status).body(
                ApiResponse.failure(code, exception.isTimeout() ? "AI 功能响应超时，请稍后重试。" : "AI 功能暂不可用，请稍后重试。")
        );
    }

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusinessException(BusinessException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        log.warn("业务异常：code={}, message={}", errorCode.getCode(), exception.getMessage());

        return ApiResponse.failure(
                errorCode.getCode(),
                exception.getMessage()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<Void> handleIllegalArgumentException(IllegalArgumentException exception) {
        log.warn("非法请求：message={}", exception.getMessage());

        return ApiResponse.failure(
                ErrorCode.INVALID_REQUEST.getCode(),
                exception.getMessage()
        );
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception exception) {
        log.error("未处理的系统异常", exception);

        return ApiResponse.failure(
                ErrorCode.INTERNAL_ERROR.getCode(),
                ErrorCode.INTERNAL_ERROR.getDefaultMessage()
        );
    }
}
