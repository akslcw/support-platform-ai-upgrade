from dataclasses import dataclass
from pathlib import Path

from app.rag.document_loader import load_documents
from app.rag.document_store import DocumentStore
from app.rag.models import DocumentChunk, LoadedDocument
from app.rag.text_chunker import build_document_chunks
from app.rag.text_cleaner import clean_text


@dataclass(frozen=True)
class ImportSummary:
    """一次导入的摘要：已导入的文档列表与片段总数。"""
    documents: list[LoadedDocument]
    chunk_count: int

class DocumentService:
    def __init__(
        self,
        source_dir: Path,
        store: DocumentStore,
        chunk_size: int,
        overlap: int
        ) -> None:
        self._source_dir = source_dir
        self._store = store
        self._chunk_size = chunk_size
        self._overlap = overlap

    def import_documents(self) -> ImportSummary:
        # 1.加载
        documents = load_documents(self._source_dir)
        if not documents:
            raise ValueError(f"文档目录 {self._source_dir} 中没有可导入的文档文件")

        # 2.清洗：重建内容，保留来源元数据
        cleaned = [
            LoadedDocument(
                document_id=doc.document_id,
                file_name=doc.file_name,
                content=clean_text(doc.content)
            )
            for doc in documents
        ]

        # 3.切分
        chunks: list[DocumentChunk] = []
        for doc in cleaned:
            chunks.extend(build_document_chunks(doc, self._chunk_size, self._overlap))

        # 4.覆盖存储
        self._store.replace(cleaned,chunks)

        # 5.返回摘要
        return ImportSummary(documents=cleaned, chunk_count=len(chunks))
