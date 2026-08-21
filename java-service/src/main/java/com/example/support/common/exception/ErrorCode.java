package com.example.support.common.exception;

public enum ErrorCode {

    CONFLICT("CONFLICT", "数据已被其他操作修改，请刷新后重试"),
    INVALID_REQUEST("INVALID_REQUEST", "请求参数不正确"),
    UNAUTHORIZED("UNAUTHORIZED", "用户未认证"),
    FORBIDDEN("FORBIDDEN", "没有权限执行该操作"),
    NOT_FOUND("NOT_FOUND", "资源不存在"),
    BUSINESS_ERROR("BUSINESS_ERROR", "业务处理失败"),
    INTERNAL_ERROR("INTERNAL_ERROR", "系统内部错误");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
