from dataclasses import dataclass

from app.embeddings.embedding_client import EmbeddingClient
from app.rag.json_vector_store import JsonVectorStore
from app.rag.similarity import dot_product

@dataclass(frozen=True)
class SearchResult:
    document_id: str
    file_name: str
    chunk_index: int
    content: str
    score: float

@dataclass(frozen=True)
class SearchSummary:
    query: str
    embedding_model: str
    results: list[SearchResult]

class SearchService:
    def __init__(
        self,
        embedding_client: EmbeddingClient,
        json_vector_store: JsonVectorStore,
    ) -> None:
        self._embedding_client = embedding_client
        self._json_vector_store = json_vector_store

    def search(self,query: str, top_k: int, min_score: float) ->SearchSummary:
        # 1. 读取索引
        index = self._json_vector_store.load()

        # 2. 索引不存在：明确失败，不伪造空的“成功搜索”
        if index is None:
            raise ValueError("向量索引不存在，请先执行索引构建")

        # 3. 检查当前模型名与索引模型名一致
        current_model = self._embedding_client.model_name()
        if current_model != index.embedding_model:
            raise ValueError(
                f"当前模型({current_model})与索引模型({index.embedding_model})不一致"
            )

        # 4.向量化查询
        vector = self._embedding_client.embed_texts([query])

        # 5. 确认只得到 1 个查询向量，且维度 == index.dimension
        if len(vector) != 1:
            raise ValueError(f"期望得到 1 个查询向量，实际得到 {len(vector)} 个")
        query_vector = vector[0]
        if len(query_vector) != index.dimension:
            raise ValueError(
                f"查询向量维度({len(query_vector)})与索引维度({index.dimension})不一致"
            )

        # 6. 对每条记录计算点积得分（不含向量，只保留片段与来源）
        scored = [
            SearchResult(
                document_id=record.document_id,
                file_name=record.file_name,
                chunk_index=record.chunk_index,
                content=record.content,
                score=dot_product(query_vector, record.vector)
            )
            for record in index.records
        ]

        # 7.丢弃 score < min_score 的结果
        scored = [r for r in scored if r.score >= min_score]

        # 8.按score降序排序
        scored.sort(key=lambda r: r.score, reverse=True)

        #9. 返回前 top_k 条
        return SearchSummary(
            query=query,
            embedding_model=index.embedding_model,
            results=scored[:top_k],
        )