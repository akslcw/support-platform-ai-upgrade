from app.core.exceptions import ModelRequestError
from app.models.model_client import ModelClient
from app.prompts.ticket_summary import build_messages
from app.schemas.ai import TicketSummaryRequest, TicketSummaryResponse


class SummaryService:
    def __init__(self, model_client: ModelClient) -> None:
        self._model_client = model_client

    def summarize_ticket(self, request: TicketSummaryRequest) -> TicketSummaryResponse:
        result = self._model_client.chat(build_messages(request), response_format="json")
        try:
            return TicketSummaryResponse.model_validate_json(result.content or "")
        except ValueError as error:
            raise ModelRequestError("模型摘要结果格式不正确") from error
