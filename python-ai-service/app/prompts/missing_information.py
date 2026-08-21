from app.models.model_client import ModelMessage
from app.schemas.missing_information import MissingInformationRequest

def build_messages(request: MissingInformationRequest) -> list[ModelMessage]:
    allowed = ", ".join(request.allowedFields)
    return [ModelMessage(role="system", content="ticket-missing-information-v1\n只输出 JSON；只选择 allowedFields；不得要求密码、验证码、Token 或隐私敏感信息。"),
            ModelMessage(role="user", content=f"ticket-missing-information-v1\nallowedFields={allowed}\nticket={request.ticket.model_dump_json()}\n判断缺少哪些排障信息；信息充分时返回 needsMoreInfo=false、missingItems=[]。")]
