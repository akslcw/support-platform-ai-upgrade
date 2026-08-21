from app.rag.models import DocumentChunk,LoadedDocument

class DocumentStore:
    def __init__(self) -> None:
        self._documents: list[LoadedDocument] = []
        self._chunks: list[DocumentChunk] = []

    def replace(
        self,
        documents: list[LoadedDocument],
        chunks: list[DocumentChunk],
        ) -> None:
        """用最新一次导入结果整体覆盖内存数据（空列表即清空）。"""
        self._documents = list(documents)
        self._chunks = list(chunks)



    def list_documents(self) -> list[LoadedDocument]:
        """返回已导入文档"""
        return list(self._documents)

    def list_chunks(self) -> list[DocumentChunk]:
        """返回已导入的片段。"""
        return list(self._chunks)
