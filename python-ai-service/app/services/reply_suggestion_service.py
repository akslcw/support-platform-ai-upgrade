from app.core.exceptions import ModelRequestError
from app.models.model_client import ModelClient
from app.prompts.ticket_reply_suggestion import build_messages
from app.schemas.ai import TicketReplySuggestionRequest, TicketReplySuggestionResponse


class ReplySuggestionService:
    def __init__(self, model_client: ModelClient) -> None:
        self._model_client = model_client

    def suggest_reply(self, request: TicketReplySuggestionRequest) -> TicketReplySuggestionResponse:
        result = self._model_client.chat(build_messages(request), response_format="json")
        try:
            return TicketReplySuggestionResponse.model_validate_json(result.content or "")
        except ValueError as error:
            raise ModelRequestError("模型回复草稿格式不正确") from error
