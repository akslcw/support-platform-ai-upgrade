package com.example.support.ai;

public class AiServiceException extends RuntimeException {

    private final AiFailureType failureType;
    private final Integer upstreamStatus;

    private AiServiceException(String message, AiFailureType failureType, Integer upstreamStatus, Throwable cause) {
        super(message, cause);
        this.failureType = failureType;
        this.upstreamStatus = upstreamStatus;
    }

    public static AiServiceException connectionFailed(Throwable cause) {
        return new AiServiceException("AI 服务连接失败", AiFailureType.UNAVAILABLE, null, cause);
    }

    public static AiServiceException timedOut(Throwable cause) {
        return new AiServiceException("AI 服务响应超时", AiFailureType.TIMEOUT, null, cause);
    }

    public static AiServiceException unexpectedStatus(int statusCode) {
        return new AiServiceException("AI 服务返回异常状态：" + statusCode, AiFailureType.UPSTREAM_ERROR, statusCode, null);
    }

    public static AiServiceException invalidResponse(Throwable cause) {
        return new AiServiceException("AI 服务响应格式不正确", AiFailureType.INVALID_RESPONSE, null, cause);
    }

    public boolean isTimeout() {
        return failureType == AiFailureType.TIMEOUT;
    }

    public AiFailureType failureType() { return failureType; }
    public Integer upstreamStatus() { return upstreamStatus; }
}
