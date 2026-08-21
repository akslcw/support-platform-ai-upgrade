# AI API 契约（v1）

这份文档是 Java 与 Python 之间的外部通信约定；任一边修改字段、字段类型、必填性或错误格式前，都必须先更新契约并同步联调。

## 共同规则

- 本地 Base URL：`http://localhost:8000`
- 请求：`Content-Type: application/json; charset=utf-8`
- 路径版本：`/api/v1/ai/...`
- JSON 字段：camelCase
- 成功：2xx 和业务 JSON；失败：非 2xx 和统一错误 JSON。

```json
{"error":{"code":"VALIDATION_ERROR","message":"title 不能为空"}}
```

| 错误码 | HTTP | 含义 |
|---|---:|---|
| `VALIDATION_ERROR` | 422 | 字段为空、长度或取值不合法 |
| `NOT_FOUND` | 404 | 文档或资源不存在 |
| `UNSUPPORTED_OPERATION` | 400 | 能力或参数组合不支持 |
| `UPSTREAM_MODEL_ERROR` | 502 | Python 调用模型失败 |
| `INTERNAL_ERROR` | 500 | Python 未预期异常 |

Java 连接不到 Python 或等待超时不是 Python 错误响应；Java 分别向自己的调用方返回 502 或 504。

## 复用对象

`ticket`：

```json
{"title":"无法访问公司 VPN","description":"今天上午开始连接后一直超时。","comments":["已尝试重启客户端。"]}
```

| 字段 | 类型 | 规则 |
|---|---|---|
| `title` | string | 必填，去空白后非空，最大 200 |
| `description` | string | 必填，去空白后非空，最大 10000 |
| `comments` | string[] | 可选，默认 `[]`，每项最大 5000 |

`citation`：

```json
{"documentId":"vpn-guide","title":"VPN 连接排查指南","chunkIndex":2,"excerpt":"连接超时可先检查网络和客户端版本。"}
```

## 分类建议

`POST /api/v1/ai/ticket-classification`

```json
{"ticket":{"title":"无法访问公司 VPN","description":"连接超时。","comments":[]},"allowedCategories":["ACCOUNT","NETWORK","SOFTWARE","OTHER"]}
```

`allowedCategories` 必填且至少一个；取值必须为大写枚举。

```json
{"suggestedCategory":"NETWORK","reason":"内容描述了 VPN 连接超时问题。","confidence":0.82}
```

`confidence` 是 0～1 的参考信号，不能替代人工或 Java 业务判断。

## 工单摘要

`POST /api/v1/ai/ticket-summary`

```json
{"ticket":{"title":"无法访问公司 VPN","description":"连接超时。","comments":["已重启客户端。"]}}
```

```json
{"summary":"用户 VPN 连接超时，已重启客户端。","keyPoints":["连接超时","已重启客户端"]}
```

`summary` 必填；`keyPoints` 为字符串数组，没有内容时返回 `[]`。

## 回复建议

`POST /api/v1/ai/ticket-reply-suggestion`

```json
{"ticket":{"title":"无法访问公司 VPN","description":"连接超时。","comments":[]},"tone":"PROFESSIONAL"}
```

`tone` 可选，默认 `PROFESSIONAL`；允许 `PROFESSIONAL`、`FRIENDLY`。

```json
{"suggestedReply":"您好，请先确认 VPN 客户端版本并尝试切换网络。","warnings":[]}
```

回复只是草稿，Java 只能展示，不能自动写入正式评论。

## 知识库问答

`POST /api/v1/ai/knowledge-answer`

```json
{"question":"VPN 连接超时应该先检查什么？","topK":3}
```

`question` 必填、去空白后非空、最大 2000；`topK` 可选，范围 1～5，默认 3。

```json
{"hasAnswer":true,"answer":"可先检查网络、VPN 客户端版本和账号状态。","citations":[{"documentId":"vpn-guide","title":"VPN 连接排查指南","chunkIndex":2,"excerpt":"连接超时可先检查网络和客户端版本。"}]}
```

无可靠答案仍是正常响应：

```json
{"hasAnswer":false,"answer":"未在当前知识库中找到足够依据。","citations":[]}
```

## 知识库文章草稿

`POST /api/v1/ai/knowledge-article-draft`

请求只包含 Java 已筛选的公共工单上下文：

```json
{"ticket":{"title":"VPN 连接超时","description":"连接后一直超时。","comments":["更新客户端后连接恢复。"]}}
```

响应只表示 AI 草稿，不创建文章、不发布，也不进入 RAG 索引：

```json
{"draftTitle":"VPN 连接超时排查指南","draftContent":"## 现象\n...\n\n## 排查步骤\n1. ...","suggestedTags":["VPN","网络"],"warnings":["发布前请人工核对适用范围。"]}
```

标题最多 120 字符，正文最多 6000 字符；标签为 1～5 条、每条最多 30 字符；`warnings` 最多 3 条、每条最多 200 字符。Python 拒绝明显危险 Markdown（如 `<script`、`<iframe`、`javascript:`）。

## 工单待补充信息检查

`POST /api/v1/ai/ticket-missing-information`

Java 先筛选公开上下文，并提供有限字段集合：

```json
{"ticket":{"title":"VPN 环境下系统无法登录","description":"今天上午开始登录不了。","comments":["仅在公司网络出现。"]},"allowedFields":["ERROR_MESSAGE","SCREENSHOT","OCCURRENCE_TIME","CLIENT_VERSION","NETWORK_ENVIRONMENT","REPRODUCTION_STEPS"]}
```

成功响应：

```json
{"needsMoreInfo":true,"missingItems":[{"field":"ERROR_MESSAGE","reason":"描述没有包含错误内容。","suggestedQuestion":"请提供完整错误提示或截图。"}]}
```

`field` 必须来自请求的 `allowedFields`；最多 5 项且不能重复；`needsMoreInfo=false` 时 `missingItems` 必须为空；原因不能声称已找到根因；提问不得要求密码、验证码、Token 或 API Key。字段、原因和提问均有长度上限。模型输出不符合这些规则时 Python 返回标准 502 `UPSTREAM_MODEL_ERROR`，模型超时返回标准 504 `UPSTREAM_MODEL_TIMEOUT`。Trace 使用 `X-Trace-Id`，Java 审计功能名为 `MISSING_INFORMATION_CHECK`，成功无补充时结果类型为 `NO_MISSING_INFORMATION`。
