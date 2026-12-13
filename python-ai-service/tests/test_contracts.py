import json
import os
from pathlib import Path

import pytest
from fastapi.testclient import TestClient
from pydantic import ValidationError

os.environ.setdefault("APP_ENV", "test")
os.environ.setdefault("MODEL_PROVIDER", "mock")

from app.main import app
from app.schemas.ai import (
    KnowledgeAnswerResponse,
    TicketClassificationResponse,
    TicketReplySuggestionResponse,
    TicketSummaryResponse,
)
from app.schemas.common import ErrorResponse
from app.schemas.missing_information import MissingItem

CONTRACTS_DIR = Path(__file__).resolve().parents[2] / "contracts"


def load_contract(filename: str) -> dict:
    path = CONTRACTS_DIR / filename
    assert path.exists(), f"Missing shared contract fixture: {path}"
    return json.loads(path.read_text(encoding="utf-8"))


@pytest.mark.parametrize(
    ("filename", "model_cls"),
    [
        ("classification-success.json", TicketClassificationResponse),
        ("summary-success.json", TicketSummaryResponse),
        ("reply-suggestion-success.json", TicketReplySuggestionResponse),
        ("rag-no-answer.json", KnowledgeAnswerResponse),
        ("rag-answer.json", KnowledgeAnswerResponse),
        ("error.json", ErrorResponse),
    ],
)
def test_shared_contract_fixtures_match_pydantic_schemas(filename: str, model_cls) -> None:
    payload = load_contract(filename)
    parsed = model_cls.model_validate(payload)
    assert parsed.model_dump() == payload


def test_missing_info_schema_rejects_sensitive_credential_prompts() -> None:
    with pytest.raises(ValidationError):
        MissingItem(
            field="ERROR_MESSAGE",
            reason="需要核对登录失败原因",
            suggestedQuestion="请提供您的登录密码以便排查",
        )


def test_health_and_trace_id_propagation() -> None:
    client = TestClient(app)
    trace_id = "trace-contract-check-001"
    resp = client.get("/health", headers={"X-Trace-Id": trace_id})
    assert resp.status_code == 200
    assert resp.headers.get("X-Trace-Id") == trace_id


def test_classification_endpoint_mock_mode_matches_contract() -> None:
    client = TestClient(app)
    resp = client.post(
        "/api/v1/ai/ticket-classification",
        headers={"X-Trace-Id": "trace-classify-001"},
        json={
            "ticket": {
                "title": "VPN 无法连接",
                "description": "今天早上开始客户端提示连接超时",
                "comments": ["已重启路由器，问题依旧"],
            },
            "allowedCategories": ["ACCOUNT", "NETWORK", "SOFTWARE", "OTHER"],
        },
    )
    assert resp.status_code == 200
    parsed = TicketClassificationResponse.model_validate(resp.json())
    assert parsed.suggestedCategory in {"ACCOUNT", "NETWORK", "SOFTWARE", "OTHER"}
    assert 0.0 <= parsed.confidence <= 1.0


def test_validation_error_uses_nested_error_contract() -> None:
    client = TestClient(app)
    resp = client.post(
        "/api/v1/ai/ticket-classification",
        json={
            "ticket": {
                "title": "   ",
                "description": "描述不为空",
                "comments": [],
            },
            "allowedCategories": ["NETWORK"],
        },
    )
    assert resp.status_code == 422
    parsed = ErrorResponse.model_validate(resp.json())
    assert parsed.error.code
    assert parsed.error.message
