from fastapi import APIRouter

from app.api.search import _search_service
from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.ai import KnowledgeAnswerRequest, KnowledgeAnswerResponse
from app.services.knowledge_answer_service import KnowledgeAnswerService

router = APIRouter(prefix="/api/v1/ai", tags=["knowledge"])


@router.post("/knowledge-answer", response_model=KnowledgeAnswerResponse)
def knowledge_answer(request: KnowledgeAnswerRequest) -> KnowledgeAnswerResponse:
    service = KnowledgeAnswerService(_search_service, create_model_client(get_settings()))
    return service.answer(request.question, request.topK)
