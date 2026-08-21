from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.chat import ChatData, ChatRequest, ChatResponse
from app.services.chat_service import ChatService

router = APIRouter(prefix="/api")


@router.post("/chat", response_model=ChatResponse)
def chat(request: ChatRequest) -> ChatResponse:
    settings = get_settings()
    client = create_model_client(settings)

    service = ChatService(model_client=client)
    result = service.chat(request.message, request.session_id)

    return ChatResponse(
        data=ChatData(
            answer=result.answer,
            model_name=result.model_name,
            elapsed_ms=int(round(result.elapsed_ms)),
            session_id=result.session_id,
        )
    )
