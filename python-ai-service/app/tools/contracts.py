from pydantic import BaseModel, Field

class ToolDefinition(BaseModel):
    name: str = Field(description="工具唯一名称，用于注册表定位")
    description: str = Field(description="工具用途说明，帮助模型判断何时调用")
    parameters: dict = Field(description="工具输入参数的 JSON Schema")

class ToolCall(BaseModel):
    id: str = Field(description="本次工具调用的唯一 ID")
    name: str = Field(description="要调用的工具名称")
    arguments: dict = Field(description="工具调用参数，键值对")

class ToolResult(BaseModel):
    tool_call_id: str = Field(description="对应的 ToolCall.id")
    tool_name: str = Field(description="被执行的工具名称")
    success: bool = Field(description="工具是否执行成功")
    data: dict | None = Field(default=None, description="执行成功时的返回数据")
    error: str | None = Field(default=None, description="执行失败时的错误信息")