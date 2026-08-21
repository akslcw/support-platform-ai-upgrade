## ST07-08 联调记录

- 测试项目路径：`E:\code\ai_agent\work\stage05\support-platform-deployable` 与 `E:\code\ai_agent\work\stage06\ai-capability-service`
- 测试工单 ID：3（现有测试数据）
- 工单状态：`CLOSED`
- 允许状态规则：`RESOLVED`、`CLOSED`
- 草稿标题：`VPN 连接超时排查指南`
- 草稿标签：`VPN`、`网络`
- 草稿 warnings：`请人工确认版本要求和适用范围。`
- 是否将推测写成事实：否；Prompt 要求区分事实和推测，返回结果保留人工核对提醒。
- 是否泄露 internal/敏感信息：否；Java 使用 `createPublic`，排除 internal note。
- 调用前后文章数量：3 -> 3
- 调用前后工单/评论是否变化：否；工单状态、优先级、版本和评论数量均未变化。
- 是否自动进入 RAG 索引：否；`data/vector_store/index.json` 未被写入，草稿接口不调用索引服务。
- 未解决工单调用结果：工单 2 为 `PROCESSING`，Java 返回 `INVALID_REQUEST` 业务错误，未进入 Python 调用；当前项目全局异常处理以统一 JSON 返回，HTTP 状态表现为 200。
- Python 停止时 Java 状态码：502，错误码 `AI_SERVICE_UNAVAILABLE`；Python 恢复后再次生成成功。
- Java 测试：通过；`KnowledgeArticleDraftServiceTest` 3 条通过。
- Python 测试：通过；草稿相关测试及 ST07-07 回归测试共 8 条通过。
- 问题与原因：现有测试数据没有“已解决的 VPN 工单”，本次使用已有 CLOSED 工单验证状态门禁和无副作用，Python 使用 mock 模型验证结构化链路；正式模型质量仍需人工审核。
