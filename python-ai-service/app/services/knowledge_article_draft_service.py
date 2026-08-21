from app.core.exceptions import ModelRequestError
from app.models.model_client import ModelClient
from app.prompts.knowledge_article_draft import build_messages
from app.schemas.ai import KnowledgeArticleDraftRequest, KnowledgeArticleDraftResponse


class KnowledgeArticleDraftService:
    def __init__(self, model_client: ModelClient) -> None:
        self._model_client = model_client

    def generate(self, request: KnowledgeArticleDraftRequest) -> KnowledgeArticleDraftResponse:
        result = self._model_client.chat(build_messages(request), response_format="json")
        try:
            return KnowledgeArticleDraftResponse.model_validate_json(result.content or "")
        except ValueError as error:
            raise ModelRequestError("模型文章草稿格式不正确") from error
