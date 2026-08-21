# ST07-15 测试策略

| 测试层 | 位置/命令 | 保护的高价值规则 |
|---|---|---|
| Java Service 单元 | `stage05/.../src/test/java/com/example/support/ai`；`mvnw.cmd -Dtest=... test` | 权限、状态、无副作用、错误映射、异步状态机 |
| Java 契约 | `ContractFixtureTest` + `src/test/resources/contracts` | Python 字段名、类型、嵌套错误结构变化能被发现 |
| Python Service 单元 | `stage06/.../tests`；`.venv/Scripts/python -m pytest -q` | Pydantic 边界、非法模型输出、RAG 无答案不调用模型、危险 Markdown |
| Compose E2E | `docs/acceptance.md`；`docker compose up -d --build` | service name、health、Trace、降级和 volume 持久化 |
| 人工质量评估 | `ai-evaluation-cases.md`/`report.md` | 代码成功但 AI 内容错误、幻觉、引用不支持等质量风险 |

自动化测试不使用真实模型 Key：真实模型输出非确定、耗时和费用高；规则回归由 Fake/Mock 覆盖，真实模型质量由固定样例人工评估。

## 已补强的固定测试

- Java `ContractFixtureTest`：6 项；覆盖分类、RAG 无答案、错误嵌套、超时类型。
- Java `AiTaskWorkerTest`：2 项；成功和超时失败状态。
- Java `AiTaskQueryServiceTest`：2 项；提交者查询和不存在任务。
- Python `test_stage07_contracts.py`：6 项；分类枚举/置信度、摘要边界、回复空值、RAG 无答案、危险 Markdown。
- Python 既有关键测试：RAG 无检索不调用模型、伪造 sourceIndex 拒绝、统一错误处理、Trace middleware。

契约修改流程：先修改 `docs/ai-api-contract.md`，再同步三类 fixture 与 Java/Python 测试，最后执行两端测试和少量 Compose smoke。
