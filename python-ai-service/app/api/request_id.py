"""请求 ID 中间件：把一条链路的 request_id 串起来。

- 复用请求头 X-Request-ID（非空、可打印字符、长度 <= 64）；否则用 uuid4().hex 生成；
- 存入 request.state.request_id，并在响应头写回 X-Request-ID；
- 通过 ContextVar 注入到日志（见 app.core.logging_config.set_request_id）。

用 ContextVar 而非模块级全局变量：多请求并发时全局变量会被互相覆盖，
ContextVar 的值跟随当前执行上下文，每个请求各有一份。
"""
import re
import time
import uuid

from fastapi import Request
from starlette.middleware.base import BaseHTTPMiddleware
from starlette.types import ASGIApp

from app.core.logging_config import reset_trace_id, set_trace_id

X_REQUEST_ID = "X-Request-ID"  # 兼容阶段 06 客户端
X_TRACE_ID = "X-Trace-Id"
MAX_REQUEST_ID_LENGTH = 64
_TRACE_PATTERN = re.compile(r"^[A-Za-z0-9-]{8,64}$")


def _is_valid_request_id(value: str) -> bool:
    """非空、长度不超限、仅可打印字符（排除控制字符，防日志注入）。"""
    return bool(value) and bool(_TRACE_PATTERN.fullmatch(value))


class RequestIDMiddleware(BaseHTTPMiddleware):
    def __init__(self, app: ASGIApp) -> None:
        super().__init__(app)

    async def dispatch(self, request: Request, call_next):
        started = time.perf_counter()
        header = request.headers.get(X_TRACE_ID) or request.headers.get(X_REQUEST_ID, "")
        header = header.strip()
        request_id = header if _is_valid_request_id(header) else uuid.uuid4().hex

        request.state.request_id = request_id
        token = set_trace_id(request_id)
        try:
            response = await call_next(request)
            response.headers[X_TRACE_ID] = request_id
            response.headers[X_REQUEST_ID] = request_id
            return response
        finally:
            duration_ms = int((time.perf_counter() - started) * 1000)
            import logging
            logging.getLogger(__name__).info(
                "event=http_request method=%s path=%s status=%s durationMs=%s",
                request.method, request.url.path, getattr(locals().get("response"), "status_code", 500), duration_ms,
            )
            reset_trace_id(token)
