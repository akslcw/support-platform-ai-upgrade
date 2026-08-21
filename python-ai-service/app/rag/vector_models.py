from dataclasses import dataclass

@dataclass(frozen=True)
class VectorRecord:
    document_id: str
    file_name: str
    chunk_index: int
    content: str
    vector: list[float]

@dataclass(frozen=True)
class VectorIndex:
    embedding_model: str
    dimension: int
    records: list[VectorRecord]