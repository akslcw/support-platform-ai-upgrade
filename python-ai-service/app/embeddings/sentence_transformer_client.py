from sentence_transformers import SentenceTransformer

from app.embeddings.embedding_client import EmbeddingClient

class SentenceTransformerEmbeddingClient (EmbeddingClient):

    def __init__(self, model_name: str, device: str) -> None:
        self._model_name = model_name
        self._model = SentenceTransformer(model_name, device=device)

    def embed_texts(self, texts: list[str]) ->list[list[float]]:
        if not texts:
            return []
        return self._model.encode(texts, normalize_embeddings=True).tolist()

    def model_name(self) -> str:
        return self._model_name