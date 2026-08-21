from app.models.model_client import MessageRole, ModelClient, ModelMessage
from app.prompts.tool_assistant import build_tool_assistant_messages
from app.schemas.tool_assistant import ToolAnswerData, ToolResultItem, ToolSource
from app.tools.contracts import ToolCall, ToolResult
from app.tools.registry import ToolRegistry

SEARCH_TOOL_NAME = "search_knowledge_base"


class ToolCallingService:
    def __init__(
        self,
        model_client: ModelClient,
        tool_registry: ToolRegistry,
        max_tool_rounds: int = 3,
    ) -> None:
        if max_tool_rounds < 1:
            raise ValueError("max_tool_rounds 必须 >= 1")
        self._model_client = model_client
        self._tool_registry = tool_registry
        self._max_tool_rounds = max_tool_rounds

    def answer(self, question: str) -> ToolAnswerData:
        messages = build_tool_assistant_messages(question)
        tool_results: list[ToolResultItem] = []
        sources: list[ToolSource] = []
        model_name = ""

        for round_index in range(1, self._max_tool_rounds + 1):
            result = self._model_client.chat(
                messages,
                response_format="text",
                tools=self._tool_registry.definitions(),
            )
            model_name = result.model_name

            # 模型没有请求工具：直接返回最终文字回答
            if not result.tool_calls:
                return ToolAnswerData(
                    answer=result.content or "",
                    model_name=model_name,
                    tool_rounds=round_index - 1,
                    tool_results=tool_results,
                    sources=sources,
                )

            # 本轮执行模型请求的所有工具调用
            round_results = [
                self._tool_registry.execute(call) for call in result.tool_calls
            ]

            for tool_result in round_results:
                tool_results.append(self._to_summary(tool_result))
                self._collect_sources(tool_result, sources)

            # 把模型请求与工具结果追加回消息，交回模型生成最终回答
            messages.append(self._assistant_message(result.tool_calls))
            for tool_result in round_results:
                messages.append(self._tool_message(tool_result))

        # 轮数用尽仍没有普通文本回答：停止并给出明确提示，避免无限循环
        return ToolAnswerData(
            answer=(
                f"已达到工具调用轮数上限（{self._max_tool_rounds} 轮），"
                "停止继续调用工具。请缩小问题范围后重试。"
            ),
            model_name=model_name,
            tool_rounds=self._max_tool_rounds,
            tool_results=tool_results,
            sources=sources,
        )

    @staticmethod
    def _assistant_message(tool_calls: list[ToolCall]) -> ModelMessage:
        return ModelMessage(
            role=MessageRole.ASSISTANT, content=None, tool_calls=tool_calls
        )

    @staticmethod
    def _tool_message(tool_result: ToolResult) -> ModelMessage:
        return ModelMessage(
            role=MessageRole.TOOL,
            content=tool_result.model_dump_json(),
            tool_call_id=tool_result.tool_call_id,
        )

    @staticmethod
    def _to_summary(tool_result: ToolResult) -> ToolResultItem:
        return ToolResultItem(
            tool_name=tool_result.tool_name,
            success=tool_result.success,
            error=tool_result.error,
        )

    @staticmethod
    def _collect_sources(tool_result: ToolResult, sources: list[ToolSource]) -> None:
        if not tool_result.success or tool_result.tool_name != SEARCH_TOOL_NAME:
            return
        for r in (tool_result.data or {}).get("results", []):
            sources.append(
                ToolSource(
                    document_id=r["document_id"],
                    file_name=r["file_name"],
                    chunk_index=r["chunk_index"],
                    content=r["content"],
                    score=r["score"],
                )
            )
