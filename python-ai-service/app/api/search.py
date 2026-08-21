from fastapi import APIRouter

from app.api.indexing import _embedding_client, _json_vector_store
from app.schemas.search import SearchData, SearchHit, SearchRequest, SearchResponse
from app.services.search_service import SearchService

router = APIRouter(prefix="/api")

# 复用 indexing.py 在模块加载时已创建的 embedding 客户端与向量存储单例，
# 避免重复加载本地模型（重复加载会拖慢启动、占用更多内存）。
# 注意：这是当前学习项目的简化做法；后续项目应将依赖统一放入应用容器或
# 依赖注入中，而不是像这样跨模块导入私有单例。
_search_service = SearchService(
    embedding_client=_embedding_client,
    json_vector_store=_json_vector_store,
)

@router.post("/search", response_model=SearchResponse)
def search(request: SearchRequest) -> SearchResponse:
    summary = _search_service.search(
        query=request.query,
        top_k=request.top_k,
        min_score=request.min_score,
    )
    return SearchResponse(
        data=SearchData(
            query=summary.query,
            embedding_model=summary.embedding_model,
            hits=[
                SearchHit(
                    document_id=hit.document_id,
                    file_name=hit.file_name,
                    chunk_index=hit.chunk_index,
                    content=hit.content,
                    score=hit.score,
                )
                for hit in summary.results
            ]
        )
    )