from app.services.search_service import SearchResult


def build_context(hits: list[SearchResult], max_chars: int) -> str:
    """把检索片段拼成受长度限制的上下文。

    hits 来自 SearchService，已按分数降序，这里只负责组织与限长，
    不重新排序、不判断事实。
    """
    if max_chars <= 0:
        raise ValueError("max_chars 必须大于 0")

    blocks: list[str] = []
    used = 0

    for hit in hits:
        block = f"[来源：{hit.file_name}，片段：{hit.chunk_index}]\n{hit.content}"
        sep_len = 0 if not blocks else len("\n\n")

        if used + sep_len + len(block) > max_chars:
            # 完整块放不下：截取剩余空间作为最后一块
            remaining = max_chars - used - sep_len
            if remaining > 0:
                blocks.append(block[:remaining])
            break

        blocks.append(block)
        used += sep_len + len(block)

    return "\n\n".join(blocks)
