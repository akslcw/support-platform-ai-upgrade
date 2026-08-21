from app.services.search_service import SearchResult

def select_diverse_hits(
    hits: list[SearchResult],
    max_results: int,
    max_chunks_per_document: int = 2,
) -> list[SearchResult]:
    if max_results <= 0:
        raise ValueError("max_results 必须大于 0")
    if max_chunks_per_document <= 0:
        raise ValueError("max_chunks_per_document 必须大于 0")

    selected: list[SearchResult] = []
    seen_keys: set[tuple[str, int]] = set()  # 已见的 (document_id, chunk_index)
    seen_contents: set[str] = set()  # 已见的 content.strip()
    per_document: dict[str, int] = {}        # document_id -> 已选 chunk 数

    for hit in hits:
        key = (hit.document_id, hit.chunk_index)
        if key in seen_keys:
            continue

        content = hit.content.strip()
        if content in seen_contents:
            continue

        if per_document.get(hit.document_id, 0) >= max_chunks_per_document:
            continue

        selected.append(hit)
        seen_keys.add(key)
        seen_contents.add(content)
        per_document[hit.document_id] = per_document.get(hit.document_id, 0) + 1

        if len(selected) >= max_results:
            break
    
    return selected