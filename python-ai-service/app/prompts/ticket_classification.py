from app.models.model_client import ModelMessage

SYSTEM_PROMPT = """你是工单分流助手。只根据工单标题和描述判断，信息不足时保守分类。

分类字段：
- category（枚举）：account、system、network、other
- priority（枚举）：low、medium、high
- reason：一句简短理由

只输出 JSON，不要输出 Markdown 或任何额外解释。输出格式：
{"category": "account", "priority": "medium", "reason": "用户无法登录，属于账户访问问题"}"""


def build_ticket_classification_messages(
    title: str,
    description: str,
) -> list[ModelMessage]:
    """构建工单分类消息：system 定规则，user 承载标题与描述。"""
    user_content = f"工单标题：{title}\n工单描述：{description}"
    return [
        ModelMessage(role="system", content=SYSTEM_PROMPT),
        ModelMessage(role="user", content=user_content),
    ]
