import logging

from app.tools.base import Tool
from app.tools.contracts import ToolCall, ToolDefinition, ToolResult

logger = logging.getLogger(__name__)


class ToolRegistry:
    """ 管理工具注册与分发 """

    def __init__(self) -> None:
        self._tools: dict[str, Tool] = {}

    def register(self, tool: Tool) -> None:
        name = tool.definition.name
        if name in self._tools:
            raise ValueError(f"工具 '{name}' 已注册，不能重复注册")
        self._tools[name] = tool

    def definitions(self) -> list[ToolDefinition]:
        # 按注册表顺序返回，顺序稳定，可复现
        return [tool.definition for tool in self._tools.values()]

    def execute(self, tool_call: ToolCall) -> ToolResult:
        tool = self._tools.get(tool_call.name)
        if tool is None:
            result = ToolResult(
                tool_call_id=tool_call.id,
                tool_name=tool_call.name,
                success=False,
                error=f"未注册的工具： {tool_call.name}",
            )
            self._log_completed(result)
            return result

        try:
            result = tool.execute(tool_call.arguments)
            # 工具内部用占位符填充调用标识，这里统一回填真实的 tool_call_id / tool_name
            result = result.model_copy(
                update={"tool_call_id": tool_call.id, "tool_name": tool_call.name}
            )
        except ValueError as exc:
            # 参数校验/业务错误：消息本身可读，可直接返回
            result = ToolResult(
                tool_call_id=tool_call.id,
                tool_name=tool_call.name,
                success=False,
                error=str(exc),
            )
        except Exception:
            # 未知异常：不泄露堆栈、路径、密钥等内部细节
            result = ToolResult(
                tool_call_id=tool_call.id,
                tool_name=tool_call.name,
                success=False,
                error="工具执行失败，请稍后重试",
            )

        self._log_completed(result)
        return result

    @staticmethod
    def _log_completed(result: ToolResult) -> None:
        # 只记录名称与成败，不记录参数中的用户文本或工具结果全文
        logger.info("tool_completed name=%s success=%s", result.tool_name, result.success)