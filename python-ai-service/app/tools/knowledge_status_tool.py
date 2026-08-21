"""KnowledgeStatusTool：返回知识库索引状态（只读）。"""

from app.rag.json_vector_store import JsonVectorStore
from app.tools.base import Tool
from app.tools.contracts import ToolDefinition, ToolResult

# 无参数工具： properties 为空对象
STATUS_PARAMETERS ={
    "type": "object",
    "properties": {},
}

class KnowledgeStatusTool(Tool):
    def __init__(self, json_vector_store: JsonVectorStore) -> None:
        self._json_vector_store = json_vector_store

    @property
    def definition(self) -> ToolDefinition:
        return ToolDefinition(
            name="get_knowledge_base_status",
            description="查询知识库索引的当前状态：索引是否存在、文档数、片段数、向量维度。",
            parameters=STATUS_PARAMETERS,
        )

    def execute(self, arguments: dict) -> ToolResult:
        # 无参数工具：忽略模型传入的任何 arguments，只读索引概要
        index = self._json_vector_store.load()
        if index is None:
            data = {
                "index_exists": False,
                "document_count": 0,
                "chunk_count": 0,
                "dimension": 0,
            }
        else:
            document_count = len({record.document_id for record in index.records})
            data = {
                "index_exists": True,
                "document_count": document_count,
                "chunk_count": len(index.records),
                "dimension": index.dimension,
            }

        return ToolResult(
            tool_call_id="",  # 占位，由注册表回填
            tool_name=self.definition.name,
            success=True,
            data=data,
        )