from app.models.model_client import MessageRole, ModelMessage

SYSTEM_PROMPT = """你是知识库助手。当用户的问题需要知识库事实或索引状态时，优先使用提供的工具查询，而不是凭空回答。

必须遵守：
1. 需要知识库事实时，优先调用 search_knowledge_base 工具检索；
2. 需要查询索引状态时，调用 get_knowledge_base_status 工具；
3. 只能使用提供的工具，不能虚构或调用不存在的工具；
4. 工具失败或没有结果时，明确告诉用户资料不足，不要编造答案；
5. 不要把工具参数、内部异常或虚构引用当成答案；
6. 最终回答基于工具返回的真实结果，引用来源时只使用工具结果中确实存在的内容。
"""


def build_tool_assistant_messages(question: str) -> list[ModelMessage]:
    """构建工具助手消息：system 定规则，user 承载用户问题。"""
    return [
        ModelMessage(role=MessageRole.SYSTEM, content=SYSTEM_PROMPT),
        ModelMessage(role=MessageRole.USER, content=question),
    ]
