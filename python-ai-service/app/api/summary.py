from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.ai import TicketSummaryRequest, TicketSummaryResponse
from app.services.summary_service import SummaryService

router = APIRouter(prefix="/api/v1/ai", tags=["summary"])


@router.post("/ticket-summary", response_model=TicketSummaryResponse)
def summarize_ticket(request: TicketSummaryRequest) -> TicketSummaryResponse:
    return SummaryService(create_model_client(get_settings())).summarize_ticket(request)
