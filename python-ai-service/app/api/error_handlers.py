"""FastAPI 全局异常处理：把模型调用异常转成统一的对外 JSON 响应。

原则：handler 只按异常类型返回固定文案，绝不读取异常内容（str(exc)），
从而保证 API Key、URL 参数、供应商内部信息不会透传到前端。
"""
import logging

from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from app.core.exceptions import ModelRequestError, ModelResponseError, ModelTimeoutError, ModelUnavailableError, RetrievalError

logger = logging.getLogger(__name__)


def register_error_handlers(app: FastAPI) -> None:
    """注册模型调用异常的全局处理器。"""

    @app.exception_handler(ModelTimeoutError)
    async def _handle_model_timeout(_request: Request, _exc: ModelTimeoutError) -> JSONResponse:
        logger.warning("api_error code=MODEL_TIMEOUT status=504 type=%s", _exc.__class__.__name__)
        return _error_response(504, "UPSTREAM_MODEL_TIMEOUT", "模型服务响应超时，请稍后重试")

    @app.exception_handler(RequestValidationError)
    async def _handle_validation_error(_request: Request, _exc: RequestValidationError) -> JSONResponse:
        # 只记录字段路径和错误数量，绝不记录请求正文。
        locations = [".".join(str(part) for part in error.get("loc", ())) for error in _exc.errors()]
        logger.warning("api_error code=VALIDATION_ERROR status=422 errorCount=%d locations=%s", len(locations), locations)
        return _error_response(422, "VALIDATION_ERROR", "请求参数不合法")

    @app.exception_handler(ModelUnavailableError)
    async def _handle_model_unavailable(_request: Request, _exc: ModelUnavailableError) -> JSONResponse:
        logger.warning("api_error code=UPSTREAM_MODEL_ERROR status=502 type=%s", _exc.__class__.__name__)
        return _error_response(502, "UPSTREAM_MODEL_ERROR", "模型服务暂时不可用，请稍后重试")

    @app.exception_handler(ModelRequestError)
    async def _handle_model_request_error(_request: Request, _exc: ModelRequestError) -> JSONResponse:
        logger.warning("api_error code=UPSTREAM_MODEL_ERROR status=502 type=%s", _exc.__class__.__name__)
        return _error_response(502, "UPSTREAM_MODEL_ERROR", "模型服务返回结果不可用，请稍后重试")

    @app.exception_handler(RetrievalError)
    async def _handle_retrieval_error(_request: Request, _exc: RetrievalError) -> JSONResponse:
        logger.warning("api_error code=RETRIEVAL_ERROR status=502 type=%s", _exc.__class__.__name__)
        return _error_response(502, "RETRIEVAL_ERROR", "知识库检索暂时不可用，请稍后重试")

    @app.exception_handler(Exception)
    async def _handle_unexpected(_request: Request, _exc: Exception) -> JSONResponse:
        logger.exception("api_error code=INTERNAL_ERROR status=500 type=%s", _exc.__class__.__name__)
        return _error_response(500, "INTERNAL_ERROR", "服务暂时不可用，请稍后重试")


def _error_response(status_code: int, code: str, message: str) -> JSONResponse:
    """统一的错误响应体。"""
    return JSONResponse(
        status_code=status_code,
        content={
            "error": {
                "code": code,
                "message": message,
            },
        },
    )
