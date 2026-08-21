from dataclasses import dataclass

from app.embeddings.embedding_client import EmbeddingClient
from app.rag.document_store import DocumentStore
from app.rag.json_vector_store import JsonVectorStore
from app.rag.vector_models import VectorIndex, VectorRecord
from app.services.document_service import DocumentService

@dataclass(frozen=True)
class IndexSummary:
    embedding_model: str
    document_count: int
    chunk_count: int
    dimension: int

class IndexingService:
    def __init__(
        self,
        document_service: DocumentService,
        document_store: DocumentStore,
        embedding_client: EmbeddingClient,
        json_vector_store: JsonVectorStore
    ) -> None:
        self._document_service = document_service
        self._document_store = document_store
        self._embedding_client = embedding_client
        self._json_vector_store = json_vector_store

    def rebuild_index(self) -> IndexSummary:
        # 1.导入文档（覆盖 store 中的 documents/chunks)
        self._document_service.import_documents()

        # 2.读取全部chunks
        chunks = self._document_store.list_chunks()

        # 3.提取 content 列表
        texts = [chunk.content for chunk in chunks]

        # 4.向量化
        vectors = self._embedding_client.embed_texts(texts)

        # 5.向量数必须等于chunk数， 否则会错位，拒绝保存
        if len(vectors) != len(chunks):
            raise ValueError(
                f"向量数量({len(vectors)})与片段数量({len(chunks)})不一致，拒绝保存以避免错位"
            )

        # 6.每个向量维度相同且大于 0
        dimension = self._infer_dimension(vectors)

        # 7.按相同下标组合成 VectorRecord
        records = [
            VectorRecord(
                document_id=chunk.document_id,
                file_name=chunk.file_name,
                chunk_index=chunk.chunk_index,
                content=chunk.content,
                vector=vector,
            )
            for chunk, vector in zip(chunks, vectors)
        ]

        # 8. 构造VectorIndex
        index = VectorIndex(
            embedding_model=self._embedding_client.model_name(),
            dimension=dimension,
            records=records,
        )

        # 9.保存
        self._json_vector_store.save(index)

        # 10.返回摘要
        return IndexSummary(
            embedding_model=index.embedding_model,
            document_count=len(self._document_store.list_documents()),
            chunk_count=len(chunks),
            dimension=dimension,
        )

    @staticmethod
    def _infer_dimension(vectors: list[list[float]]) -> int:
        if not vectors:
            raise ValueError("没有可索引的向量（chunk 列表为空）")
        dimension = len(vectors[0])
        if dimension <= 0:
            raise ValueError("向量维度必须大于 0")
        for i, vector in enumerate(vectors):
            if len(vector) != dimension:
               raise ValueError(
                    f"第 {i} 个向量维度({len(vector)})与首个向量维度({dimension})不一致"
                )
        return dimension 