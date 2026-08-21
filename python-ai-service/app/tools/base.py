from abc import ABC, abstractmethod
from app.tools.contracts import ToolDefinition,ToolResult

class Tool(ABC):
    """ 所有可注册工具的抽象基类 """

    @property
    @abstractmethod
    def definition(self) -> ToolDefinition:
        """返回工具的说明书（发给模型）。"""
        ...

    @abstractmethod
    def execute(self, arguments: dict) -> ToolResult:
        """按 arguments 执行工具，返回结构化结果。"""
        ...