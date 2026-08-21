## ST07-12 联调与验收记录

### 实现位置

- 迁移：`E:\code\ai_agent\work\stage05\support-platform-deployable\sql\migration\V8__create_ai_tasks.sql`
- 任务模型/Mapper：`src/main/java/com/example/support/ai/task/AiTask.java`、`AiTaskMapper.java`
- 提交服务与接口：`AiTaskSubmissionService.java`、`KnowledgeArticleDraftController.java`
- worker 与线程池：`AiTaskWorker.java`、`AiTaskAsyncConfig.java`
- 查询接口与重启恢复：`AiTaskController.java`、`AiTaskQueryService.java`、`AiTaskRecovery.java`

### 状态与安全边界

- `POST /api/tickets/{ticketId}/ai/knowledge-article-draft-tasks` 返回 202、任务 ID 和 `PENDING`。
- `GET /api/ai/tasks/{taskId}` 对提交者或 `AUDIT_VIEW` 用户开放；`PENDING/RUNNING` 不返回结果，`FAILED` 不返回堆栈、Prompt 或模型原文。
- worker 只接受 `RESOLVED/CLOSED`；结果只保存标题、正文、标签和警告，不创建/发布文章，也不索引 RAG。
- 线程池配置：core=2、max=4、queue=8、prefix=`ai-task-`、拒绝策略 `AbortPolicy`。

### 自动化测试

- Java 编译：通过（`mvnw.cmd -DskipTests compile`）。
- ST07-12 定向测试：通过；`AiTaskWorkerTest` 2 项、`AiTaskQueryServiceTest` 2 项，共 4 项。
- 测试覆盖：成功状态推进并限制结果字段、AI 超时安全失败、提交者查询运行中任务、任务不存在返回业务错误。

### 手工联调记录

已在 MySQL 执行 V8 迁移并完成以下场景：

| 场景 | 预期 |
|---|---|
| 已关闭工单正常提交 | 通过；taskId=`4fa2a986-18f0-4061-a46d-b512101c8f9b`，HTTP 202，最终 `SUCCEEDED` |
| Python 不可用 | 通过；taskId=`571fccb1-bef4-480f-a197-7248a8d48918`，HTTP 202，最终 `FAILED/AI_SERVICE_UNAVAILABLE` |
| 工单未解决 | 通过；ticketId=2 返回业务拒绝，SQL 中任务数量为 0 |
| 查询他人任务 | 通过；用户 3 查询用户 2 的任务返回 `FORBIDDEN` |
| 重启遗留任务 | 通过；taskId=`11111111-1111-4111-8111-111111111111` 启动后变为 `FAILED/TASK_INTERRUPTED_BY_RESTART` |

成功任务的脱敏数据库记录：

```text
status=SUCCEEDED
parent_trace_id=st0712-submit-001
execution_trace_id=f7202aa0-815b-434c-92dd-6da0997c5627
source_changed=0
```

### 待补充的真实环境数据

- Java、MySQL、Python mock 的真实联调已完成；联调期间服务已停止，MySQL 容器和临时代理按收尾流程关闭。
- 知识自检题尚未作答，暂记不确定题号：1–15。
