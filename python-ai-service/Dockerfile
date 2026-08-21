FROM python:3.13-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1

WORKDIR /app

COPY requirements.txt ./
# 本服务仅用 CPU 推理（EMBEDDING_DEVICE=cpu）。Linux 上默认 PyPI 的 torch wheel 会连带拉取
# nvidia-* CUDA 依赖（nvidia_cublas 等，数百 MB），既用不上又易在网络受限时下载中断。
# 先从 PyTorch 官方 CPU 源安装 torch；随后 -r requirements.txt 中 torch==2.13.0 已满足，
# 不会重复安装，也不会再拉 CUDA 依赖。
RUN pip install --no-cache-dir torch==2.13.0 --index-url https://download.pytorch.org/whl/cpu \
    && pip install --no-cache-dir -r requirements.txt

RUN useradd --create-home --uid 10001 appuser

COPY app ./app

RUN chown -R appuser:appuser /app
USER appuser

EXPOSE 8000

CMD ["python", "-m", "uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
