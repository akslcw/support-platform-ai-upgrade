from pydantic import BaseModel, Field

class IndexData(BaseModel):
    """重建索引后的摘要。"""
    embedding_model: str = Field(description="向量化所用模型名")
    document_count: int = Field(description="文档数")
    chunk_count: int = Field(description="片段（向量记录）总数")
    dimension: int = Field(description="向量维度")

class IndexResponse(BaseModel):
    success: bool = True
    data: IndexData

class IndexStatusData(BaseModel):
    """索引已构建时的摘要，不含原始向量。"""
    embedding_model: str = Field(description="向量化所用模型名")
    dimension: int = Field(description="向量维度")
    record_count: int = Field(description="向量记录总数")
    document_count: int = Field(description="去重后的文档数")


class IndexStatusResponse(BaseModel):
    success: bool = True
    built: bool = Field(description="索引是否已构建；False 表示尚未构建")
    data: IndexStatusData | None = Field(default=None, description="built 为 False 时为 None")