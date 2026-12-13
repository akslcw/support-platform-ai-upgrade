from app.embeddings.embedding_client import EmbeddingClient


class SentenceTransformerEmbeddingClient(EmbeddingClient):

    def __init__(self, model_name: str, device: str) -> None:
        self._model_name = model_name
        self._device = device
        self._model = None

    def _get_model(self):
        if self._model is None:
            from sentence_transformers import SentenceTransformer

            self._model = SentenceTransformer(self._model_name, device=self._device)
        return self._model

    def embed_texts(self, texts: list[str]) -> list[list[float]]:
        if not texts:
            return []
        return self._get_model().encode(texts, normalize_embeddings=True).tolist()

    def model_name(self) -> str:
        return self._model_name
