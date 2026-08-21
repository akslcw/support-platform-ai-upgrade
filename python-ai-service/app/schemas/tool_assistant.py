from pydantic import BaseModel, Field, field_validator


class ToolAnswerRequest(BaseModel):
    question: str = Field(min_length=1, max_length=500, description="用户问题，长度 1～500")

    @field_validator("question")
    @classmethod
    def validate_question(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("question 不能为空白字符")
        return cleaned


class ToolResultItem(BaseModel):
    """工具执行结果摘要（对外返回，不含敏感数据）。"""

    tool_name: str = Field(description="被调用的工具名")
    success: bool = Field(description="工具是否执行成功")
    error: str | None = Field(default=None, description="失败时的错误信息")


class ToolSource(BaseModel):
    """来自真实搜索工具结果的来源片段。"""

    document_id: str = Field(description="命中片段的文档 ID")
    file_name: str = Field(description="命中片段的原始文件名")
    chunk_index: int = Field(description="命中片段在文档中的序号")
    content: str = Field(description="命中片段内容")
    score: float = Field(description="相似度分数")


class ToolAnswerData(BaseModel):
    """工具调用问答的返回数据。"""

    answer: str = Field(description="最终回答")
    model_name: str = Field(description="实际使用的模型名")
    tool_rounds: int = Field(description="工具调用轮数")
    tool_results: list[ToolResultItem] = Field(
        default_factory=list, description="工具执行结果摘要"
    )
    sources: list[ToolSource] = Field(
        default_factory=list, description="来自真实搜索工具结果的来源"
    )


class ToolAnswerResponse(BaseModel):
    success: bool = True
    data: ToolAnswerData
