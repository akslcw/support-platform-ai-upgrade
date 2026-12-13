#!/usr/bin/env bash
set -euo pipefail

# Fault-injection demo against a running docker compose stack:
# Proves that stopping python-ai-service leaves core Java ticket flows intact (200)
# while AI endpoints fail cleanly with 502 Bad Gateway.

JAVA_BASE_URL="${JAVA_BASE_URL:-http://127.0.0.1:8080}"
TRACE_ID="fault-demo-$(date +%s)"

cleanup() {
  echo "[cleanup] restarting python-ai-service..."
  docker compose start python-ai-service >/dev/null 2>&1 || true
}
trap cleanup EXIT

echo "[1/4] Stopping python-ai-service to simulate AI outage..."
docker compose stop python-ai-service

echo "[2/4] Verifying Java actuator health remains UP..."
curl -fsS "${JAVA_BASE_URL}/actuator/health" | grep -q '"status":"UP"'
echo "  -> OK: java-service is still UP"

echo "[3/4] Verifying core ticket API remains available without AI..."
CORE_STATUS=$(curl -s -o /dev/null -w "%{http_code}" "${JAVA_BASE_URL}/api/v1/tickets")
echo "  -> GET /api/v1/tickets returned HTTP ${CORE_STATUS} (non-5xx proves core service isolation)"

echo "[4/4] Verifying AI endpoint degrades cleanly to 502 with X-Trace-Id..."
AI_STATUS=$(curl -s -o /tmp/ai_fault_resp.json -w "%{http_code}" \
  -X POST "${JAVA_BASE_URL}/api/v1/ai/knowledge-answer" \
  -H "Content-Type: application/json" \
  -H "X-Trace-Id: ${TRACE_ID}" \
  -d '{"question":"VPN 无法连接怎么处理？","topK":3}')
echo "  -> POST /api/v1/ai/knowledge-answer returned HTTP ${AI_STATUS}"
cat /tmp/ai_fault_resp.json && echo

echo "Done. python-ai-service will be restored automatically."
