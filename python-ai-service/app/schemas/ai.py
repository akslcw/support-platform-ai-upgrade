from typing import Literal

from pydantic import BaseModel, Field, field_validator

from app.schemas.common import Citation, TicketContext


Category = Literal["ACCOUNT", "NETWORK", "SOFTWARE", "OTHER"]
Tone = Literal["PROFESSIONAL", "FRIENDLY"]


class TicketClassificationRequest(BaseModel):
    ticket: TicketContext
    allowedCategories: list[Category] = Field(min_length=1)


class TicketClassificationResponse(BaseModel):
    suggestedCategory: Category
    reason: str = Field(min_length=1)
    confidence: float = Field(ge=0, le=1)


class TicketSummaryRequest(BaseModel):
    ticket: TicketContext


class TicketSummaryResponse(BaseModel):
    summary: str = Field(min_length=1)
    keyPoints: list[str] = Field(default_factory=list)

    @field_validator("keyPoints")
    @classmethod
    def validate_key_points(cls, values: list[str]) -> list[str]:
        if len(values) > 5 or any(not value.strip() for value in values):
            raise ValueError("keyPoints 必须是最多 5 条非空字符串")
        return values


class TicketReplySuggestionRequest(BaseModel):
    ticket: TicketContext
    tone: Tone = "PROFESSIONAL"


class TicketReplySuggestionResponse(BaseModel):
    suggestedReply: str = Field(min_length=1, max_length=1500)
    warnings: list[str] = Field(default_factory=list)

    @field_validator("suggestedReply")
    @classmethod
    def validate_reply(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("suggestedReply 不能为空")
        return cleaned

    @field_validator("warnings")
    @classmethod
    def validate_warnings(cls, values: list[str]) -> list[str]:
        if len(values) > 3 or any(not value.strip() or len(value) > 200 for value in values):
            raise ValueError("warnings 必须是最多 3 条、每条不超过 200 字符的非空字符串")
        return [value.strip() for value in values]


class KnowledgeAnswerRequest(BaseModel):
    question: str = Field(max_length=2000)
    topK: int = Field(default=3, ge=1, le=5)

    @field_validator("question")
    @classmethod
    def reject_blank_question(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("question 不能为空")
        return cleaned


class KnowledgeAnswerResponse(BaseModel):
    hasAnswer: bool
    answer: str = Field(min_length=1)
    citations: list[Citation] = Field(default_factory=list)


class KnowledgeArticleDraftRequest(BaseModel):
    ticket: TicketContext


class KnowledgeArticleDraftResponse(BaseModel):
    draftTitle: str = Field(min_length=1, max_length=120)
    draftContent: str = Field(min_length=1, max_length=6000)
    suggestedTags: list[str] = Field(min_length=1, max_length=5)
    warnings: list[str] = Field(default_factory=list, max_length=3)

    @field_validator("draftTitle", "draftContent")
    @classmethod
    def validate_text(cls, value: str) -> str:
        value = value.strip()
        if not value:
            raise ValueError("草稿标题和正文不能为空")
        return value

    @field_validator("draftContent")
    @classmethod
    def validate_markdown(cls, value: str) -> str:
        lowered = value.lower()
        if any(token in lowered for token in ("<script", "<iframe", "javascript:")):
            raise ValueError("draftContent 包含不允许的危险内容")
        return value

    @field_validator("suggestedTags")
    @classmethod
    def validate_tags(cls, values: list[str]) -> list[str]:
        cleaned = []
        for value in values:
            value = value.strip()
            if value and len(value) <= 30 and value not in cleaned:
                cleaned.append(value)
        if not 1 <= len(cleaned) <= 5:
            raise ValueError("suggestedTags 必须包含 1 到 5 条有效标签")
        return cleaned

    @field_validator("warnings")
    @classmethod
    def validate_warnings(cls, values: list[str]) -> list[str]:
        cleaned = [value.strip() for value in values]
        if any(not value or len(value) > 200 for value in cleaned):
            raise ValueError("warnings 每条必须是 1 到 200 字符")
        return cleaned
