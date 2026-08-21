from typing import Literal
from pydantic import BaseModel, Field

class TicketClassificationRequest(BaseModel):
    title: str = Field(min_length=1, max_length=200, description="工单标题")
    description: str = Field(min_length=1, max_length=4000, description="工单描述")

class TicketClassification(BaseModel):
    category: Literal["account", "system", "network", "other"]
    priority: Literal["low", "medium", "high"]
    reason: str = Field(min_length=1, max_length=300, description="一句简短理由")

class TicketClassificationData(BaseModel):
    classification: TicketClassification
    model_name: str
    elapsed_ms: int

class TicketClassificationResponse(BaseModel):
    success: bool = True
    data: TicketClassificationData
