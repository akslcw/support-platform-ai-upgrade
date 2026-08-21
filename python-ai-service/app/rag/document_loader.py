from pathlib import Path

from app.rag.models import LoadedDocument

SUPPORTED_SUFFIXES = {".md",".txt"}

def load_documents(source_dir: Path) -> list[LoadedDocument]:
    if not source_dir.exists():
        raise FileNotFoundError(f"文档目录不存在： {source_dir}")
    if not source_dir.is_dir():
        raise NotADirectoryError(f"路径不是目录： {source_dir}")

    documents: list[LoadedDocument] = []

    for path in sorted(source_dir.iterdir()):
        if not path.is_file():
            continue
        if path.suffix.lower() not in SUPPORTED_SUFFIXES:
            continue

        content = path.read_text(encoding="utf-8")
        if not content.strip():
            continue

        documents.append(
            LoadedDocument(
                document_id=path.stem,
                file_name=path.name,
                content=content,
            )
        )
    
    return documents
