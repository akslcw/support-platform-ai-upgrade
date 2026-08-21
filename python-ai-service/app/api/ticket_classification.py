from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.ticket_classification import (
    TicketClassificationRequest,
    TicketClassificationResponse,
)
from app.services.ticket_classification_service import TicketClassificationService

router = APIRouter(prefix="/api")


@router.post("/tickets/classify", response_model=TicketClassificationResponse)
def classify_ticket(request: TicketClassificationRequest) -> TicketClassificationResponse:
    settings = get_settings()
    client = create_model_client(settings)

    service = TicketClassificationService(model_client=client)
    data = service.classify(request.title, request.description)
    return TicketClassificationResponse(data=data)
