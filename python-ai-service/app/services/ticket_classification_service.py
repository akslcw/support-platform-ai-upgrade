import json
import time

from app.models.model_client import ModelClient
from app.prompts.ticket_classification import build_ticket_classification_messages
from app.schemas.ticket_classification import TicketClassification, TicketClassificationData

class TicketClassificationService:
    def __init__(self,model_client:ModelClient) -> None:
        self._model_client = model_client

    def classify(self,title: str, description: str) -> TicketClassificationData:
        start = time.perf_counter()

        message = build_ticket_classification_messages(title,description)
        result = self._model_client.chat(message,response_format="json")
        elapsed_ms = (time.perf_counter() - start) * 1000

        obj = json.loads(result.content)
        classification = TicketClassification.model_validate(obj)

        return TicketClassificationData(
            classification=classification,
            model_name=result.model_name,
            elapsed_ms=int(round(elapsed_ms)),
        )