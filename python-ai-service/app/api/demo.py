from fastapi import APIRouter
from pydantic import BaseModel, field_validator


router = APIRouter(prefix="/api/v1/ai/demo", tags=["demo"])


class EchoRequest(BaseModel):
    message: str

    @field_validator("message")
    @classmethod
    def validate_message(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("message 不能为空")
        return cleaned


class EchoResponse(BaseModel):
    message: str
    reply: str
    service: str


@router.post("/echo", response_model=EchoResponse)
def echo(request: EchoRequest) -> EchoResponse:
    return EchoResponse(
        message=request.message,
        reply=f"已收到：{request.message}",
        service="python-ai-service",
    )
