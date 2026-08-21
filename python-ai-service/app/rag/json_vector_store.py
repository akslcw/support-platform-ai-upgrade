import json
from pathlib import Path

from app.rag.vector_models import VectorIndex,VectorRecord

class JsonVectorStore:
    """以 JSON 文件持久化向量索引。

    本单元用 JSON 是为了看清结构、便于调试；数据量大时不适合，可替换为
    Chroma / FAISS 等实现——上层 Service 只依赖 save/load 约定，无需大改。
    """
    def __init__(self, path: Path) -> None:
        self._path = path

    @property
    def path(self) -> Path:
        return self._path



    def save(self, index: VectorIndex) -> None:
        # 自动创建父目录；同一次索引重建整体覆盖，不做增量更新
        self._path.parent.mkdir(parents=True, exist_ok=True)
        payload = {
            "embedding_model": index.embedding_model,
            "dimension": index.dimension,
            "records": [
                {
                    "document_id": record.document_id,
                    "file_name": record.file_name,
                    "chunk_index": record.chunk_index,
                    "content": record.content,
                    "vector": record.vector,
                }
                for record in index.records
            ],
        }
        self._path.write_text(
            json.dumps(payload, ensure_ascii=False, indent=2),
            encoding="utf-8",
        )

    def load(self) -> VectorIndex | None:
        if not self._path.exists():
            return None

        # 文件损坏时 json.loads 会抛 JSONDecodeError，这里不吞、不返回假空索引
        data = json.loads(self._path.read_text(encoding="utf-8"))
        records = [
            VectorRecord(
                document_id=item["document_id"],
                file_name=item["file_name"],
                chunk_index=item["chunk_index"],
                content=item["content"],
                vector=item["vector"],
            )
            for item in data["records"]
        ]
        return VectorIndex(
            embedding_model=data["embedding_model"],
            dimension=data["dimension"],
            records=records,
        )
            
    
