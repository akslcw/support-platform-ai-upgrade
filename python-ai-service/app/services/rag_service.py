import time

from app.models.model_client import ModelClient
from app.core.exceptions import RetrievalError
from app.prompts.rag_answer import build_rag_messages
from app.rag.context_builder import build_context
from app.schemas.rag import RagAnswerData, RagSource
from app.services.search_service import SearchService
from app.rag.hit_selector import select_diverse_hits

NO_ANSWER_TEXT = "知识库中没有足够资料"


class RagService:
    """组织 RAG 完整流程：检索 → 组织上下文 → 生成回答。"""

    def __init__(
        self,
        search_service: SearchService,
        model_client: ModelClient,
        max_context_chars: int,
    ) -> None:
        self._search_service = search_service
        self._model_client = model_client
        self._max_context_chars = max_context_chars

    def answer(self, question: str, top_k: int, min_score: float) -> RagAnswerData:
        try:
            summary = self._search_service.search(question, top_k, min_score)
        except Exception as error:
            if isinstance(error, RetrievalError):
                raise
            raise RetrievalError("知识库检索失败") from error
        
        # 从有序命中里做去重与跨文档均衡
        selected_hits = select_diverse_hits(summary.results, max_results=top_k)

        # 筛选后无命中：请求有效、检索正常，只是知识库缺少依据；不调用模型、不编造答案
        if not selected_hits:
            return RagAnswerData(
                answer=NO_ANSWER_TEXT,
                model_name="",
                sources=[],
                retrieval_count=0,
                elapsed_ms=0,
            )

        # sources 必须来自 selected_hits，保证前端看到的来源与模型实际见到的资料一致
        sources = [
            RagSource(
                document_id=h.document_id,
                file_name=h.file_name,
                chunk_index=h.chunk_index,
                content=h.content,
                score=h.score,
            )
            for h in selected_hits
        ]


        context = build_context(selected_hits, self._max_context_chars)
        messages = build_rag_messages(question, context)

        start = time.perf_counter()
        result = self._model_client.chat(messages, response_format="text")
        elapsed_ms = (time.perf_counter() - start) * 1000

        return RagAnswerData(
            answer=result.content,
            model_name=result.model_name,
            sources=sources,
            retrieval_count=len(sources),
            elapsed_ms=int(round(elapsed_ms)),
        )
