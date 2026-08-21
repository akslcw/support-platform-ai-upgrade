from pydantic import BaseModel, Field


class DocumentSummary(BaseModel):
    """单篇文档的导入摘要。"""

    document_id: str = Field(description="文档 ID（取自文件名去后缀）")
    file_name: str = Field(description="原始文件名")
    char_count: int = Field(description="清洗后的字符数")
    chunk_count: int = Field(description="该文档切分出的片段数")


class ImportData(BaseModel):
    """导入响应中的 data 部分。"""

    documents: list[DocumentSummary] = Field(description="本次导入的文档摘要列表")
    total_chunks: int = Field(description="本次导入的片段总数")


class ImportResponse(BaseModel):
    """导入接口的成功响应。"""

    success: bool = True
    data: ImportData
