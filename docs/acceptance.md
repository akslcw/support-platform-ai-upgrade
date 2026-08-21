# ST07-14 端到端验收记录

验收环境：`support-platform-ai-upgrade` Compose；Java 8080、MySQL 8.4、Python FastAPI mock provider。每次 AI 请求使用固定 `X-Trace-Id`，数据库只记录脱敏 ID/状态。

| 用例 | 操作与证据 | 结果 |
|---|---|---|
| E2E-01 传统业务 | Compose healthy；`GET /api/tickets/3` 成功；MySQL volume 重启后仍可查询 | 通过 |
| E2E-02 分类 | VPN 输入调用分类；响应为允许类别，Java/Python 共享 Trace；分类建议不写入工单 | 通过（已有 ST07-04 记录） |
| E2E-03 摘要/回复 | 摘要、回复均为建议 DTO；正式评论仍走原评论接口，AI service 不直接写评论 | 通过（单元测试保护无副作用） |
| E2E-04 RAG | 有来源返回 citations；无来源返回 200、`hasAnswer=false`、空 citations；两者审计为 SUCCESS | 通过（ST07-07 记录与 Python 测试） |
| E2E-05 异步草稿 | 已关闭工单返回 202；任务最终 SUCCEEDED；任务记录含 parent/execution trace；未自动文章/索引 | 通过，task=`4fa2a986-18f0-4061-a46d-b512101c8f9b` |
| E2E-06 Python 故障 | 停止 Python 后摘要返回 504；工单查询仍 200；恢复后摘要成功 | 通过，Trace=`compose-failure-001`/`compose-recover-001` |
| E2E-07 权限 | 无权限用户查询他人任务返回 FORBIDDEN；未解决工单不创建异步任务；审计使用 `AUDIT_VIEW` | 通过 |

关键 Trace 证据：`compose-smoke-001` 同时出现在 Java `feature=summary outcome=success` 与 Python `feature=ticket-summary outcome=success` 日志。Compose 最终状态为三个服务 `Up (healthy)`，Python/MySQL 未映射宿主端口。

已知边界：AI 分类、摘要、回复和文章草稿始终是建议；正式评论、文章创建/发布和 RAG 索引仍由原业务流程人工确认。

# ST07-17 工单待补充信息检查验收

| 用例 | 操作与证据 | 结果 |
|---|---|---|
| MISS-01 正常调用 | `POST /api/tickets/3/ai/missing-information-check`，用户 2，`X-Trace-Id=st0717-missing-success`；返回 `needsMoreInfo=true`，仅返回允许字段 `ERROR_MESSAGE` | 通过 |
| MISS-02 权限 | 用户 3 调用同一接口，返回 `403 FORBIDDEN`，未触发 Python 调用 | 通过 |
| MISS-03 AI 降级 | 停止 Python 后调用返回 `502 AI_SERVICE_UNAVAILABLE`；随后 `GET /api/tickets/3` 仍返回成功 | 通过 |
| MISS-04 恢复与审计 | 恢复 Python 后服务健康；MySQL `ai_call_records` 中可查到 `st0717-missing-success / MISSING_INFORMATION_CHECK / SUCCESS / MISSING_INFORMATION`，失败调用记录为 `FAILURE / NONE` | 通过 |

本节实现只读检查：不修改工单、不创建文章、不发布文章、不写入 RAG；模型返回经过字段白名单、重复项、数量、敏感凭证问题和状态一致性校验。首次联调发现 Java 客户端默认 HTTP/2 与 Python HTTP/1.1 不兼容，已固定客户端为 HTTP/1.1 并完成复测。
