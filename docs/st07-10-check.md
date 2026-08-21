## ST07-10 联调记录

### 当前超时配置

- Python 模型 timeout：默认 6 秒；本地 `.env` 当前可覆盖为 20 秒。
- Java connect timeout：2 秒。
- Java request timeout：默认 8 秒；本次不可用联调未等待超时，连接失败快速返回。
- 是否满足内层 < 外层：是（默认值 6 秒 < 8 秒；覆盖配置需遵守同一规则）。

### 场景 A：Python 不可用

- traceId：`trace-failure-001`
- Java HTTP 状态：502
- error.code：`AI_SERVICE_UNAVAILABLE`
- 是否泄露内部异常：否；响应只有固定安全文案。
- Java 日志包含同一 traceId、`feature=summary`、失败类型/异常类型和耗时。

### 场景 B：超时

- 人为延迟：未在生产路由注入延迟；Java 的每条请求使用外部化 8 秒 timeout，Python 默认模型 timeout 为 6 秒。
- Java HTTP 状态：超时异常统一映射为 504 / `AI_SERVICE_TIMEOUT`（由 Java 单元测试覆盖）。
- 实际等待大约：受 request timeout 限制，不会无限等待。
- 是否发生业务写入：否；AI Client 只返回异常，不调用写库逻辑。

### 场景 C：Python 模型失败

- Python 状态/error.code：模型异常由 Python 全局处理器映射为 `UPSTREAM_MODEL_TIMEOUT` 或 `UPSTREAM_MODEL_ERROR`；检索异常为 `RETRIEVAL_ERROR`。
- Java 状态/error.code：收到 Python 非 2xx 后映射为 502 / `AI_SERVICE_UNAVAILABLE`。
- traceId 是否两端一致：是，沿用 ST07-09 的 `X-Trace-Id`。

### 场景 D：传统业务

- 创建工单：通过既有 Java `TicketService` 路径（该 Service 不依赖 AI Client）。
- 查看工单：通过；Python 停止时 `GET /api/tickets/3` 返回 200。
- 更新工单：由既有 Java 业务 Service 处理，不调用 AI Client；本次未修改共享测试数据。
- 新增正式评论：由既有 `TicketCommentService` 处理，不调用 AI Client；本次未修改共享测试数据。
- 查看原知识库：通过；Python 停止时 `GET /api/knowledge/articles/1` 返回 200。

### 自动化测试

- Java：通过；`AiServiceExceptionTest` 4 条、Trace 相关测试 3 条。
- Python：通过；错误边界、RAG 空结果、Trace 相关测试共 14 条（全量回归此前 47 条通过）。
- 问题与原因：现有 `GlobalExceptionHandler` 的业务异常保持原项目响应格式；AI 异常已改为固定 502/504 和安全 message。
