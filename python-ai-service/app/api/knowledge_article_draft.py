from fastapi import APIRouter

from app.core.config import get_settings
from app.models.model_client_factory import create_model_client
from app.schemas.ai import KnowledgeArticleDraftRequest, KnowledgeArticleDraftResponse
from app.services.knowledge_article_draft_service import KnowledgeArticleDraftService

router = APIRouter(prefix="/api/v1/ai", tags=["knowledge-article-draft"])


@router.post("/knowledge-article-draft", response_model=KnowledgeArticleDraftResponse)
def generate_draft(request: KnowledgeArticleDraftRequest) -> KnowledgeArticleDraftResponse:
    return KnowledgeArticleDraftService(create_model_client(get_settings())).generate(request)
