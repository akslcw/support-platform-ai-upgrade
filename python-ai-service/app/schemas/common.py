from pydantic import BaseModel, Field, field_validator


class TicketContext(BaseModel):
    title: str = Field(max_length=200)
    description: str = Field(max_length=10000)
    comments: list[str] = Field(default_factory=list)

    @field_validator("title", "description")
    @classmethod
    def reject_blank_text(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("字段不能为空")
        return cleaned

    @field_validator("comments")
    @classmethod
    def validate_comments(cls, values: list[str]) -> list[str]:
        if any(not item.strip() or len(item) > 5000 for item in values):
            raise ValueError("comments 中每条内容必须为非空且不超过 5000 字符")
        return [item.strip() for item in values]


class Citation(BaseModel):
    documentId: str
    title: str
    chunkIndex: int = Field(ge=0)
    excerpt: str


class ApiError(BaseModel):
    code: str
    message: str


class ErrorResponse(BaseModel):
    error: ApiError
