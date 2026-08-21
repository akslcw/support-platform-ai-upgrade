# ST07-03 检查记录

> 状态：通过

- 默认配置下 echo：通过（200）
- 环境变量覆盖后，Java 实际连接的地址：`http://localhost:8999`
- 不可用地址下的 Java 响应状态码：502
- 恢复配置后 echo：通过（恢复默认配置时已验证 200）
- Python 422 错误响应符合统一 error 结构：通过

## 已完成实现

- 契约文档：`docs/ai-api-contract.md`；
- Python：新增 `schemas/common.py`、`schemas/ai.py`，并把请求校验错误统一为 `422 + VALIDATION_ERROR`；
- Java：新增四类 AI DTO 和公共 DTO；
- Java：`AiDemoClient` 的 Base URL、连接超时、请求超时改为 `AiServiceProperties` 和环境变量覆盖；
- Java 默认配置：`AI_SERVICE_BASE_URL`、`AI_SERVICE_CONNECT_TIMEOUT`、`AI_SERVICE_REQUEST_TIMEOUT`。
