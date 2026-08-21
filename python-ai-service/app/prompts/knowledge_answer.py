import json

from app.models.model_client import ModelMessage


def build_messages(question: str, chunks: list[dict]) -> list[ModelMessage]:
    return [
        ModelMessage(role="system", content="""你是企业知识库问答助手。只能根据提供的来源片段回答。
资料没有说明时必须说明资料不足，不得用常识补充公司规则。
只输出 JSON：answer 和 usedSourceIndexes。usedSourceIndexes 只能使用提供的编号。"""),
        ModelMessage(role="user", content="knowledge-answer-v1\n" + json.dumps({"question": question, "sources": chunks}, ensure_ascii=False)),
    ]
