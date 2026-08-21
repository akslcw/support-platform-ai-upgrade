from pydantic import BaseModel, Field, field_validator


class RagAnswerRequest(BaseModel):
    question: str = Field(
        min_length=1, max_length=500,
        description="用户问题，长度 1～500",
    )
    top_k: int = Field(
        default=3, ge=1, le=5,
        description="检索命中条数，范围 1～5",
    )
    min_score: float = Field(
        default=0.40, ge=-1, le=1,
        description="最小相似度分数，范围 -1～1",
    )

    @field_validator("question")
    @classmethod
    def validate_quession(cls, value: str) -> str:
        cleaned = value.strip()
        if not cleaned:
            raise ValueError("question 不能为空白字符")
        return cleaned  


class RagSource(BaseModel):
    document_id: str = Field(description="命中片段的文档 ID")
    file_name: str = Field(description="命中片段的原始文件名")
    chunk_index: int = Field(description="命中片段在文档中的序号")
    content: str = Field(description="命中片段内容")
    score: float = Field(description="相似度分数")


class RagAnswerData(BaseModel):
    answer: str = Field(description="模型基于检索片段生成的回答")
    model_name: str = Field(description="实际使用的模型名")
    sources: list[RagSource] = Field(description="本次检索到的来源片段列表")
    retrieval_count: int = Field(description="实际检索到的片段数量")
    elapsed_ms: int = Field(description="总耗时，毫秒")


class RagAnswerResponse(BaseModel):
    success: bool = True
    data: RagAnswerData
