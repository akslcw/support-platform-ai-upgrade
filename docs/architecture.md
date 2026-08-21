# 工单系统 AI 升级版：架构与集成目标

> 说明：本文前半部分保留 ST07-01 的起点设计与当时接口快照；实现时以 `docs/ai-api-contract.md`、ST07-09～12 约定和根目录 README 的最终边界为准。尤其是：文章草稿不自动创建/发布/索引；第一版不引入自动重试；RAG 无答案是正常结果。

## 1. 项目目标

本项目在已有的企业工单与知识库平台上增加 AI 辅助能力，帮助支持人员更快理解和处理工单。AI 的职责是提供分类建议、摘要、回复草稿和知识库问答，不取代用户、权限、工单状态流转等传统业务规则。

第一版的直接受益者是处理工单的支持人员：他们能获得建议，但仍然由人或 Java 业务规则确认最终操作。系统必须保证 Python AI 服务不可用时，已有的创建、查看、编辑、指派和关闭工单功能仍可使用。

## 2. 当前系统来源

| 项目 | 实际路径 | 当前作用 |
|---|---|---|
| Java 工单业务系统 | `E:\code\ai_agent\work\stage05\support-platform-deployable` | Spring Boot 单体系统，负责用户、权限、工单、评论、知识库、通知、审计与 MySQL 业务数据。 |
| Python AI 服务 | `E:\code\ai_agent\work\stage06\ai-capability-service` | FastAPI 服务，负责模型调用、工单分类、文档索引、检索、RAG 与工具调用。 |

Java 服务拥有的业务真实数据包括用户、角色和权限、工单、评论/内部备注、工单状态、负责人、知识库文章、通知、审计日志和满意度评价。MySQL 是这些数据的唯一业务事实来源。

Python 服务当前已提供的相关接口包括：

- `GET /health`：服务健康检查；
- `POST /api/tickets/classify`：根据 `title` 与 `description` 返回分类、优先级建议、理由、模型名和耗时；
- `POST /api/rag/answer`：根据问题检索本地知识文档后回答，并返回来源片段；
- 以及聊天、文档导入、建立索引、检索和受控工具调用接口。

## 3. 服务职责边界

| Java 工单系统负责 | Python AI 服务负责 | 不允许由 AI 直接做 |
|---|---|---|
| 登录、鉴权、角色和数据权限校验 | Prompt 模板、模型调用与模型参数管理 | 绕过 Java 权限读取工单或知识库 |
| 创建、编辑、指派、关闭工单及状态流转 | 工单分类建议、摘要、回复建议生成 | 直接连接 MySQL 修改工单、评论或用户数据 |
| 读取/保存 MySQL 中的业务真实数据 | 文档加载、切分、向量检索与 RAG 回答 | 自动发送正式回复、自动关闭工单 |
| 决定何时调用 AI、传递哪些已脱敏上下文 | 返回结构化 AI 结果和明确错误响应 | 把模型输出直接当作状态、优先级或权限最终决策 |
| 超时、降级、调用审计和面向前端的错误提示 | 对自身模型/检索失败进行可识别的错误返回 | 记录 API Key、密码或完整敏感业务正文到日志 |

边界原则：Java 是业务事实拥有者，Python 是独立的 AI 能力提供者。两者只通过 HTTP 和 JSON 契约通信。

## 4. 第一版 AI 功能清单

| 功能 | 触发时机 | Java 传给 Python 的输入 | Python 输出 | 最终确认方式 |
|---|---|---|---|---|
| 工单分类建议 | 创建工单后或处理人主动点击“获取建议” | 工单标题、描述；不含密码和 Token | 建议分类、建议优先级、理由、模型名、耗时 | Java 展示建议；处理人确认或自行修改分类/优先级 |
| 工单摘要 | 处理人打开长工单或主动点击“生成摘要” | 标题、描述、必要的评论摘要 | 简短摘要、关键问题、模型信息 | 只读展示；不直接改写工单正文 |
| 回复建议 | 处理人点击“生成回复建议” | 工单上下文、用户可见评论、处理要求 | 回复草稿、可选注意事项 | 处理人编辑和确认；Java 再按权限保存正式评论 |
| 知识库问答 | 处理人针对工单提问或搜索处理方案 | 问题、允许查询的知识库范围 | 回答、来源片段、相似度/置信提示 | 作为辅助参考；处理人核对来源后处理工单 |
| 知识库文章草稿 | 已解决工单被人工选择为可沉淀案例 | 已脱敏的工单结论、处理步骤 | 标题、正文草稿、标签建议 | 人工审核后，Java 才创建或发布知识库文章 |

第一版明确不做：AI 自动关闭工单、自动发送正式回复、直接读写 Java 的 MySQL、复杂多 Agent 工作流、把所有业务判断交给模型。

## 5. 调用链

### 5.1 成功路径：生成回复建议

```text
处理人点击“生成回复建议”
  -> Java 校验登录状态、角色权限和工单是否存在
  -> Java 读取该工单可被当前用户查看的标题、描述和评论上下文
  -> Java 过滤密码、Token、隐私字段，并组装 AI 请求 JSON
  -> Java 通过 HTTP 调用 Python AI 服务的回复建议接口
  -> Python 组装 Prompt，调用模型并校验返回结构
  -> Python 返回回复草稿、模型信息和请求标识
  -> Java 记录 AI 调用结果，并把“建议”返回给前端
  -> 处理人编辑或确认草稿
  -> Java 再通过原有权限和业务规则保存正式评论
```

### 5.2 失败路径：Python AI 服务不可用

```text
Java 尝试调用 Python AI 服务
  -> 连接失败、超时、收到 5xx，或响应 JSON 不符合契约
  -> Java 将本次调用标记为失败，并记录安全的调用日志/审计信息
  -> Java 返回明确的降级提示：AI 建议暂时不可用，请稍后重试
  -> 前端仍显示原工单，处理人仍可手工填写和提交回复
  -> 创建、查看、编辑、指派和关闭工单继续按原有业务流程运行
```

失败结果不应被写成“工单保存失败”，因为 AI 调用和工单真实数据保存是两个不同的业务动作。

## 6. 初步接口清单

本表只定义能力边界。精确 JSON 字段、错误格式、HTTP 状态码和版本策略在 ST07-03 固化。

| 能力 | 暂定方法与路径 | Java 传递内容 | Python 返回内容 |
|---|---|---|---|
| 健康检查 | `GET /health` | 无 | 服务状态、服务名、阶段标识 |
| 分类建议 | `POST /api/tickets/classify` | 标题、描述 | 分类、优先级、理由、模型名、耗时 |
| 工单摘要 | `POST /api/tickets/summary` | 标题、描述、已允许的评论上下文 | 摘要、关键点、模型名、耗时、请求标识 |
| 回复建议 | `POST /api/tickets/reply-suggestion` | 工单上下文、处理要求 | 回复草稿、注意事项、模型名、耗时、请求标识 |
| 知识库问答 | `POST /api/rag/answer` | 问题、检索数量、最低相似度 | 回答、来源片段、检索数量、模型名、耗时 |
| 知识库文章草稿 | `POST /api/knowledge/article-draft` | 已脱敏的解决过程、目标模板 | 标题、正文草稿、标签建议、模型信息 |

现有阶段 06 已实现健康检查、分类和 RAG 问答。摘要、回复建议和文章草稿是阶段 07 将逐步新增或适配的能力。

## 7. 失败与降级原则

1. **AI 调用超时**：Java 返回“AI 建议暂时不可用，请稍后重试”，不泄露内部地址、堆栈或模型信息。
2. **Python 返回 500 或网络异常**：Java 记录失败原因类别和 request/trace id；工单查看、编辑等已有业务功能不受影响。
3. **AI 返回空答案或低质量建议**：Java 将其视为“无可用建议”而不是业务失败；前端提示处理人自行处理，并保留原工单数据。
4. **响应结构不符合契约**：Java 视为下游服务异常，不能解析后直接使用，更不能写入业务字段。
5. **数据最小化**：只把实现 AI 目标所需的上下文传给 Python；不传密码、Token、数据库连接信息、完整身份信息及无关隐私字段。
6. **日志最小化**：日志记录调用类型、结果、耗时、错误类别和 trace id；不记录密钥、完整 Prompt 或敏感正文。

## 8. 当前风险与后续处理

| 风险 | 影响 | 后续处理单元 |
|---|---|---|
| Java 调用 Python 时超时或连接失败 | AI 功能不可用，可能拖慢用户请求 | ST07-02、ST07-10 |
| 两端字段、成功格式或错误格式不一致 | Java 无法稳定解析 AI 响应 | ST07-03 |
| 模型建议错误或不确定 | 可能误导处理人 | ST07-04～ST07-08、ST07-16 |
| AI 服务失败影响工单主流程 | 核心传统业务可用性下降 | ST07-10 |
| 跨服务排障困难 | 无法定位一次调用在哪端失败 | ST07-09、ST07-11 |
| Java、Python、MySQL 联调环境不一致 | 本地/部署环境无法一起启动 | ST07-13 |

## 9. 设计判断题：已确认结论

1. Java 不能直接把模型输出写入 `ticket.status` 或 `ticket.priority`，因为模型结果只是概率性建议；状态和优先级会影响权限、流程、通知和审计，必须由 Java 的业务规则及有权限的人确认。
2. Python 不应直接连接 Java 的 MySQL 修改工单，因为这样会绕开 Java 的权限、事务、乐观锁和审计逻辑，也让业务规则分散到两个服务。
3. 分类建议失败时，创建工单仍应成功。创建工单是核心业务；分类建议是可降级的辅助能力，可以让处理人手工选择。
4. AI 建议是暂时的、可编辑的推荐结果；正式回复是经过权限校验、人工确认并由 Java 保存的业务记录。
5. 需要记录 AI 调用结果和失败，是为了审计、定位跨服务问题、评估质量和分析超时；一行普通日志不能可靠关联到具体工单和调用结果。
6. 必须设置超时，否则 Java 请求线程可能长期等待 Python 或模型，最终耗尽服务器资源并影响普通工单接口。
7. 不能原样传递全部工单历史、密码、Token 或隐私字段，因为模型服务和日志可能扩大敏感数据暴露范围；应只传完成当前能力所需的最少且已脱敏信息。
8. Python 返回不符合约定的 JSON 时，Java 应把它当成下游服务异常处理，记录失败并走降级提示，不能猜测字段含义或直接使用。

## 10. ST07-01 完成结论

阶段 07 的服务边界、首版功能范围、调用方向和 AI 不可用时的降级原则已经定义。下一步进入 ST07-02，在 Java 侧学习并实现最小 HTTP Client 调用；此时还不把 AI 结果写入工单业务流程。

## ST07-04 接入说明

- 工单读取入口：`TicketService.findById`；
- 评论读取入口：`TicketCommentService.findComments`；
- 当前分类字段/枚举：项目暂未提供独立分类字段，只有 `priority`，本节不修改它；
- 当前用户/权限校验入口：`CurrentUserService` 与 `PermissionChecker.requirePermission(..., TICKET_HANDLE)`；
- 本节允许分类列表：`ACCOUNT`、`NETWORK`、`SOFTWARE`、`OTHER`，由 Java 常量定义。

## ST07-05 摘要上下文规则

- 仅使用当前用户通过 `TicketCommentService.findComments` 有权查看的评论；
- Mapper 已按 `created_at ASC, id ASC` 返回评论；
- 标题和描述始终保留；评论总字符数最多 12000；
- 超长时从最新评论开始选择完整评论，最终重新按时间升序发送；
- 内部备注是否可见由现有 `TICKET_HANDLE` 权限决定，未授权用户不会进入摘要接口。

## ST07-06 回复建议接入说明

- 当前正式评论的创建入口：`TicketCommentService.addComment`；
- 创建正式评论时已有校验：工单存在、关闭状态限制、内部备注需 `TICKET_HANDLE` 权限、审计日志；
- 评论区分普通评论和 `internalNote`；
- 发送给 AI 的回复建议上下文只包含 `internalNote=false` 的评论；
- 本节支持的 tone：`PROFESSIONAL`、`FRIENDLY`；
- 本节明确不做：AI 自动创建评论。

## ST07-07 RAG 接入说明

- Java 入口为 `POST /api/knowledge/ai/answer`，只负责登录校验、参数校验和调用 Python；Java 不直接访问向量库。
- Python 入口为 `POST /api/v1/ai/knowledge-answer`。检索由 `SearchService` 和 JSON 向量存储完成，答案由模型根据检索到的文档块生成。
- 每个引用都由 Python 根据真实 `SearchResult` 组装，包含 `documentId`、标题、`chunkIndex` 和摘录；模型只能返回它使用的块序号，不能自行伪造文档 ID 或标题。
- 当检索结果为空（当前默认最低相似度为 `0.40`）时，Python 直接返回 `hasAnswer=false`、正常业务答案和空引用，不调用模型。
- 当前只索引公共知识文档：`data/documents/password_reset.md` 与 `data/documents/vpn_access.txt`。本节不把工单内部备注、用户私有资料或管理文档加入索引。
- Java 只允许登录用户调用；当前文档索引是公共范围。未来若加入私有知识库，必须在检索阶段增加文档级权限过滤，不能只依赖模型提示词。

## ST07-08 知识库草稿接入说明

- 允许生成草稿的工单状态：`RESOLVED`、`CLOSED`。
- 工单状态校验入口：Java `KnowledgeArticleDraftService`；校验通过后才调用 Python。
- 可发送给 AI 的评论筛选规则：复用 `TicketAiContextFactory.createPublic`，只发送普通评论，不发送 `internalNote`。
- 明确排除的信息：内部备注、密码、Token、个人资料和无关敏感信息；模型输出仍需人工复核。
- 当前文章创建入口：`KnowledgeArticleService.createArticle` 对应原有知识库文章接口；本节不调用。
- 当前文章发布入口：`KnowledgeArticleService.publish` 对应原有发布流程；本节不调用。
- 当前 RAG 索引入口：Python 文档索引接口；本节不调用。
- 本节只返回 AI 文章草稿预览，不自动创建文章、不发布、不更新向量索引。

## ST07-09 Trace ID 与日志约定

- Header 名：`X-Trace-Id`。
- 合法格式：`^[A-Za-z0-9-]{8,64}$`；缺失或非法值不写入日志，系统生成新的 UUID。
- Java：入口 Filter 解析/生成并写入 MDC，转发到 Python，响应头返回，`finally` 清理 MDC。
- Python：middleware 使用 `ContextVar` 保存当前值，响应头返回，并在 `finally` 中 reset token。
- 日志最小字段：`service`、`traceId`、`event`、`feature`、`outcome`、`status`、`durationMs`（按事件需要记录）。
- 禁止记录：API Key、Authorization、完整工单/评论、完整 Prompt、完整模型回复和非法原始 trace id。
- 当前范围：同步 Java → Python HTTP 链路；异步任务的上下文传递留给 ST07-12。

## ST07-10 超时、错误映射与降级约定

### 超时关系

- Python 模型 timeout：默认 6 秒（由 `MODEL_TIMEOUT_SECONDS` 外部配置；当前本地 `.env` 可覆盖为 20 秒）。
- Java → Python connect timeout：2 秒。
- Java → Python request timeout：默认 8 秒（由 `AI_SERVICE_REQUEST_TIMEOUT` 外部配置）。
- 说明：默认配置满足内层 6 秒 < 外层 8 秒；实际覆盖配置也必须保持该关系。

### Java 对外 AI 错误

| 条件 | HTTP | error.code | 对外 message |
|---|---:|---|---|
| Java 等待 Python 超时 | 504 | `AI_SERVICE_TIMEOUT` | AI 功能响应超时，请稍后重试。 |
| Python 不可达/连接失败 | 502 | `AI_SERVICE_UNAVAILABLE` | AI 功能暂不可用，请稍后重试。 |
| Python 返回非 2xx | 502 | `AI_SERVICE_UNAVAILABLE` | AI 功能暂不可用，请稍后重试。 |
| Python 响应格式异常 | 502 | `AI_SERVICE_UNAVAILABLE` | AI 功能暂不可用，请稍后重试。 |

Java 内部使用 `AiFailureType` 区分 `TIMEOUT`、`UNAVAILABLE`、`UPSTREAM_ERROR`、`INVALID_RESPONSE`；对外不返回 Python 原始 body、URL、堆栈或密钥。

### Python 错误边界

- 模型超时：504 + `UPSTREAM_MODEL_TIMEOUT`；模型失败或坏输出：502 + `UPSTREAM_MODEL_ERROR`；检索器异常：502 + `RETRIEVAL_ERROR`；参数错误：422 + `VALIDATION_ERROR`；未预期异常：500 + `INTERNAL_ERROR`。
- RAG `hasAnswer=false` 是检索成功但没有足够依据的正常 200，不属于故障。

### 降级原则

- 分类、摘要、回复建议、RAG 和文章草稿可单独失败；失败时不伪造结果，不修改工单、评论、文章或索引。
- 工单 CRUD、正式评论、原知识库查询与发布流程不依赖 AI Client，AI 故障不影响这些传统业务。
- 本节不加入自动重试、熔断器或审计表。

## ST07-11 AI 调用审计约定

- 表名：`ai_call_records`；Java 是唯一写入方，Python 不连接 Java MySQL。
- 每次真正进入 AI Client 的用户可见调用最多写一条记录，成功和失败都记录；工单不存在、权限失败或参数错误且未调用 AI 时不写记录。
- 记录字段包括 `traceId`、固定 `feature`、`outcome`、`resultKind`、可选 `ticketId/userId`、耗时、上游状态、失败类型和受限 `resultMetadata`。
- RAG 无答案记录为 `SUCCESS + NO_ANSWER`，不是失败。
- metadata 由 Java 白名单构造，序列化最大 1000 字符；不保存完整工单、评论、问题、Prompt、模型全文或密钥。
- 审计写入采用 best effort；写入失败记录 `auditRecordFailed=true` 和 traceId，不覆盖已经成功的 AI 结果。
- 审计查询接口为 `GET /api/tickets/{ticketId}/ai/call-records`，复用 `AUDIT_VIEW` 内部权限，支持分页和按时间倒序。

## ST07-12 异步文章草稿任务约定

- 文章草稿提交接口返回 `202 Accepted` 和 `taskId`；分类、摘要、回复建议与 RAG 仍保持同步。
- 任务状态只允许 `PENDING -> RUNNING -> SUCCEEDED/FAILED`。队列满、源工单状态不合格、AI 超时/不可用和内部异常都进入 `FAILED`，不伪造草稿。
- 提交时保存 `parentTraceId`，worker 执行时生成新的 `executionTraceId` 并写入 MDC，再通过 `X-Trace-Id` 传给 Python；响应不暴露这两个内部字段。
- worker 重新读取工单；若版本或更新时间变化，设置 `sourceChanged=true`，但使用当前允许的公开上下文继续生成。若当前状态不再是 `RESOLVED/CLOSED`，失败码为 `TASK_SOURCE_NOT_ELIGIBLE`。
- 线程池固定为 core=2、max=4、queue=8、线程前缀 `ai-task-`，拒绝策略为 `AbortPolicy`；不引入消息队列、自动重试或取消接口。
- 查询任务只允许提交者或具有 `AUDIT_VIEW` 的内部用户；运行中不返回结果，失败只返回安全错误码和提示。
- 启动时将遗留的 `PENDING/RUNNING` 标记为 `TASK_INTERRUPTED_BY_RESTART`。成功结果仅保存草稿字段，绝不自动创建文章、发布文章或进入 RAG 索引。

## ST07-13 Compose 部署约定

- Compose service 固定为 `mysql`、`java-service`、`python-ai-service`，三者使用同一默认网络；Java 通过 `mysql:3306` 和 `http://python-ai-service:8000` 访问内部服务。
- 宿主机默认只映射 Java `8080`；Python 和 MySQL 不需要发布端口。
- 三个服务都配置 healthcheck；`depends_on: service_healthy` 只负责启动等待，不能替代 migration 和端到端 smoke test。
- `mysql_data` 是 named volume，普通 `docker compose down/up` 保留数据；`down -v` 会删除数据且不等同于备份。
- `MODEL_API_KEY` 只注入 Python；`.env` 不进入镜像和 Git，Java 不读取模型 Key。
- Java 使用 docker profile；Python 监听 `0.0.0.0:8000`，以便同网络其他容器访问。
