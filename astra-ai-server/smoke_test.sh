#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "=== 1. Running pytest suite ==="
.venv/bin/python -m pytest -v tests/test_server.py

echo "=== 2. Running live smoke test against updated FastAPI + Ollama qwen2.5:7b ==="
PORT="${ASTRA_SMOKE_PORT:-8011}"
.venv/bin/uvicorn main:app --host 127.0.0.1 --port "$PORT" >/tmp/astra_smoke_uvicorn.log 2>&1 &
SERVER_PID=$!
trap 'kill "$SERVER_PID" 2>/dev/null || true' EXIT

for _ in $(seq 1 20); do
  if curl -sSf "http://127.0.0.1:${PORT}/health" >/dev/null 2>&1; then
    break
  fi
  sleep 0.5
done

echo "--- GET /health ---"
curl -sS "http://127.0.0.1:${PORT}/health"
echo ""

echo "--- POST /api/v1/chat ---"
CHAT_RESP="$(curl -sS -m 45 -X POST "http://127.0.0.1:${PORT}/api/v1/chat" \
  -H "Content-Type: application/json" \
  -d '{"message":"I have 680 kcal and 55g protein left today. Suggest one high-protein meal with macros.","conversation_history":[],"user_context":{"profile":{"name":"Krishna","goal":"Maintain"},"nutrition_today":{"calories_logged":1520,"calories_remaining":680,"protein_g":95,"protein_remaining_g":55}}}' )"
echo "$CHAT_RESP"

.venv/bin/python -c '
import json, sys
data = json.loads(sys.argv[1])
reply = data.get("reply_markdown", "").strip()
assert len(reply) > 25, f"Reply too short: {reply!r}"
assert not reply.startswith("{\"query\""), f"Echoed raw tool JSON: {reply!r}"
print("SMOKE_TEST_VERIFIED: reply_len=", len(reply), "ui_blocks=", len(data.get("ui_blocks", [])), "app_actions=", len(data.get("app_actions", [])))
' "$CHAT_RESP"
