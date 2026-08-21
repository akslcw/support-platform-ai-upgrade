from dataclasses import dataclass


@dataclass(frozen=True)
class LoadedDocument:
    document_id: str
    file_name: str
    content: str


@dataclass(frozen=True)
class DocumentChunk:
    document_id: str
    file_name: str
    chunk_index: int
    content: str