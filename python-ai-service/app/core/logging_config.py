"""应用日志配置：输出到标准输出，统一格式，含 request_id。

约束：
- 不写项目内日志文件，由容器/部署平台收集标准输出；
- 应用启动时只配置一次（幂等）；
- 只使用标准库 logging，不引入额外日志框架；
- 日志内容不应包含用户完整问题、知识库 chunk 正文、Authorization、
  API Key、完整模型响应等敏感信息（本模块提供格式骨架，内容由各调用方约束）。
"""
import logging
import sys
from contextvars import ContextVar

# 请求 ID 注入点：由 FastAPI 中间件调用 set_request_id 写入，
# 无请求上下文时记录为 "-"
_request_id_var: ContextVar[str] = ContextVar("_request_id", default="-")

_configured = False


def set_request_id(request_id: str) -> None:
    """在当前上下文写入 request_id，供日志格式读取。"""
    _request_id_var.set(request_id)


def set_trace_id(trace_id: str):
    return _request_id_var.set(trace_id)


def reset_trace_id(token) -> None:
    _request_id_var.reset(token)


def current_trace_id() -> str:
    return _request_id_var.get()


class _RequestIdFilter(logging.Filter):
    def filter(self, record: logging.LogRecord) -> bool:
        record.request_id = _request_id_var.get()
        return True


def configure_logging(log_level: str) -> None:
    """配置 root logger 输出到标准输出。多次调用只生效一次。"""
    global _configured
    if _configured:
        return
    _configured = True

    handler = logging.StreamHandler(sys.stdout)
    handler.setFormatter(
        logging.Formatter(
            fmt="%(asctime)s %(levelname)s %(name)s traceId=%(request_id)s %(message)s",
            datefmt="%Y-%m-%d %H:%M:%S",
        )
    )
    handler.addFilter(_RequestIdFilter())

    root = logging.getLogger()
    root.handlers.clear()  # 防御：清掉历史 handler，避免重复输出
    root.addHandler(handler)
    root.setLevel(log_level.upper())
