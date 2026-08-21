from pydantic import BaseModel, Field

class SearchRequest(BaseModel):
    query: str = Field(
        min_length=1, max_length=500,
        description="检索查询文本，长度 1～500",
    )
    top_k: int = Field(
        default=3, ge=1, le=10,
        description="返回命中条数，范围 1～10",
    )
    min_score: float = Field(
        default=0.40, ge=-1, le=1,
        description="最小相似度分数，范围 -1～1",
    )

class SearchHit(BaseModel):
    document_id: str = Field(description="命中片段的文档 ID")
    file_name: str = Field(description="命中片段的原始文件名")
    chunk_index: int = Field(description="命中片段在文档中的序号")
    content: str = Field(description="命中片段内容")
    score: float = Field(description="相似度分数")

class SearchData(BaseModel):
    query: str = Field(description="回显的查询文本")
    embedding_model: str = Field(description="向量化所用模型名")
    hits: list[SearchHit] = Field(description="命中结果列表，按分数降序")


class SearchResponse(BaseModel):
    success: bool = True
    data: SearchData