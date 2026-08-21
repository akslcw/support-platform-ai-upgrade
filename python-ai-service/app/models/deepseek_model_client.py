"""DeepSeek 模型客户端：通过 OpenAI 兼容接口调用 DeepSeek。"""
import json
import logging
import time

import httpx

from app.core.exceptions import ModelRequestError, ModelTimeoutError, ModelUnavailableError
from app.models.model_client import ModelChatResult, ModelClient, ModelMessage
from app.tools.contracts import ToolCall, ToolDefinition

logger = logging.getLogger(__name__)


class DeepSeekModelClient(ModelClient):
    """遵守 ModelClient 约定。"""

    BASE_URL = "https://api.deepseek.com/chat/completions"

    def __init__(
        self,
        model_name: str,
        api_key: str,
        timeout_seconds: float,
        max_retries: int = 0,
        retry_delay_seconds: float = 0.0,
    ) -> None:
        self._model_name = model_name
        self._api_key = api_key
        self._timeout_seconds = timeout_seconds
        self._max_retries = max_retries
        self._retry_delay_seconds = retry_delay_seconds

    def chat(
        self,
        messages: list[ModelMessage],
        response_format: str = "text",
        tools: list[ToolDefinition] | None = None,
    ) -> ModelChatResult:
        payload: dict = {
            "model": self._model_name,
            "messages": [self._to_provider_message(m) for m in messages],
        }

        if response_format == "text":
            pass  # 不额外添加 JSON 参数
        elif response_format == "json":
            payload["response_format"] = {"type": "json_object"}
        else:
            raise ValueError(f"不支持的 response_format: {response_format}（仅支持 text / json）")

        if tools:
            payload["tools"] = self._to_provider_tools(tools)

        # 重试循环：只捕获预期内的 httpx 网络/HTTP 异常，不吞掉代码 bug 或解析错误
        for attempt in range(self._max_retries + 1):
            logger.debug(
                "model_chat_attempt attempt=%d messages=%d has_tools=%s",
                attempt, len(messages), bool(tools),
            )
            try:
                data = self._request_once(payload)
                return self._parse_to_result(data)
            except httpx.TimeoutException as exc:
                # TimeoutException 是 TransportError 的子类，必须先于后者判断
                if attempt == self._max_retries:
                    logger.warning("model_call_failed type=ModelTimeoutError reason=timeout attempt=%d", attempt)
                    raise ModelTimeoutError("模型服务响应超时") from exc
                logger.warning("model_retry attempt=%d reason=timeout", attempt)
            except httpx.HTTPStatusError as exc:
                status = exc.response.status_code
                if status in (400, 401, 403):
                    logger.warning("model_call_failed type=ModelRequestError reason=http_%d attempt=%d", status, attempt)
                    raise ModelRequestError("模型服务拒绝了请求") from exc
                if status != 429 and not 500 <= status <= 599:
                    logger.warning("model_call_failed type=ModelUnavailableError reason=http_%d attempt=%d", status, attempt)
                    raise ModelUnavailableError("模型服务调用失败") from exc
                # 429 或 5xx：可重试；耗尽重试次数后给出统一对外提示
                if attempt == self._max_retries:
                    logger.warning("model_call_failed type=ModelUnavailableError reason=http_%d attempt=%d", status, attempt)
                    raise ModelUnavailableError("模型服务暂时不可用") from exc
                logger.warning("model_retry attempt=%d reason=http_%d", attempt, status)
            except httpx.TransportError as exc:
                if attempt == self._max_retries:
                    logger.warning("model_call_failed type=ModelUnavailableError reason=transport attempt=%d", attempt)
                    raise ModelUnavailableError("模型服务暂时不可用") from exc
                logger.warning("model_retry attempt=%d reason=transport", attempt)

            # 简单指数退避：第 attempt 次重试前等待 base * 2**attempt，不加 jitter
            time.sleep(self._retry_delay_seconds * (2 ** attempt))

    def _request_once(self, payload: dict) -> dict:
        """只做一次 HTTP 调用并返回响应 JSON，不负责重试。"""
        resp = httpx.post(
            self.BASE_URL,
            headers={
                "Authorization": f"Bearer {self._api_key}",
                "Content-Type": "application/json",
            },
            json=payload,
            timeout=self._timeout_seconds,
        )
        resp.raise_for_status()
        return resp.json()

    def _parse_to_result(self, data: dict) -> ModelChatResult:
        """把供应商响应 JSON 解析为 ModelChatResult。

        响应结构不符合预期（如没有 choices[0].message）属于服务端数据问题，
        转成 ModelUnavailableError 抛出；重试循环只捕获 httpx 异常，故不会重试。
        """
        try:
            message = data["choices"][0]["message"]
            content = message.get("content")
            tool_calls = self._to_tool_calls(message.get("tool_calls"))
        except (KeyError, IndexError, TypeError) as exc:
            raise ModelUnavailableError("模型服务返回了无效响应") from exc

        return ModelChatResult(
            content=content,
            model_name=self._model_name,
            tool_calls=tool_calls,
        )

    @staticmethod
    def _to_provider_message(message: ModelMessage) -> dict:
        """通用 ModelMessage → OpenAI/DeepSeek 的 messages 元素。"""
        provider_message: dict = {"role": message.role, "content": message.content}
        if message.tool_calls is not None:
            provider_message["tool_calls"] = [
                {
                    "id": call.id,
                    "type": "function",
                    "function": {
                        "name": call.name,
                        "arguments": json.dumps(call.arguments, ensure_ascii=False),
                    },
                }
                for call in message.tool_calls
            ]
        if message.tool_call_id is not None:
            provider_message["tool_call_id"] = message.tool_call_id
        return provider_message

    @staticmethod
    def _to_provider_tools(tools: list[ToolDefinition]) -> list[dict]:
        """通用 ToolDefinition → OpenAI/DeepSeek 的 tools 格式。"""
        return [
            {
                "type": "function",
                "function": {
                    "name": tool.name,
                    "description": tool.description,
                    "parameters": tool.parameters,
                },
            }
            for tool in tools
        ]

    @staticmethod
    def _to_tool_calls(raw_tool_calls: list[dict] | None) -> list[ToolCall]:
        """供应商响应里的 tool_calls → 通用 ToolCall 列表。"""
        if not raw_tool_calls:
            return []

        result = []
        for raw in raw_tool_calls:
            function = raw.get("function") or {}
            name = function.get("name", "")
            arguments = function.get("arguments") or "{}"
            if isinstance(arguments, str):
                try:
                    arguments = json.loads(arguments)
                except json.JSONDecodeError:
                    arguments = {}
            result.append(ToolCall(id=raw.get("id", ""), name=name, arguments=arguments))
        return result
