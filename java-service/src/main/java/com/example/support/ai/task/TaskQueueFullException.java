package com.example.support.ai.task;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class TaskQueueFullException extends RuntimeException {
    public TaskQueueFullException() { super("异步任务队列繁忙，请稍后重新提交"); }
}
