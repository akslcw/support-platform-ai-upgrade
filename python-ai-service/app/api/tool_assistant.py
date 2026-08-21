from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.tool_assistant import ToolAnswerRequest, ToolAnswerResponse
from app.services.tool_calling_service import ToolCallingService
from app.tools.default_registry import build_default_registry

router = APIRouter(prefix="/api")


@router.post("/tool-assistant/answer", response_model=ToolAnswerResponse)
def tool_assistant_answer(request: ToolAnswerRequest) -> ToolAnswerResponse:
    settings = get_settings()
    model_client = create_model_client(settings)

    registry = build_default_registry()
    service = ToolCallingService(model_client=model_client, tool_registry=registry)

    data = service.answer(question=request.question)
    return ToolAnswerResponse(data=data)
