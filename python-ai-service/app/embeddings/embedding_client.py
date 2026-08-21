class EmbeddingClient:
    def embed_texts(self,texts: list[str]) -> list[list[float]]:
        raise NotImplementedError("子类必须实现 embed_texts 方法")

    def model_name(self) -> str:
        raise NotImplementedError("子类必须实现 model_name 方法")

