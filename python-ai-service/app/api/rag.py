from fastapi import APIRouter

from app.api.search import _search_service
from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.rag import RagAnswerRequest, RagAnswerResponse
from app.services.rag_service import RagService

router = APIRouter(prefix="/api")

# 提交给模型的最大上下文字符数；验证时临时调小以观察限长效果
MAX_CONTEXT_CHARS = 2400


@router.post("/rag/answer", response_model=RagAnswerResponse)
def rag_answer(request: RagAnswerRequest) -> RagAnswerResponse:
    settings = get_settings()
    model_client = create_model_client(settings)

    service = RagService(
        search_service=_search_service,
        model_client=model_client,
        max_context_chars=MAX_CONTEXT_CHARS,
    )
    data = service.answer(
        question=request.question,
        top_k=request.top_k,
        min_score=request.min_score,
    )
    return RagAnswerResponse(data=data)
