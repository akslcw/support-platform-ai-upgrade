from pydantic import BaseModel, Field

class ChatRequest(BaseModel):
    message: str = Field(min_length = 1,
                        max_length = 2000,
                        description="用户输入的消息文本，长度 1～2000 字符"
                        )
    session_id: str | None = None

class ChatData(BaseModel):
    answer: str = Field(description="模型或 Mock 返回的文本")
    model_name: str = Field(description="实际使用的模型名")
    elapsed_ms: int = Field(description="本次模型调用耗时，毫秒")
    session_id: str | None = Field(default=None,
                                description="回显会话 ID"
                                )

class ChatResponse(BaseModel):
    success: bool = True
    data: ChatData

class ErrorResponse(BaseModel):
    success: bool = False
    error_code: str
    message: str = Field(description ="给调用方看的错误说明")
