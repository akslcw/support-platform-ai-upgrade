from app.models.model_client import ModelMessage

SYSTEM_PROMPT = (
    "你是企业支持平台知识库助手。"
    "只能依据用户消息中的“参考资料”回答；"
    "资料不足或资料不能直接支持结论时，明确回答“知识库中没有足够资料”；"
    "不得编造公司规则、链接、步骤或权限；"
    "不要把来源标签、分数或片段编号当成自然语言答案重复输出；"
    "回答要简洁；"
    "不要自己发明引用编号，真实来源由程序在响应中返回。"
)


def build_rag_messages(question: str, context: str) -> list[ModelMessage]:
    """构建 RAG 消息：system 定规则，user 承载问题与参考资料。"""
    user_content = f"用户问题：{question}\n\n参考资料：\n{context}"
    return [
        ModelMessage(role="system", content=SYSTEM_PROMPT),
        ModelMessage(role="user", content=user_content),
    ]
