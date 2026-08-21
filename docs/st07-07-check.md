# ST07-07 验收记录：带引用来源的 RAG 问答

## 代码与自动化检查

- Python：`tests/test_knowledge_answer_service.py` 与既有 `tests/test_rag_service.py`，共 5 个测试通过。
- Java：`KnowledgeAiServiceTest` 共 2 个测试通过；Maven 构建成功。
- Java 在调用 Python 前拒绝空问题、超过 2000 字的问题以及 `topK` 不在 1～5 范围内的请求。

## 实际联调

测试用户：`X-User-Id: 2`。本次索引目录只包含公共文档：

- `password_reset.md`
- `vpn_access.txt`

### 有答案

问题：`VPN 连接超时应该先检查什么？`，`topK=3`。

- Java 返回 `hasAnswer=true`，`source=AI_RAG`；
- 引用的 `documentId=vpn_access`、标题 `vpn_access.txt`；
- 引用摘录来自 Python 实际检索到的文档块，未使用模型生成的文档标识。

### 无答案

问题：`公司食堂周末几点营业？`，`topK=3`。

- Java 返回正常业务响应 `hasAnswer=false`；
- 答案为“未在当前知识库中找到足够依据。”；
- `citations=[]`；
- Python 单元测试确认检索为空时模型调用次数为 0。

### 故障隔离

曾验证 Python 不可用时 Java 返回下游超时错误；Python 恢复后再次联调成功。临时提高到 15 秒仅用于本次模型联调，默认配置仍为 5 秒。

## 结论

ST07-07 验收通过：检索、答案生成、真实引用、空检索短路、公共文档范围和 Java/Python 集成均已完成。
