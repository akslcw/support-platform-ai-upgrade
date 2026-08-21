# AI Capability Service

## 项目定位

为后续企业支持平台提供独立的 AI 能力。本服务单独部署、单独演进，与业务平台解耦。

## 当前能力

- 健康检查：提供 `GET /health` 接口，返回服务状态。
- 聊天：提供 `POST /api/chat` 接口，通过模型客户端返回结果。默认 provider 为 `mock`，**不调用真实模型**，只回显用户输入用于验证调用链。
- 工单分类：提供 `POST /api/tickets/classify` 接口，返回结构化分类结果（category / priority / reason）。
- 向量索引：提供 `POST /api/documents/index`（重建索引）与 `GET /api/index/status`（索引状态）接口，用本地 Embedding 模型把文档片段向量化并保存。
- 相似度检索：提供 `POST /api/search` 接口，按查询与文档片段的向量相似度返回最相关片段（不生成 AI 回答）。
- RAG 问答：提供 `POST /api/rag/answer` 接口，先检索知识库，再让模型只依据检索资料生成回答并返回引用来源。
- 工具调用问答：提供 `POST /api/tool-assistant/answer` 接口，模型可按需调用只读工具（知识库搜索 / 索引状态），程序执行后把结果交回模型生成带来源的回答。

## 配置

### `.env` 与 `.env.example`

- `.env.example`：配置模板，提交到 Git，列出所有可配置项和默认值，**不含真实密钥**。
- `.env`：本机实际配置，已被 `.gitignore` 忽略，**不会提交到 Git**，可在这里填写真实 API Key。
- 真实 API Key 只写在本地 `.env`，**绝不写入 README、代码或提交到仓库**。

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `MODEL_PROVIDER` | `mock` | 模型提供方，当前支持 `mock` / `deepseek` |
| `MODEL_NAME` | `mock-chat-v1` | 模型名 |
| `MODEL_TIMEOUT_SECONDS` | `20` | 模型调用超时秒数 |
| `MODEL_API_KEY` | （空） | API Key，仅真实 provider 需要 |

### 切换 provider

- `mock`（默认）：本地验证调用链，不发网络请求、不读 API Key。**Mock 返回的是稳定演示数据，不代表真实 AI 分类质量**。
- `deepseek`：调用真实模型，需在 `.env` 配置 `MODEL_API_KEY`，见下文「真实模型接入」。

### Embedding 配置

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `EMBEDDING_PROVIDER` | `local` | Embedding 实现，当前固定为 `local`，为后续替换实现留边界 |
| `EMBEDDING_MODEL_NAME` | `BAAI/bge-small-zh-v1.5` | Hugging Face 模型名 |
| `EMBEDDING_DEVICE` | `cpu` | 运行设备，使用 `cpu`，不要求 GPU |
| `VECTOR_STORE_PATH` | `data/vector_store/index.json` | 索引 JSON 相对路径（相对项目根目录） |
| `HF_ENDPOINT` | （空） | Hugging Face 下载源；国内网络需设为 `https://hf-mirror.com` |

> `VECTOR_STORE_PATH` 只支持相对路径，统一按「项目根目录 / 相对路径」解析；调用方无法通过 HTTP 请求指定任意保存路径。

## 配置和安全

- **首次使用**：复制 `.env.example` 为 `.env`，再按本机情况修改配置。
- **`.env` 保密**：`.env` 不提交、不截图、不贴到聊天或工单；若密钥泄露，立即到供应商平台**轮换**。
- **日志与排障**：日志输出到标准输出（不写项目内文件），由容器/部署平台收集；排查单次请求时，用响应头 `X-Request-ID` 关联整条调用链的日志。
- **接口文档开关**：`ENABLE_DOCS=false` 时 `/docs` 与 `/openapi.json` 返回 404。这**只是减少公开的接口描述，不是认证方案**。
- **安全现状**：当前工具是只读白名单；系统**尚未实现**身份认证、权限隔离、限流或审计。真实部署还需网关认证、HTTPS、网络访问控制。

## Embedding 与向量索引

### Embedding 与聊天模型的区别

本服务用两套独立的模型，配置也分开：

- **聊天模型**（`MODEL_*`）：输入文本、输出文本，用于聊天、工单分类等「生成式」任务。
- **Embedding 模型**（`EMBEDDING_*`）：输入文本、输出一串数字（向量），用于「相似度计算」。它不生成文字，只把文字映射成高维向量，供后续检索用。

### 当前实现

- 当前固定使用本地模型 `BAAI/bge-small-zh-v1.5`（`EMBEDDING_PROVIDER=local`），通过 sentence-transformers 在本地 CPU 运行，不要求 GPU。
- 模型在服务启动时加载一次，之后所有请求复用，不会每次请求重复加载。
- 后续若要换云端 Embedding API 或其它本地模型，只需新增实现 `EmbeddingClient` 接口，上层服务无需改动。

### 首次下载模型

首次启动服务时会从 Hugging Face 下载 `BAAI/bge-small-zh-v1.5`（约 100MB），下载后缓存在本地，之后启动走缓存、快速加载。

国内网络无法直连 `huggingface.co`，需在 `.env` 中设置镜像：

```text
HF_ENDPOINT=https://hf-mirror.com
```

### 索引文件

索引保存在 `data/vector_store/index.json`，顶层是 `embedding_model`、`dimension` 和 `records`；每条 `records` 记录包含文档片段的元数据（`document_id` / `file_name` / `chunk_index` / `content`）和对应向量（`vector`）：

```json
{
  "embedding_model": "BAAI/bge-small-zh-v1.5",
  "dimension": 512,
  "records": [
    {
      "document_id": "password_reset",
      "file_name": "password_reset.md",
      "chunk_index": 0,
      "content": "...",
      "vector": [0.01, -0.02]
    }
  ]
}
```

> 重建索引会**整体覆盖**旧索引，不做增量更新。

## Prompt 模板

提示词模板统一放在 `app/prompts/` 目录：

- `general_chat.py`：通用聊天模板（`build_general_chat_messages`），`POST /api/chat` 使用。
- `ticket_classification.py`：工单分类模板（`build_ticket_classification_messages`），`POST /api/tickets/classify` 使用。
- `tool_assistant.py`：工具调用助手模板（`build_tool_assistant_messages`），`POST /api/tool-assistant/answer` 使用。

模板只规定「模型应当返回什么」，不接触 HTTP 或模型调用细节。

## API

### 测试

```powershell
.\.venv\Scripts\python.exe -m pytest -q
```

测试使用 Fake/Mock 模型，不读取真实模型 Key；固定样例质量评估见阶段 07 的 `ai-evaluation-cases.md` 和 `ai-evaluation-report.md`。

### 健康检查

```text
GET /health
```

正常响应示例：

```json
{
  "status": "ok",
  "service": "ai-capability-service",
  "stage": "stage06"
}
```

### 聊天

```text
POST /api/chat
Content-Type: application/json
```

Mock 请求示例：

```json
{
  "message": "如何重置密码？",
  "session_id": "demo-001"
}
```

Mock 响应示例：

```json
{
  "success": true,
  "data": {
    "answer": "[mock] 已收到你的问题：如何重置密码？",
    "model_name": "mock-chat-v1",
    "elapsed_ms": 1,
    "session_id": "demo-001"
  }
}
```

> `POST /api/chat` 使用 `app/prompts/general_chat.py` 的通用聊天模板。
> `session_id` 目前**只透传，不保存对话历史**，多轮会话是后续能力，该字段只是为它预留的接口位置。

错误响应示例（业务错误统一使用 `ErrorResponse` 结构）：

```json
{
  "success": false,
  "error_code": "VALIDATION_ERROR",
  "message": "输入不符合要求"
}
```

> 请求校验失败（缺字段、空字符串、超长文本、字段类型错误）时，目前由 FastAPI 的 Pydantic 校验直接返回 HTTP 422，暂未统一改造成上面的 `ErrorResponse` 结构；统一异常处理将在后续单元实现。

### 工单分类

```text
POST /api/tickets/classify
Content-Type: application/json
```

请求示例：

```json
{
  "title": "无法登录",
  "description": "用户反馈登录时提示密码错误"
}
```

响应示例：

```json
{
  "success": true,
  "data": {
    "classification": {
      "category": "account",
      "priority": "medium",
      "reason": "用户无法登录，属于账户访问问题"
    },
    "model_name": "deepseek-v4-flash",
    "elapsed_ms": 1235
  }
}
```

> `POST /api/tickets/classify` 使用 `app/prompts/ticket_classification.py` 的工单分类模板，要求模型输出 JSON。
> 分类响应中的 `classification` 经过 **JSON 解析 + Pydantic 校验**：模型返回的 JSON 先 `json.loads` 解析，再用 `Literal` 枚举校验 `category`（四选一）、`priority`（三选一），非法输出会直接报错，不会被悄悄兜底。

### 重建向量索引

```text
POST /api/documents/index
```

无请求体，不允许调用方指定任意模型、路径或文件；相关配置由 `.env` 控制。接口会重新加载文档、切分、生成 Embedding 并整体保存索引。

响应示例：

```json
{
  "success": true,
  "data": {
    "embedding_model": "BAAI/bge-small-zh-v1.5",
    "document_count": 1,
    "chunk_count": 15,
    "dimension": 512
  }
}
```

### 查询索引状态

```text
GET /api/index/status
```

索引尚未构建（索引文件不存在）时：

```json
{
  "success": true,
  "built": false,
  "data": null
}
```

索引已构建时：

```json
{
  "success": true,
  "built": true,
  "data": {
    "embedding_model": "BAAI/bge-small-zh-v1.5",
    "dimension": 512,
    "record_count": 15,
    "document_count": 1
  }
}
```

> 状态接口只返回摘要（模型名、维度、记录数、文档数），**绝不把数百维的原始向量返回给浏览器**。

### 相似度检索

```text
POST /api/search
Content-Type: application/json
```

请求示例：

```json
{
  "query": "怎样重置密码？",
  "top_k": 3,
  "min_score": 0.40
}
```

响应示例：

```json
{
  "success": true,
  "data": {
    "query": "怎样重置密码？",
    "embedding_model": "BAAI/bge-small-zh-v1.5",
    "hits": [
      {
        "document_id": "password_reset",
        "file_name": "password_reset.md",
        "chunk_index": 1,
        "content": "...",
        "score": 0.72
      }
    ]
  }
}
```

请求字段说明：

| 字段 | 类型 | 必填 | 默认 | 说明 |
| --- | --- | --- | --- | --- |
| `query` | string | 是 | 无 | 检索文本，长度 1～500 |
| `top_k` | int | 否 | 3 | 返回的命中条数，范围 1～10 |
| `min_score` | float | 否 | 0.40 | 相似度阈值，范围 -1～1；低于此分数的片段被丢弃 |

> - `hits` 里的 `score` 是**相似度分数**（query 与片段向量的点积，因向量已归一化故等价于余弦相似度），**不是答案正确率**。
> - 返回 `hits: []`（空数组）表示**没有片段达到 `min_score` 阈值**，这是有效结果，不是错误。
> - 搜索**只返回文档片段和来源**（`document_id` / `file_name` / `chunk_index` / `content`），**不生成 AI 回答**。
> - 查询所用 Embedding 模型与索引记录不一致时会报错；此时需先调用 `POST /api/documents/index` **重建索引**。

### RAG 问答

```text
POST /api/rag/answer
Content-Type: application/json
```

请求示例：

```json
{
  "question": "怎样重置企业支持平台的登录密码？",
  "top_k": 3,
  "min_score": 0.40
}
```

响应示例：

```json
{
  "success": true,
  "data": {
    "answer": "……",
    "model_name": "deepseek-v4-flash",
    "sources": [
      {
        "document_id": "password_reset",
        "file_name": "password_reset.md",
        "chunk_index": 1,
        "content": "...",
        "score": 0.72
      }
    ],
    "retrieval_count": 1,
    "elapsed_ms": 812
  }
}
```

请求字段说明：

| 字段 | 类型 | 必填 | 默认 | 说明 |
| --- | --- | --- | --- | --- |
| `question` | string | 是 | 无 | 用户问题，长度 1～500 |
| `top_k` | int | 否 | 3 | 检索命中条数，范围 1～5 |
| `min_score` | float | 否 | 0.40 | 最小相似度分数，范围 -1～1 |

调用链：`SearchService`（检索）→ `ContextBuilder`（组织并限长上下文）→ `rag_answer` Prompt（要求只依据资料回答）→ `ModelClient`（生成）→ 返回 `answer + sources`。

边界说明：

- **搜索命中不是答案**：命中只代表「相关片段」，答案由模型依据这些片段生成。
- **无来源时不生成具体答案**：检索无命中时直接返回「知识库中没有足够资料」，不调用模型、不编造答案。
- **`score` 是相似度，不是事实正确率**：它只衡量 query 与片段的向量接近程度。
- **RAG 当前只使用本地知识库**，不连接 Java 业务数据。

### RAG 当前边界

「能做什么」与「能保证什么」是两回事，本节明确当前系统的能力边界：

- **只基于已导入并已建立索引的知识库内容回答**：模型只能依据检索到的本地资料，不掌握知识库之外的信息。
- **`sources` 是检索证据，不是对答案正确性的绝对保证**：来源只能说明「模型参考了这些片段」，不代表答案一定正确。
- **没有命中或依据不足时，拒绝给出具体业务结论**：此时返回「知识库中没有足够资料」，不编造规则或步骤。
- **未连接 Java 业务数据库、未按用户权限过滤资料**：检索范围是全部本地知识库，不看当前用户是谁、有哪些权限。
- **质量检查使用固定评估问题**：见 `docs/rag-evaluation.md`；新增知识库内容后，需同步补充相应评估题，否则无法发现新内容的回归。

### 工具调用问答

```text
POST /api/tool-assistant/answer
Content-Type: application/json
```

请求示例：

```json
{ "question": "VPN 连接不上应该怎么处理？" }
```

响应示例（Mock 走完「请求工具 → 执行 → 回传 → 回答」闭环）：

```json
{
  "success": true,
  "data": {
    "answer": "[mock] 已基于 1 条工具结果生成最终回答",
    "model_name": "mock-chat-v1",
    "tool_rounds": 1,
    "tool_results": [
      { "tool_name": "search_knowledge_base", "success": true, "error": null }
    ],
    "sources": [
      {
        "document_id": "vpn_access",
        "file_name": "vpn_access.txt",
        "chunk_index": 0,
        "content": "...",
        "score": 0.81
      }
    ]
  }
}
```

请求字段说明：

| 字段 | 类型 | 必填 | 默认 | 说明 |
| --- | --- | --- | --- | --- |
| `question` | string | 是 | 无 | 用户问题，长度 1～500 |

调用链：`ToolCallingService`（多轮循环）→ `ModelClient.chat(tools=…)`（模型提出工具调用）→ `ToolRegistry.execute`（白名单校验 + 分发）→ 只读工具 → 结果回传模型 → 生成 `answer + sources`。

只读工具白名单：

| 工具名 | 参数 | 实际工作 |
| --- | --- | --- |
| `search_knowledge_base` | `query`（必填）、`top_k`（1～3，默认 3） | 复用 `SearchService` 搜索知识库 |
| `get_knowledge_base_status` | 无 | 返回索引是否存在、文档数、chunk 数、向量维度 |

边界与安全：

- **只读白名单**：模型只能调用已注册的两个只读工具；即使模型输出 `delete_all_files`，注册表找不到也会拒绝并返回失败结果，绝不执行任意代码、写文件、连网络。
- **三轮上限**：单次请求最多 3 轮「请求工具 → 执行 → 回传」往返，超过即停止并返回明确提示，避免无限循环。
- **参数二次校验**：工具参数在业务层再用 Pydantic 校验（`query` 非空、`top_k` 1～3），不信任模型给出的参数。
- **`sources` 只来自真实工具结果**：从成功执行的 `search_knowledge_base` 结果中提取，模型无法自己伪造来源；不返回原始向量、环境变量或密钥。
- **未注册工具 / 参数错误 / 执行异常**：一律转成 `success=false` 的 `ToolResult`，不会让接口 500。

## 真实模型接入（DeepSeek）

当前已实现 DeepSeek 客户端，走 OpenAI 兼容接口。接入步骤：

1. 在 [platform.deepseek.com](https://platform.deepseek.com) 获取 API Key；
2. 修改本地 `.env`：

```text
MODEL_PROVIDER=deepseek
MODEL_NAME=deepseek-v4-flash
MODEL_TIMEOUT_SECONDS=20
MODEL_API_KEY=<你的 Key>
```

- Base URL：`https://api.deepseek.com/chat/completions`
- 模型 ID：`deepseek-v4-flash`（旧别名 `deepseek-chat` / `deepseek-reasoner` 已计划弃用，新代码勿用）
- JSON 模式：请求体中加 `"response_format": {"type": "json_object"}`，用于工单分类等需要结构化输出的场景，配置与说明以 [DeepSeek 官方文档](https://api-docs.deepseek.com/) 为准。

## 未来能力

- 多轮对话（会话记忆）
- 新增写操作工具（如创建工单）及其权限/审批设计

## 本地启动

```bash
# 安装依赖
pip install -r requirements.txt

# 启动服务
uvicorn app.main:app --reload
```

启动后可在浏览器访问 <http://localhost:8000/docs> 查看接口文档。

## 测试与评估

### 安装测试依赖

```bash
pip install -r requirements-dev.txt
```

`requirements-dev.txt` 在 `requirements.txt` 基础上额外引入 `pytest`。

### 运行完整测试

```bash
pytest
```

测试配置见 `pytest.ini`（`testpaths = tests`、`pythonpath = .`），会收集 `tests/` 下 `test_*.py` 的全部用例。

### 测试约定

- **不调用真实模型、不依赖网络**：自动测试用 `unittest.mock.patch` 替换 `httpx.post`，或用 Fake 模型客户端 / Fake 工具代替真实实现，无需 API Key、无需联网即可运行。
- **不导入 `app.main`**：涉及请求 ID 的测试只构建最小 FastAPI 应用，避免加载真实 Embedding 模型。

### RAG 评估

- **评估题**：`docs/rag-evaluation.md`（固定检查表 E1～E6，人工可读，不用于评测模型能力）。
- **运行结果**：`docs/rag-evaluation-results.md`（每次实际运行记录，含日期与配置快照）。
- 评估不是「要求模型回答一字不差」的自动测试；评估失败需判断是**文档变了、阈值不合适，还是检索退化**，并在结果文件中写明原因。

### 何时必须跑测试与评估

- 修改 `app/rag/`（chunk 切分、相似度阈值、Embedding）、`app/prompts/rag_answer.py`、工具注册/调用、模型重试、配置读取、请求 ID 中间件等逻辑后，跑 `pytest` 验证无回归。
- 修改**知识库文档、chunk 参数、Embedding 模型、相似度阈值或 Prompt** 后，还必须重跑 RAG 评估（E1～E6），并在 `docs/rag-evaluation-results.md` 追加一段带日期的结果。

## 当前不做什么

以下内容**不在当前版本范围内**，明确边界以避免后续任务无目标地堆功能：

- 不连接 Java 项目（RAG 只使用本地知识库，不连接 Java 业务数据）；
- 不处理用户权限；
- 不保存多轮对话历史（`session_id` 仅透传）。
