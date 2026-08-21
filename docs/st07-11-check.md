## ST07-11 联调记录

### 数据库

- migration 文件：`E:\code\ai_agent\work\stage05\support-platform-deployable\sql\migration\V7__create_ai_call_records.sql`
- 表是否创建：是，`ai_call_records`
- 索引是否创建：是；trace、ticket+created、user+created、feature+outcome+created 四组索引已用 MySQL `SHOW INDEX` 验证。

### 调用记录

| 场景 | traceId | feature | outcome | resultKind | ticketId | failureType | metadata 是否安全 |
|---|---|---|---|---|---:|---|---|
| 成功摘要 | `audit-summary-001` | `SUMMARY` | `SUCCESS` | `SUMMARY` | 3 | 空 | 是，仅长度和关键点数量 |
| RAG 无答案 | `audit-rag-001` | `KNOWLEDGE_ANSWER` | `SUCCESS` | `NO_ANSWER` | 空 | 空 | 是，仅 `hasAnswer=false/citationCount=0` |
| Python 不可用 | `trace-failure-001` | `SUMMARY` | `FAILURE` | `NONE` | 3 | `UNAVAILABLE` | 是，无正文和原始错误 |
| 成功分类 | `audit-classification-001` | `CLASSIFICATION` | `SUCCESS` | `SUGGESTION` | 3 | 空 | 是，仅分类和 confidence |

审计查询返回的摘要记录示例：

```text
feature=SUMMARY outcome=SUCCESS resultKind=SUMMARY ticketId=3
traceId=audit-summary-001 metadata={"summaryLength":17,"keyPointCount":0}
```

### 查询权限

- 内部角色查询：通过；用户 1（具有 `AUDIT_VIEW`）可分页查询工单 3 的记录。
- 无权限用户查询：通过拒绝验证；用户 2 返回 `FORBIDDEN`。
- 分页与排序：通过；接口限制 `size` 为 1～100，按 `created_at DESC, id DESC` 查询。

### 自动化测试

- Java：通过；AI 错误映射、审计 Service、摘要/文章/RAG 业务接入测试通过。
- 数据库/Repository：通过；实际创建表、索引并写入摘要及 RAG 无答案记录。
- 问题与原因：本项目没有自动执行 migration 的框架，因此同时维护 `sql/schema.sql` 和版本化 SQL 文件；部署时需由数据库迁移流程执行版本文件。
