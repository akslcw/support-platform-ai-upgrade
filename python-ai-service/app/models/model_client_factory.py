from app.core.config import Settings
from app.models.deepseek_model_client import DeepSeekModelClient
from app.models.mock_model_client import MockModelClient
from app.models.model_client import ModelClient


def create_model_client(settings: Settings) -> ModelClient:
    """根据配置创建模型客户端。"""
    if settings.model_provider == "mock":
        return MockModelClient(model_name=settings.model_name)
    if settings.model_provider == "deepseek":
        return DeepSeekModelClient(
            model_name=settings.model_name,
            api_key=settings.model_api_key or "",
            timeout_seconds=settings.model_timeout_seconds,
            max_retries=settings.model_max_retries,
            retry_delay_seconds=settings.model_retry_delay_seconds,
        )
    raise ValueError(f"不支持的模型 provider: {settings.model_provider}")
