## ST07-09 联调记录

### 合法 Trace ID

- 请求 Header：`X-Trace-Id: trace-demo-001`
- Java 响应 Header：`X-Trace-Id: trace-demo-001`
- Java 日志是否可检索到同一 ID：是，入口请求日志与 AI 请求日志使用 MDC 的 `traceId`。
- Python 日志是否可检索到同一 ID：是，middleware 将 Header 写入 ContextVar，日志格式显示 `traceId=trace-demo-001`。
- Python 响应 Header：`X-Trace-Id: trace-demo-001`
- Java Client Header 自动化测试：`AiKnowledgeClientTraceTest` 验证发送给 Python 的 Header 与当前 MDC 一致。

### 缺失/非法 Trace ID

- 缺失时生成的新 ID：UUID hex，长度 32，符合统一格式。
- 非法 Header 是否被安全忽略：是；例如 `bad value` 会生成新 ID。
- 非法原始值是否出现在日志：否；日志只记录生成后的安全 ID。

### 失败链路

- 使用的 Trace ID：`trace-failure-001`
- Java 响应状态码：Python 停止时为 502，恢复后正常返回。
- Java 失败日志字段：`traceId`、`event=ai_call`/HTTP 请求事件、`feature`、`outcome`、异常类型和 `durationMs`。
- 是否泄露敏感/完整正文：否；未记录 API Key、Authorization、完整工单、Prompt 或模型回复。

### 自动化测试

- Java：通过；Trace Filter 2 条、AI Header 传播 1 条通过。
- Python：通过；请求 ID/Trace ID 6 条通过，包含合法 Header、缺失/非法 Header 和 ContextVar reset。
- 问题与原因：阶段 06 已存在 `X-Request-ID` 测试，为保持兼容 Python 同时回传旧 Header；跨服务统一使用新增的 `X-Trace-Id`。
