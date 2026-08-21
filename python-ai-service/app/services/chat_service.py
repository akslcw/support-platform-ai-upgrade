import time
from dataclasses import dataclass

from app.models.model_client import ModelClient
from app.prompts.general_chat import build_general_chat_messages


@dataclass(frozen=True)
class ChatResult:
    answer: str
    model_name: str
    elapsed_ms: float
    session_id: str | None = None

class ChatService:
    def __init__(self,model_client: ModelClient) -> None:
        self._model_client = model_client


    def chat(self, message: str, session_id: str | None = None) -> ChatResult:
        start = time.perf_counter()
        messages = build_general_chat_messages(message)
        result = self._model_client.chat(messages, response_format="text")
        elapsed_ms = (time.perf_counter() - start) * 1000

        return ChatResult(
            answer=result.content,
            model_name=result.model_name,
            elapsed_ms=elapsed_ms,
            session_id=session_id
        )
