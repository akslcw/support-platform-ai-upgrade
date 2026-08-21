"""KnowledgeSearchTool：把知识库搜索包装成只读工具。"""

from pydantic import BaseModel, Field, field_validator

from app.services.search_service import SearchService
from app.tools.base import Tool
from app.tools.contracts import ToolDefinition, ToolResult

class KnowledgeSearchArguments(BaseModel):
    query: str = Field(min_length=1, max_length=500)
    top_k: int = Field(default=3, ge=1, le=3)

    @field_validator("query")
    @classmethod
    def validate_query(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("query 不能为空字符")
        return cleaned

# 发给模型的参数 JSON Schema（只做描述；真正的校验靠 KnowledgeSearchArguments）
SEARCH_PARAMETERS = {
    "type": "object",
    "properties": {
        "query": {"type": "string", "description": "要搜索的知识库问题"},
        "top_k": {"type": "integer", "minimum": 1, "maximum": 3, "default": 3},
    },
    "required": ["query"],
}

class KnowledgeSearchTool(Tool):
    def __init__(self, search_service: SearchService, min_score: float = 0.40) -> None:
        self._search_service = search_service
        self._min_score = min_score

    @property
    def definition(self) -> ToolDefinition:
        return ToolDefinition(
            name="search_knowledge_base",
            description="搜索知识库，返回与查询最相关的文档片段。回答需要知识库事实的问题时使用。",
            parameters=SEARCH_PARAMETERS,
        )

    def execute(self, arguments: dict) -> ToolResult:
        # 业务参数二次校验；不合法会抛 ValidationError（注册表转成失败结果）
        parsed = KnowledgeSearchArguments.model_validate(arguments)

        summary = self._search_service.search(parsed.query, parsed.top_k, self._min_score)

        # 只返回必要字段，绝不返回向量、环境变量等敏感信息
        results = [
            {
                "document_id": r.document_id,
                "file_name": r.file_name,
                "chunk_index": r.chunk_index,
                "content": r.content,
                "score": r.score,
            }
            for r in summary.results
        ]

        return ToolResult(
            tool_call_id="",  # 占位，由注册表回填
            tool_name=self.definition.name,
            success=True,
            data={"results": results, "count": len(results)},
        )