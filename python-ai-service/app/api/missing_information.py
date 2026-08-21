from fastapi import APIRouter
from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.missing_information import MissingInformationRequest, MissingInformationResponse
from app.services.missing_information_service import MissingInformationService

router = APIRouter(prefix="/api/v1/ai", tags=["missing-information"])

@router.post("/ticket-missing-information", response_model=MissingInformationResponse)
def check_missing_information(request: MissingInformationRequest) -> MissingInformationResponse:
    return MissingInformationService(create_model_client(get_settings())).check(request)
