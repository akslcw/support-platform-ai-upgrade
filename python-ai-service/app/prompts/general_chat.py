from app.models.model_client import ModelMessage

SYSTEM_PROMPT = (
    "你是企业支持平台的 AI 助手。"
    "回答要简洁、准确；"
    "不知道时明确说明不知道，不得伪造公司规则或数据。"
)

def build_general_chat_messages(user_message: str) -> list[ModelMessage]:
    return [
        ModelMessage(role="system",content=SYSTEM_PROMPT),
        ModelMessage(role="user",content=user_message),
    ]

