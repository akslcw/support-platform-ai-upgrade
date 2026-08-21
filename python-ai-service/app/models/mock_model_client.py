"""Mock 模型客户端：稳定验证调用链，不产生真实 AI 答案，也不发起真实网络请求。"""
import json
import logging
import time

from app.models.model_client import ModelChatResult, ModelClient, ModelMessage
from app.tools.contracts import ToolCall, ToolDefinition

logger = logging.getLogger(__name__)


class MockModelClient(ModelClient):
    """模拟模型客户端。"""

    def __init__(self, model_name: str) -> None:
        self._model_name = model_name

    def chat(
        self,
        messages: list[ModelMessage],
        response_format: str = "text",
        tools: list[ToolDefinition] | None = None,
    ) -> ModelChatResult:
        started = time.perf_counter()
        feature = (messages[-1].content.splitlines()[0] if messages else "unknown").replace("-v1", "")
        logger.info("event=model_call feature=%s outcome=started", feature)
        # 收到工具结果后的第二轮：返回普通文本，不再请求工具
        if self._has_tool_result(messages):
            return ModelChatResult(
                content=self._final_answer(messages),
                model_name=self._model_name,
                tool_calls=[],
            )

        user_message = messages[-1].content

        # 命中关键词时，第一次返回对应的 ToolCall（可预测）
        if tools:
            tool_call = self._maybe_tool_call(user_message, tools)
            if tool_call is not None:
                return ModelChatResult(
                    content=None, model_name=self._model_name, tool_calls=[tool_call]
                )

        # 普通文本 / JSON（与历史行为一致）
        if response_format == "text":
            content = f"[mock] 已收到你的问题：{user_message}"
        elif response_format == "json":
            if user_message and "ticket-classification-v1" in user_message:
                content = json.dumps({"suggestedCategory": "NETWORK", "reason": "Mock 分类建议", "confidence": 0.82}, ensure_ascii=False)
            elif user_message and "ticket-summary-v1" in user_message:
                content = json.dumps({"summary": "工单信息较少，当前需要进一步处理。", "keyPoints": []}, ensure_ascii=False)
            elif user_message and "ticket-reply-suggestion-v1" in user_message:
                content = json.dumps({"suggestedReply": "您好，已收到您的反馈，请提供错误截图以便继续排查。", "warnings": ["发送前请人工核对事实。"]}, ensure_ascii=False)
            elif user_message and "knowledge-answer-v1" in user_message:
                content = json.dumps({"answer": "请先检查网络和 VPN 客户端版本。", "usedSourceIndexes": [1]}, ensure_ascii=False)
            elif user_message and "knowledge-article-draft-v1" in user_message:
                content = json.dumps({"draftTitle": "VPN 连接超时排查指南", "draftContent": "## 现象\nVPN 连接出现超时。\n\n## 排查步骤\n1. 确认客户端版本。\n2. 更新客户端后重新连接。\n\n## 注意事项\n发布前请人工核对版本要求。", "suggestedTags": ["VPN", "网络"], "warnings": ["请人工确认版本要求和适用范围。"]}, ensure_ascii=False)
            elif user_message and "ticket-missing-information-v1" in user_message:
                content = json.dumps({"needsMoreInfo": True, "missingItems": [{"field": "ERROR_MESSAGE", "reason": "当前描述没有具体错误信息。", "suggestedQuestion": "请提供完整错误提示或截图。"}]}, ensure_ascii=False)
            else:
                content = json.dumps({"category": "account", "priority": "medium", "reason": "Mock 分类结果，用于验证解析流程"}, ensure_ascii=False)
        else:
            raise ValueError(f"不支持的 response_format: {response_format}")

        logger.info("event=model_call feature=%s outcome=success durationMs=%d", feature, int((time.perf_counter() - started) * 1000))
        return ModelChatResult(content=content, model_name=self._model_name, tool_calls=[])

    @staticmethod
    def _has_tool_result(messages: list[ModelMessage]) -> bool:
        return any(m.role == "tool" for m in messages)

    def _final_answer(self, messages: list[ModelMessage]) -> str:
        tool_messages = [m for m in messages if m.role == "tool"]
        return f"[mock] 已基于 {len(tool_messages)} 条工具结果生成最终回答"

    @staticmethod
    def _maybe_tool_call(text: str, tools: list[ToolDefinition]) -> ToolCall | None:
        tool_names = {t.name for t in tools}

        # “状态”优先：避免“知识库当前索引状态”被误判为搜索
        if "状态" in text and "get_knowledge_base_status" in tool_names:
            return ToolCall(
                id="call_mock_status", name="get_knowledge_base_status", arguments={}
            )

        if any(k in text for k in ("VPN", "密码", "知识库")) and "search_knowledge_base" in tool_names:
            return ToolCall(
                id="call_mock_search",
                name="search_knowledge_base",
                arguments={"query": text, "top_k": 3},
            )

        return None
