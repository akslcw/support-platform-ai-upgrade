from fastapi import APIRouter

from app.core.config import PROJECT_ROOT
from app.rag.document_store import DocumentStore
from app.rag.text_chunker import DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP
from app.schemas.document import DocumentSummary, ImportData, ImportResponse
from app.services.document_service import DocumentService

router = APIRouter(prefix="/api")

DOCUMENTS_DIR = PROJECT_ROOT / "data" / "documents"

# 模块级单例：store 与 service 全应用共用，不随请求重建
store = DocumentStore()
service = DocumentService(
    source_dir=DOCUMENTS_DIR,
    store=store,
    chunk_size=DEFAULT_CHUNK_SIZE,
    overlap=DEFAULT_OVERLAP,
)

def _build_summaries() ->list[DocumentSummary]:
    documents = store.list_documents()
    chunk_count_by_doc: dict[str,int] = {}
    for chunk in store.list_chunks():
        chunk_count_by_doc[chunk.document_id] =(
            chunk_count_by_doc.get(chunk.document_id, 0) + 1
        )

    return [
        DocumentSummary(
            document_id=doc.document_id,
            file_name=doc.file_name,
            char_count=len(doc.content),
            chunk_count=chunk_count_by_doc.get(doc.document_id, 0)
        )
        for doc in documents
    ]


@router.post("/documents/import", response_model=ImportResponse)
def import_documents() -> ImportResponse:
    summary = service.import_documents()
    return ImportResponse(
        data=ImportData(
            documents = _build_summaries(),
            total_chunks = summary.chunk_count,
        )
    )

@router.get("/documents",response_model=list[DocumentSummary])
def list_documents() -> list[DocumentSummary]:
    return _build_summaries()
