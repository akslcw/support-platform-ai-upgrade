import json

from pydantic import BaseModel, Field

from app.core.exceptions import ModelRequestError, RetrievalError
from app.models.model_client import ModelClient
from app.prompts.knowledge_answer import build_messages
from app.schemas.ai import KnowledgeAnswerResponse
from app.services.search_service import SearchService
from app.rag.hit_selector import select_diverse_hits


class GroundedModelResult(BaseModel):
    answer: str = Field(min_length=1)
    usedSourceIndexes: list[int] = Field(min_length=1)


class KnowledgeAnswerService:
    def __init__(self, search_service: SearchService, model_client: ModelClient, min_score: float = 0.40) -> None:
        self._search_service = search_service
        self._model_client = model_client
        self._min_score = min_score

    def answer(self, question: str, top_k: int) -> KnowledgeAnswerResponse:
        try:
            summary = self._search_service.search(question, top_k, self._min_score)
        except Exception as error:
            if isinstance(error, RetrievalError):
                raise
            raise RetrievalError("知识库检索失败") from error
        hits = select_diverse_hits(summary.results, max_results=top_k)
        if not hits:
            return KnowledgeAnswerResponse(hasAnswer=False, answer="未在当前知识库中找到足够依据。", citations=[])

        chunks = [
            {"sourceIndex": index, "documentId": hit.document_id, "title": hit.file_name, "chunkIndex": hit.chunk_index, "excerpt": hit.content}
            for index, hit in enumerate(hits, start=1)
        ]
        result = self._model_client.chat(build_messages(question, chunks), response_format="json")
        try:
            grounded = GroundedModelResult.model_validate_json(result.content or "")
        except ValueError as error:
            raise ModelRequestError("模型知识库回答格式不正确") from error

        if any(index < 1 or index > len(hits) for index in grounded.usedSourceIndexes):
            raise ModelRequestError("模型引用了不存在的知识来源")

        citations = [
            {"documentId": hits[index - 1].document_id, "title": hits[index - 1].file_name, "chunkIndex": hits[index - 1].chunk_index, "excerpt": hits[index - 1].content}
            for index in grounded.usedSourceIndexes
        ]
        return KnowledgeAnswerResponse(hasAnswer=True, answer=grounded.answer, citations=citations)
