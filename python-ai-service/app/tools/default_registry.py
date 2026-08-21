"""默认工具注册表：组装只读工具，供 Router 复用。"""

from app.api.indexing import _json_vector_store
from app.api.search import _search_service
from app.tools.knowledge_search_tool import KnowledgeSearchTool
from app.tools.knowledge_status_tool import KnowledgeStatusTool
from app.tools.registry import ToolRegistry


def build_default_registry() -> ToolRegistry:
    """把两个只读工具注册到 ToolRegistry。

    复用 app.api 下已创建的 SearchService / JsonVectorStore 单例，避免重复加载本地
    Embedding 模型（加载模型开销大）。这是当前学习项目的简化做法，后续应改为依赖注入。
    """
    registry = ToolRegistry()
    registry.register(KnowledgeSearchTool(search_service=_search_service))
    registry.register(KnowledgeStatusTool(json_vector_store=_json_vector_store))
    return registry
