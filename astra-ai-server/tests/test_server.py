from __future__ import annotations

import asyncio
import json
import sys
from pathlib import Path
from typing import Any

from fastapi.testclient import TestClient

SERVER_DIR = Path(__file__).resolve().parents[1]
if str(SERVER_DIR) not in sys.path:
    sys.path.insert(0, str(SERVER_DIR))

from agent import AstraAgent
from config import Settings
from main import create_app
from memory_store import MemoryStore
from models import ChatRequest
import web_tools


def _make_settings(tmp_path: Path) -> Settings:
    return Settings(
        ollama_base_url="http://localhost:11434",
        chat_model="qwen2.5:7b",
        embed_model="nomic-embed-text",
        memory_db_path=tmp_path / "test_memory.db",
        ollama_timeout_seconds=10.0,
        web_timeout_seconds=5.0,
    )


def test_memory_store_embedding_cosine_and_keyword_fallback(tmp_path: Path) -> None:
    store = MemoryStore(tmp_path / "mem.db")

    async def fake_embed(text: str) -> list[float] | None:
        t = text.lower()
        if "shoulder" in t or "injury" in t or "pain" in t:
            return [1.0, 0.0, 0.0]
        if "vegetarian" in t or "protein" in t or "diet" in t:
            return [0.0, 1.0, 0.0]
        return [0.0, 0.0, 1.0]

    asyncio.run(store.save_memory("Left shoulder impingement on deep bench press", category="injury", importance=5, embed_fn=fake_embed))
    asyncio.run(store.save_memory("Vegetarian athlete targeting 150g protein daily", category="diet", importance=4, embed_fn=fake_embed))

    assert store.count_memories() == 2

    recalled_emb = asyncio.run(
        store.retrieve_memories("Can I barbell bench press with shoulder pain?", limit=1, embed_fn=fake_embed)
    )
    assert len(recalled_emb) == 1
    assert "shoulder" in recalled_emb[0].fact.lower()

    # Keyword fallback when embedding server is offline (returns None)
    async def offline_embed(_: str) -> list[float] | None:
        return None

    recalled_kw = asyncio.run(
        store.retrieve_memories("Give me vegetarian high protein dinner ideas", limit=1, embed_fn=offline_embed)
    )
    assert len(recalled_kw) == 1
    assert "vegetarian" in recalled_kw[0].fact.lower()


def test_web_tools_search_and_truncation(monkeypatch: Any) -> None:
    monkeypatch.setattr(
        web_tools,
        "_sync_ddgs_search",
        lambda q, m: [
            {"title": "Creatine Evidence", "url": "https://examine.com/supplements/creatine/", "snippet": "3-5g/day."}
        ][:m],
    )
    search_res = asyncio.run(web_tools.web_search("creatine dosage", max_results=3))
    assert len(search_res) == 1
    assert search_res[0]["title"] == "Creatine Evidence"

    long_text = " ".join(["hypertrophy"] * 800)
    truncated = web_tools._truncate_cleanly(long_text, max_chars=2500)
    assert len(truncated) <= 2500
    assert truncated.endswith("...")


def test_agent_tool_calling_memory_citations_ui_blocks_and_actions(tmp_path: Path) -> None:
    settings = _make_settings(tmp_path)
    store = MemoryStore(settings.memory_db_path)

    calls: list[list[dict[str, Any]]] = []

    async def fake_ollama_chat(messages: list[dict[str, Any]], tools: list[dict[str, Any]]) -> dict[str, Any]:
        calls.append(messages)
        if len(calls) == 1:
            return {
                "message": {
                    "role": "assistant",
                    "content": "",
                    "tool_calls": [
                        {
                            "function": {
                                "name": "web_search",
                                "arguments": {"query": "creatine loading vs maintenance", "max_results": 2},
                            }
                        },
                        {
                            "function": {
                                "name": "save_user_memory",
                                "arguments": {
                                    "fact": "Prefers dumbbell chest pressing due to left shoulder discomfort",
                                    "category": "injury",
                                    "importance": 5,
                                },
                            }
                        },
                    ],
                }
            }
        final_payload = {
            "reply_markdown": "With 620 kcal and 48g protein left today, add Greek Yogurt + Whey and take 5g creatine daily.",
            "citations": [{"title": "Examine Creatine", "url": "https://examine.com/supplements/creatine/"}],
            "ui_blocks": [
                {
                    "type": "macro_card",
                    "title": "Remaining Today",
                    "calories_current": 1780,
                    "calories_target": 2400,
                    "protein_g": 112,
                    "protein_target_g": 160,
                    "carbs_g": 190,
                    "carbs_target_g": 240,
                    "fats_g": 52,
                    "fats_target_g": 70,
                }
            ],
            "app_actions": [
                {
                    "action_type": "log_water",
                    "amount_ml": 500,
                },
                {
                    "action_type": "add_habit",
                    "title": "5g Creatine Monohydrate",
                },
            ],
        }
        return {"message": {"role": "assistant", "content": json.dumps(final_payload)}}

    async def fake_search(query: str, max_results: int) -> list[dict[str, str]]:
        return [{"title": "Examine Creatine", "url": "https://examine.com/supplements/creatine/", "snippet": "5g daily."}]

    async def fake_embed(_: str) -> list[float] | None:
        return None

    agent = AstraAgent(
        settings=settings,
        memory_store=store,
        ollama_chat_fn=fake_ollama_chat,
        web_search_fn=fake_search,
        embed_fn=fake_embed,
    )

    resp = asyncio.run(
        agent.run(
            ChatRequest(
                message="Should I take creatine and what should I eat for my remaining macros? My left shoulder hurts on barbell bench.",
                user_context={"calories_remaining": 620, "protein_remaining_g": 48},
            )
        )
    )

    assert len(calls) == 2
    assert store.count_memories() == 1
    assert "620 kcal" in resp.reply_markdown
    assert len(resp.citations) == 1
    assert resp.citations[0].url == "https://examine.com/supplements/creatine/"
    assert resp.ui_blocks[0]["type"] == "macro_card"
    assert [a["action_type"] for a in resp.app_actions] == ["log_water", "add_habit"]


def test_fastapi_health_rest_chat_and_websocket_streaming(tmp_path: Path) -> None:
    settings = _make_settings(tmp_path)
    store = MemoryStore(settings.memory_db_path)

    async def fake_ollama_chat(messages: list[dict[str, Any]], tools: list[dict[str, Any]]) -> dict[str, Any]:
        sys_prompt = messages[0]["content"]
        assert "LIVE_USER_CONTEXT" in sys_prompt
        assert "MEDICAL SAFETY BOUNDARIES" in sys_prompt
        payload = {
            "reply_markdown": "Your readiness is 82% after 7.6h sleep. Proceed with Upper Push today.",
            "citations": [],
            "ui_blocks": [
                {
                    "type": "workout_plan_card",
                    "routine_name": "Upper Push (Shoulder-Safe)",
                    "schedule_days": [1, 4],
                    "exercises": [{"name": "Incline Dumbbell Press", "sets": 4, "reps": "8-10", "rest_sec": 90}],
                }
            ],
            "app_actions": [
                {
                    "action_type": "create_routine",
                    "name": "Upper Push (Shoulder-Safe)",
                    "days": [1, 4],
                    "exercises": [{"name": "Incline Dumbbell Press", "sets": 4, "reps": 10, "rest_sec": 90}],
                }
            ],
        }
        return {"message": {"role": "assistant", "content": json.dumps(payload)}}

    agent = AstraAgent(settings=settings, memory_store=store, ollama_chat_fn=fake_ollama_chat)

    async def fake_health() -> tuple[bool, list[str]]:
        return True, ["qwen2.5:7b", "nomic-embed-text"]

    agent.check_ollama_health = fake_health  # type: ignore[method-assign]

    app = create_app(settings=settings, agent_override=agent)
    client = TestClient(app)

    health_resp = client.get("/health")
    assert health_resp.status_code == 200
    health_json = health_resp.json()
    assert health_json["ok"] is True
    assert health_json["status"] == "ok"
    assert health_json["ollama_reachable"] is True
    assert health_json["ollama_ok"] is True
    assert health_json["active_model"] == "qwen2.5:7b"
    assert health_json["model"] == "qwen2.5:7b"

    rest_resp = client.post(
        "/api/v1/chat",
        json={
            "message": "Plan today's workout",
            "conversation_history": [],
            "user_context": {"readiness_score": 82, "last_sleep_hours": 7.6},
        },
    )
    assert rest_resp.status_code == 200
    body = rest_resp.json()
    assert "82%" in body["reply_markdown"]
    assert body["ui_blocks"][0]["type"] == "workout_plan_card"
    assert body["app_actions"][0]["action_type"] == "create_routine"

    frames: list[dict[str, Any]] = []
    with client.websocket_connect("/ws/chat") as ws:
        ws.send_text(
            json.dumps(
                {
                    "message": "Plan today's workout",
                    "conversation_history": [],
                    "user_context": {"readiness_score": 82},
                }
            )
        )
        while True:
            msg = ws.receive_json()
            frames.append(msg)
            if msg.get("type") in {"done", "error"}:
                break

    assert any(f.get("type") == "status" for f in frames)
    assert any(f.get("type") == "token" for f in frames)
    done_frame = next(f for f in frames if f.get("type") == "done")
    assert done_frame["response"]["app_actions"][0]["action_type"] == "create_routine"


def test_agent_synthesizes_when_model_echoes_raw_tool_json(tmp_path: Path) -> None:
    settings = _make_settings(tmp_path)
    store = MemoryStore(settings.memory_db_path)
    turn_inputs: list[list[dict[str, Any]]] = []

    async def echo_then_synth_ollama(messages: list[dict[str, Any]], tools: list[dict[str, Any]]) -> dict[str, Any]:
        turn_inputs.append(messages)
        if len(turn_inputs) == 1:
            return {
                "message": {
                    "role": "assistant",
                    "content": json.dumps({"query": "protein meal", "results": []}),
                }
            }
        # Synthesis pass receives tools=[]
        assert tools == []
        return {
            "message": {
                "role": "assistant",
                "content": json.dumps(
                    {
                        "reply_markdown": "Have 200g Greek yogurt with 1 scoop whey (45g protein, 310 kcal).",
                        "citations": [],
                        "ui_blocks": [],
                        "app_actions": [],
                    }
                ),
            }
        }

    agent = AstraAgent(settings=settings, memory_store=store, ollama_chat_fn=echo_then_synth_ollama)
    resp = asyncio.run(agent.run(ChatRequest(message="Quick protein meal", user_context={"protein_remaining_g": 45})))
    assert len(turn_inputs) == 2
    assert "Greek yogurt" in resp.reply_markdown

