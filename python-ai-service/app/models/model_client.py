from enum import StrEnum

from pydantic import BaseModel, Field

from app.tools.contracts import ToolCall, ToolDefinition


class MessageRole(StrEnum):
    """消息角色（值是字符串，可直接用于 ModelMessage.role）。

    - SYSTEM：给模型的规则（可用时使用工具、不能编造工具结果）
    - USER：用户问题
    - ASSISTANT：模型回复；请求工具时承载 tool_calls
    - TOOL：程序执行 ToolResult 后回传的 JSON 字符串
    """
    SYSTEM = "system"
    USER = "user"
    ASSISTANT = "assistant"
    TOOL = "tool"


class ModelMessage(BaseModel):
    """一条对话消息。工具调用时 assistant 消息带 tool_calls，tool 消息带 tool_call_id。"""

    role: str = Field(description="消息角色（system / user / assistant / tool）")
    content: str | None = Field(default=None, description="消息文本；请求工具的 assistant 消息可为 None")
    tool_calls: list[ToolCall] | None = Field(default=None, description="模型请求的工具调用（仅 assistant 消息）")
    tool_call_id: str | None = Field(default=None, description="对应 ToolCall.id（仅 tool 消息）")


class ModelChatResult(BaseModel):
    """模型一次 chat 调用的结构化结果。"""

    content: str | None = Field(default=None, description="模型生成的文本；请求工具时可为 None")
    model_name: str = Field(description="实际使用的模型名")
    tool_calls: list[ToolCall] = Field(default_factory=list, description="模型请求的工具调用列表")


class ModelClient:
    def chat(
        self,
        messages: list[ModelMessage],
        response_format: str = "text",
        tools: list[ToolDefinition] | None = None,
    ) -> ModelChatResult:
        raise NotImplementedError("子类必须实现 chat 方法")
