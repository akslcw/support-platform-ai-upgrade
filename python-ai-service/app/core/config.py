import os
from dataclasses import dataclass
from pathlib import Path

from dotenv import load_dotenv


PROJECT_ROOT = Path(__file__).resolve().parents[2]
load_dotenv(PROJECT_ROOT / ".env")


@dataclass(frozen=True)
class Settings:
    model_provider: str
    model_name: str
    model_api_key: str | None
    model_timeout_seconds: float
    model_max_retries: int              # 首次请求失败后最多额外重试次数（总请求 = 1 + 该值）
    model_retry_delay_seconds: float    # 指数退避的基础等待秒数

    # Embedding（向量化）相关配置
    embedding_provider: str          # 当前固定为 local，为后续替换实现留边界
    embedding_model_name: str        # Hugging Face 模型名称
    embedding_device: str            # 使用 cpu，不要求 GPU
    vector_store_path: Path          # 索引 JSON 的绝对路径（已按 PROJECT_ROOT 解析）

    # 应用运行配置
    app_env: str            # development / test / production
    log_level: str          # DEBUG / INFO / WARNING / ERROR
    enable_docs: bool       # 是否提供 /docs 与 /openapi.json

    


def read_bool(name: str, default: bool) -> bool:
    """读取布尔环境变量；值只能是 true/1/yes 或 false/0/no（忽略大小写）。"""
    raw = os.getenv(name)
    if raw is None:
        return default
    if raw.lower() in {"true", "1", "yes"}:
        return True
    if raw.lower() in {"false", "0", "no"}:
        return False
    raise ValueError(f"{name} 必须是 true 或 false")


def _resolve_vector_store_path(raw_path: str) -> Path:
    # 调用方只提供相对路径：保存路径固定在项目根目录：禁止由 HTTP 传入
    path = Path(raw_path)
    return path if path.is_absolute() else PROJECT_ROOT /path


def get_settings() -> Settings:
    timeout_text = os.getenv("MODEL_TIMEOUT_SECONDS", "6")
    timeout_seconds = float(timeout_text)
    

    if timeout_seconds <= 0:
        raise ValueError("MODEL_TIMEOUT_SECONDS 必须大于 0")

    max_retries_text = os.getenv("MODEL_MAX_RETRIES", "2")
    max_retries = int(max_retries_text)

    if max_retries < 0:
        raise ValueError("MODEL_MAX_RETRIES 必须大于等于 0")

    retry_delay_text = os.getenv("MODEL_RETRY_DELAY_SECONDS", "0.5")
    retry_delay_seconds = float(retry_delay_text)

    if retry_delay_seconds < 0:
        raise ValueError("MODEL_RETRY_DELAY_SECONDS 必须大于等于 0")

    app_env = os.getenv("APP_ENV", "development")
    if app_env not in {"development", "test", "production"}:
        raise ValueError("APP_ENV 必须是 development / test / production")

    log_level = os.getenv("LOG_LEVEL", "INFO")
    if log_level not in {"DEBUG", "INFO", "WARNING", "ERROR"}:
        raise ValueError("LOG_LEVEL 必须是 DEBUG / INFO / WARNING / ERROR")

    enable_docs = read_bool("ENABLE_DOCS", True)

    return Settings(
        model_provider=os.getenv("MODEL_PROVIDER", "mock"),
        model_name=os.getenv("MODEL_NAME", "mock-chat-v1"),
        model_api_key=os.getenv("MODEL_API_KEY") or None,
        model_timeout_seconds=timeout_seconds,
        model_max_retries=max_retries,
        model_retry_delay_seconds=retry_delay_seconds,
        embedding_provider=os.getenv("EMBEDDING_PROVIDER", "local"),
        embedding_model_name=os.getenv(
            "EMBEDDING_MODEL_NAME",
            "BAAI/bge-small-zh-v1.5",
        ),
        embedding_device=os.getenv("EMBEDDING_DEVICE", "cpu"),
        vector_store_path=_resolve_vector_store_path(
            os.getenv("VECTOR_STORE_PATH", "data/vector_store/index.json")
        ),
        app_env=app_env,
        log_level=log_level,
        enable_docs=enable_docs,
    )
