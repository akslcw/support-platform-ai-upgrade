class ModelClientError(Exception):
    """模型调用失败的公共父类。"""

    default_message = "模型服务暂时不可用，请稍后重试"

    def __init__(self, message: str | None = None):
        # 只承载安全、固定的对外文案；不夹带 API Key、原始响应、路径或堆栈
        super().__init__(message or self.default_message)


class ModelTimeoutError(ModelClientError):
    """模型调用超时。"""

    default_message = "模型响应超时，请稍后重试"


class ModelUnavailableError(ModelClientError):
    """模型服务不可用。"""

    default_message = "模型服务暂时不可用，请稍后重试"


class ModelRequestError(ModelClientError):
    """模型请求参数错误或调用失败。"""

    default_message = "模型请求失败，请稍后重试"


class ModelResponseError(ModelRequestError):
    """模型返回无法解析或不符合契约。"""


class RetrievalError(ModelClientError):
    """检索器或向量存储失败。"""
