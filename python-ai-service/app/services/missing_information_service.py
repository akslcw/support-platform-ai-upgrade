import json
from pydantic import BaseModel, Field, ValidationError
from app.core.exceptions import ModelRequestError
from app.models.model_client import ModelClient
from app.prompts.missing_information import build_messages
from app.schemas.missing_information import MissingInformationRequest, MissingInformationResponse, MissingField

class ModelMissingItem(BaseModel):
    field: str
    reason: str = Field(min_length=1, max_length=300)
    suggestedQuestion: str = Field(min_length=1, max_length=300)

class ModelMissingResponse(BaseModel):
    needsMoreInfo: bool
    missingItems: list[ModelMissingItem] = Field(max_length=5)

class MissingInformationService:
    def __init__(self, model_client: ModelClient): self._model_client = model_client
    def check(self, request: MissingInformationRequest) -> MissingInformationResponse:
        result = self._model_client.chat(build_messages(request), response_format="json")
        try: raw = ModelMissingResponse.model_validate_json(result.content or "")
        except (ValidationError, ValueError) as error: raise ModelRequestError("模型待补充信息结果格式不正确") from error
        allowed = set(request.allowedFields); seen = set()
        for item in raw.missingItems:
            if item.field not in allowed or item.field in seen: raise ModelRequestError("模型返回了不允许或重复的字段")
            seen.add(item.field)
        if not raw.needsMoreInfo and raw.missingItems: raise ModelRequestError("模型结果状态与项目不一致")
        try: return MissingInformationResponse.model_validate(raw.model_dump())
        except ValidationError as error: raise ModelRequestError("模型待补充信息结果不可用") from error
