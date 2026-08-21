from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.ai import TicketReplySuggestionRequest, TicketReplySuggestionResponse
from app.services.reply_suggestion_service import ReplySuggestionService

router = APIRouter(prefix="/api/v1/ai", tags=["reply-suggestion"])


@router.post("/ticket-reply-suggestion", response_model=TicketReplySuggestionResponse)
def suggest_reply(request: TicketReplySuggestionRequest) -> TicketReplySuggestionResponse:
    return ReplySuggestionService(create_model_client(get_settings())).suggest_reply(request)
