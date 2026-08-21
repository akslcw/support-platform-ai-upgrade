from typing import Literal
from pydantic import BaseModel, Field, field_validator, model_validator
from app.schemas.common import TicketContext

MissingField = Literal["ERROR_MESSAGE", "SCREENSHOT", "OCCURRENCE_TIME", "CLIENT_VERSION", "NETWORK_ENVIRONMENT", "REPRODUCTION_STEPS"]

class MissingInformationRequest(BaseModel):
    ticket: TicketContext
    allowedFields: list[MissingField] = Field(min_length=1, max_length=6)
    @field_validator("allowedFields")
    @classmethod
    def unique_fields(cls, values):
        if len(set(values)) != len(values): raise ValueError("allowedFields 不能重复")
        return values

class MissingItem(BaseModel):
    field: MissingField
    reason: str = Field(min_length=1, max_length=300)
    suggestedQuestion: str = Field(min_length=1, max_length=300)
    @field_validator("suggestedQuestion")
    @classmethod
    def reject_sensitive_request(cls, value):
        lowered = value.lower()
        if any(token in lowered for token in ("密码", "password", "验证码", "token", "令牌", "api key")):
            raise ValueError("不能要求敏感凭证")
        return value.strip()

class MissingInformationResponse(BaseModel):
    needsMoreInfo: bool
    missingItems: list[MissingItem] = Field(max_length=5)
    @model_validator(mode="after")
    def consistent(self):
        if not self.needsMoreInfo and self.missingItems:
            raise ValueError("needsMoreInfo=false 时 missingItems 必须为空")
        return self
