from app.rag.models import DocumentChunk,LoadedDocument

DEFAULT_CHUNK_SIZE = 300
DEFAULT_OVERLAP = 50

def split_text(text: str, chunk_size: int, overlap: int) -> list[str]:
    if chunk_size <= 0:
        raise ValueError(f"chunk_size 必须大于 0，实际为 {chunk_size}")
    if overlap < 0 or overlap >= chunk_size:
        raise ValueError(
            f"overlap 必须满足 0 <= overlap < chunk_size，"
            f"实际 chunk_size={chunk_size}, overlap={overlap}"
        )

    text = text.strip()
    if not text:
        return []

    chunks: list[str] = []
    start = 0
    total = len(text)

    while start < total:
        end = start + chunk_size
        
        # 剩余不足一个窗口，即为最后一段
        if end >= total:
            chunk = text[start:].strip()
            if chunk:
                chunks.append(chunk)
            break

        windows = text[start:end]
        newline_pos = windows.rfind("\n")
        if newline_pos == -1:
            split_at = end  #无换行，按chunk_size截断
        else:
            split_at = start + newline_pos + 1  #在换行前断开

        chunk = text[start:split_at].strip()
        if chunk:
            chunks.append(chunk)

        start = max(split_at - overlap, start + 1)

    return chunks


def build_document_chunks(
    document: LoadedDocument,
    chunk_size: int,
    overlap: int,
    ) -> list[DocumentChunk]:
    
    texts = split_text(document.content, chunk_size, overlap)
    
    return [
        DocumentChunk(
            document_id=document.document_id,
            file_name=document.file_name,
            chunk_index=i,
            content=text,
        )
        for i, text in enumerate(texts)
    ]
