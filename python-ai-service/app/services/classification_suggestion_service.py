import json

from app.core.exceptions import ModelRequestError
from app.models.model_client import ModelClient
from app.prompts.ticket_classification_v1 import build_messages
from app.schemas.ai import TicketClassificationRequest, TicketClassificationResponse


class ClassificationSuggestionService:
    def __init__(self, model_client: ModelClient) -> None:
        self._model_client = model_client

    def suggest(self, request: TicketClassificationRequest) -> TicketClassificationResponse:
        result = self._model_client.chat(build_messages(request), response_format="json")
        try:
            response = TicketClassificationResponse.model_validate_json(result.content or "")
        except (ValueError, json.JSONDecodeError) as error:
            raise ModelRequestError("模型分类结果格式不正确") from error

        if response.suggestedCategory not in request.allowedCategories:
            raise ModelRequestError("模型分类结果不在允许分类范围内")

        return response
