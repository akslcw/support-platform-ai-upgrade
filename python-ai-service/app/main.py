import logging

from fastapi import FastAPI
from app.core.config import get_settings
from app.core.logging_config import configure_logging
from app.api.health import router as health_router
from app.api.chat import router as chat_router
from app.api.ticket_classification import router as ticket_classification_router
from app.api.documents import router as documents_router
from app.api.indexing import router as indexing_router
from app.api.search import router as search_router
from app.api.rag import router as rag_router
from app.api.tool_assistant import router as tool_assistant_router
from app.api.demo import router as demo_router
from app.api.classification import router as classification_router
from app.api.summary import router as summary_router
from app.api.reply_suggestion import router as reply_suggestion_router
from app.api.knowledge import router as knowledge_router
from app.api.knowledge_article_draft import router as knowledge_article_draft_router
from app.api.missing_information import router as missing_information_router
from app.api.error_handlers import register_error_handlers
from app.api.request_id import RequestIDMiddleware

logger = logging.getLogger(__name__)


settings = get_settings()
configure_logging(settings.log_level)

app = FastAPI(
    title="AI Capability Service",
    docs_url="/docs" if settings.enable_docs else None,
    openapi_url="/openapi.json" if settings.enable_docs else None,
)
app.add_middleware(RequestIDMiddleware)
register_error_handlers(app)
app.include_router(health_router)
app.include_router(chat_router)
app.include_router(ticket_classification_router)
app.include_router(documents_router)
app.include_router(indexing_router)
app.include_router(search_router)
app.include_router(rag_router)
app.include_router(tool_assistant_router)
app.include_router(demo_router)
app.include_router(classification_router)
app.include_router(summary_router)
app.include_router(reply_suggestion_router)
app.include_router(knowledge_router)
app.include_router(knowledge_article_draft_router)
app.include_router(missing_information_router)

# 安全的启动日志：只记录环境与文档开关，不记录 Settings 全量（含 MODEL_API_KEY）
logger.info("app_started env=%s docs_enabled=%s", settings.app_env, settings.enable_docs)
