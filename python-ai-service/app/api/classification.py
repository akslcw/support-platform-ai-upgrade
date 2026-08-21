from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.ai import TicketClassificationRequest, TicketClassificationResponse
from app.services.classification_suggestion_service import ClassificationSuggestionService


router = APIRouter(prefix="/api/v1/ai", tags=["classification"])


@router.post("/ticket-classification", response_model=TicketClassificationResponse)
def suggest_classification(request: TicketClassificationRequest) -> TicketClassificationResponse:
    service = ClassificationSuggestionService(create_model_client(get_settings()))
    return service.suggest(request)
