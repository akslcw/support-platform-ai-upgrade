from fastapi import APIRouter

from app.api.documents import service as document_service, store as document_store
from app.core.config import get_settings
from app.embeddings.sentence_transformer_client import SentenceTransformerEmbeddingClient
from app.rag.json_vector_store import JsonVectorStore
from app.schemas.indexing import (
    IndexData,
    IndexResponse,
    IndexStatusData,
    IndexStatusResponse,
)
from app.services.indexing_service import IndexingService

router = APIRouter(prefix="/api")

# 模块级单例：Embedding 模型只在启动时加载一次，后续请求复用
_settings = get_settings()

if _settings.embedding_provider == "local":
    _embedding_client = SentenceTransformerEmbeddingClient(
        model_name=_settings.embedding_model_name,
        device=_settings.embedding_device,
    )
else:
    raise ValueError(f"不支持的 embedding provider: {_settings.embedding_provider}")

_json_vector_store = JsonVectorStore(path=_settings.vector_store_path)
_indexing_service = IndexingService(
    document_service=document_service,
    document_store=document_store,
    embedding_client=_embedding_client,
    json_vector_store=_json_vector_store,
)

@router.post("/documents/index", response_model=IndexResponse)
def rebuild_index() -> IndexResponse:
    summary = _indexing_service.rebuild_index()
    return IndexResponse(
        data=IndexData(
            embedding_model=summary.embedding_model,
            document_count=summary.document_count,
            chunk_count=summary.chunk_count,
            dimension=summary.dimension,
        )
    )

@router.get("/index/status", response_model=IndexStatusResponse)
def index_status() -> IndexStatusResponse:
    index = _json_vector_store.load()
    if index is None:
        return IndexStatusResponse(built=False, data=None)

    document_count = len({record.document_id for record in index.records})
    return IndexStatusResponse(
        built=True,
        data=IndexStatusData(
            embedding_model=index.embedding_model,
            dimension=index.dimension,
            record_count=len(index.records),
            document_count=document_count,
        ),
    )