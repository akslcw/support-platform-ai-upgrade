# 工单系统 AI 升级版

一个以 Spring Boot 为传统业务核心、以 FastAPI 提供 AI/RAG 能力的工单与知识库项目。目标不是把模型当成业务决策者，而是在权限、审计、超时和降级边界内，让 AI 帮助支持人员更快处理工单。

## 项目价值

- Java 管理登录、权限、工单、评论、知识库、MySQL、审计和对外 API。
- Python 管理 Prompt、模型调用、RAG、结构化输出和二次校验。
- 分类、摘要、回复、RAG、文章草稿和待补充信息检查均是**建议**；不会自动改工单、自动发评论、自动发布文章或绕过权限。
- AI 服务故障时，工单创建、查询、编辑、评论等核心传统业务仍然可用。

## 架构

```text
浏览器 / API 调用方
        |
        v
Spring Boot
鉴权 · 工单业务 · MySQL · 审计 · 错误映射
        |  HTTP + JSON + X-Trace-Id
        v
FastAPI
契约校验 · Prompt · 模型调用 · RAG · 输出校验
        |                         |
        v                         v
     模型 API                 向量检索/公共知识文档
```

Java 是业务事实和权限的唯一入口；Python 不直接连接 Java 的 MySQL。模型输出只在通过受限 DTO/Schema 校验后作为建议返回。

## 目录结构

```text
support-platform-ai-upgrade/
├─ java-service/                 # Spring Boot 传统业务服务
├─ python-ai-service/            # FastAPI AI / RAG 服务
├─ docker-compose.yml            # Java + Python + MySQL 一键联调
├─ .env.example                  # 配置示例，不含真实密钥
├─ docs/                         # 架构、契约、验收、测试与评估资料
└─ README-demo.md                # 5～8 分钟演示脚本
```

## AI 功能

| 功能 | 输入 → 输出 | 是否自动写业务数据 |
| --- | --- | --- |
| 工单分类建议 | 工单上下文 → 允许分类与理由 | 否 |
| 工单摘要 | 可见工单和公开评论 → 摘要与要点 | 否 |
| 回复建议 | 工单与公开评论 → 可编辑回复草稿 | 否；正式评论仍走 Java 业务流程 |
| RAG 问答 | 问题 → 有引用的答案，或无答案 | 否 |
| 知识库文章草稿 | 已解决工单 → Markdown 草稿与标签建议 | 否；不自动创建、发布或索引 |
| 待补充信息检查 | 工单上下文 → 预定义缺失字段与提问建议 | 否；不自动发消息 |

## 可靠性边界

- 每次 Java → Python 调用通过 `X-Trace-Id` 可追踪。
- Java 请求 Python 超时返回安全的 504；Python 不可达、上游失败或返回非法结构时返回安全的 502。
- RAG 找不到可靠依据是正常 200 结果：`hasAnswer=false`，不编造回答。
- 审计记录功能、结果类型、耗时、状态和 Trace ID；不记录 API Key、完整 Prompt、完整工单或模型原始回复。
- 文章草稿等长任务使用异步任务状态；不会把未完成任务伪装为成功。

## 本地启动

以 [Compose 部署说明](docs/compose-deployment.md) 为准。启动前复制 `.env.example` 为本地 `.env`，只在 Python AI 服务中配置 `MODEL_API_KEY`；不要提交 `.env`、真实密码或密钥。

```text
docker compose up --build
```

首次运行前先在 `java-service` 目录执行 `mvnw.cmd -DskipTests package`（Linux/macOS 使用 `./mvnw -DskipTests package`），然后执行 Compose；项目不依赖目录之外的 stage05/stage06 文件。

容器内部使用服务名 `mysql`、`java-service`、`python-ai-service` 通信；不要在容器内把 `localhost` 当成另一个服务。

## 文档入口

- [最终架构与职责](docs/architecture.md)
- [Java ↔ Python API 契约](docs/ai-api-contract.md)
- [部署与 Compose 联调](docs/compose-deployment.md)
- [端到端验收记录](docs/acceptance.md)
- [高价值测试策略](docs/test-strategy.md)
- [AI 质量评估样例](docs/ai-evaluation-cases.md) 与 [质量报告](docs/ai-evaluation-report.md)
- [独立功能提案：待补充信息检查](docs/st07-17-proposal.md)
- [5～8 分钟演示脚本](README-demo.md)
- [阶段复盘](docs/stage07-retrospective.md)

## 已知限制

- 当前质量评估使用 mock provider，不能替代真实模型上线前评估。
- RAG 当前只检索公共知识文档；引用存在不等于回答一定正确。
- 固定评估样例规模有限；模型、Prompt 或索引变更后需要重新评估。
- 异步任务使用本地线程池，不包含消息队列、取消、自动重试或完整性能压测。

## 演示与结项

先按 [README-demo.md](README-demo.md) 走通演示，再以 [验收记录](docs/acceptance.md) 和 [质量报告](docs/ai-evaluation-report.md) 核对结果。阶段结项不以文档数量判断，而以实际运行、关键失败路径和项目讲解能力为准。
