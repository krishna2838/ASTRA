from __future__ import annotations

import json
import re
from typing import Any, Awaitable, Callable

import httpx

from config import Settings
from memory_store import MemoryRecord, MemoryStore, OllamaEmbedder
from models import (
    ALLOWED_APP_ACTION_TYPES,
    ALLOWED_UI_BLOCK_TYPES,
    AstraAiResponse,
    ChatRequest,
    Citation,
)
from web_tools import read_webpage, web_search

StatusCallback = Callable[[str], Awaitable[None]]
TokenCallback = Callable[[str], Awaitable[None]]

OLLAMA_TOOLS: list[dict[str, Any]] = [
    {
        "type": "function",
        "function": {
            "name": "web_search",
            "description": "Search the live internet for up-to-date exercise science, sports nutrition, supplementation, or recovery studies.",
            "parameters": {
                "type": "object",
                "properties": {
                    "query": {"type": "string", "description": "Search query string."},
                    "max_results": {"type": "integer", "description": "Maximum search results (1-6)."},
                },
                "required": ["query"],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "read_webpage",
            "description": "Read clean article text (~2,500 chars) from a search result URL before citing specifics.",
            "parameters": {
                "type": "object",
                "properties": {
                    "url": {"type": "string", "description": "Full HTTP/HTTPS article URL."},
                },
                "required": ["url"],
            },
        },
    },
    {
        "type": "function",
        "function": {
            "name": "save_user_memory",
            "description": "Persist a durable user preference, injury, dietary restriction, equipment setup, or goal across conversations.",
            "parameters": {
                "type": "object",
                "properties": {
                    "fact": {"type": "string", "description": "Clear atomic fact to remember about the user."},
                    "category": {
                        "type": "string",
                        "enum": ["preference", "injury", "diet", "goal", "equipment"],
                        "description": "Fact category.",
                    },
                    "importance": {
                        "type": "integer",
                        "description": "Importance rating from 1 (minor) to 5 (critical safety/medical constraint).",
                    },
                },
                "required": ["fact"],
            },
        },
    },
]

_JSON_FENCE_RE = re.compile(r"```(?:json)?\s*(\{.*?\})\s*```", re.DOTALL | re.IGNORECASE)

_MEDICAL_SAFETY_SYSTEM_RULES = """MEDICAL SAFETY BOUNDARIES:
- You are an evidence-based performance, nutrition, and recovery coach—NOT a licensed physician.
- Never diagnose medical conditions or replace emergency/clinical care.
- If the user describes red-flag symptoms—including chest pain or pressure, shortness of breath at rest, fainting/dizziness, radiating arm/jaw pain, acute joint/tendon tears or popping with instability, numbness/tingling, or severe persistent pain—STOP normal training recommendations immediately, flag those red-flag symptoms clearly, and advise evaluation by a qualified healthcare professional or urgent care."""

_OUTPUT_SCHEMA_INSTRUCTIONS = """RESPONSE FORMAT (STRICT JSON ONLY — NO EXTRA PROSE OUTSIDE JSON):
Return a single JSON object matching this exact schema:
{
  "reply_markdown": "Concise, personalized coaching answer referencing exact numbers from user_context and recalled memories.",
  "citations": [{"title": "Source title", "url": "https://..."}],
  "ui_blocks": [
    {
      "type": "macro_card | workout_plan_card | trend_chart_card | exercise_demo_card",
      "...": "fields appropriate to block type"
    }
  ],
  "app_actions": [
    {
      "action_type": "create_routine | log_food_entry | log_water | add_planner_task | add_habit | update_macro_targets",
      "...": "fields for one-tap Room execution"
    }
  ]
}
Supported ui_blocks schemas:
- macro_card: {"type":"macro_card","title":str,"calories_current":int,"calories_target":int,"protein_g":int,"protein_target_g":int,"carbs_g":int,"carbs_target_g":int,"fats_g":int,"fats_target_g":int}
- workout_plan_card: {"type":"workout_plan_card","routine_name":str,"schedule_days":list[int],"exercises":[{"name":str,"sets":int,"reps":str,"rest_sec":int}]}
- trend_chart_card: {"type":"trend_chart_card","title":str,"subtitle":str,"metric_value":str,"points":[{"label":str,"value":float}]}
- exercise_demo_card: {"type":"exercise_demo_card","exercise_name":str,"cue":str}
Supported app_actions schemas (emit ONLY when clearly helpful or requested by the user):
- create_routine: {"action_type":"create_routine","name":str,"days":list[int],"exercises":[{"name":str,"sets":int,"reps":int,"rest_sec":int}]}
- log_food_entry: {"action_type":"log_food_entry","name":str,"calories":int,"protein":float,"carbs":float,"fats":float,"meal_type":"BREAKFAST|LUNCH|DINNER|SNACK"}
- log_water: {"action_type":"log_water","amount_ml":int}
- add_planner_task: {"action_type":"add_planner_task","title":str,"due_date":"YYYY-MM-DD","priority":"LOW|MEDIUM|HIGH"}
- add_habit: {"action_type":"add_habit","title":str}
- update_macro_targets: {"action_type":"update_macro_targets","calories":int,"protein":int,"carbs":int,"fats":int}"""


def build_system_prompt(user_context: dict[str, Any], memories: list[MemoryRecord]) -> str:
    compact_context = json.dumps(user_context or {}, ensure_ascii=False, separators=(",", ":"))
    if memories:
        mem_lines = "\n".join(f"- [{m.category} | p{m.importance}] {m.fact}" for m in memories)
    else:
        mem_lines = "- (None stored yet)"

    return (
        "You are ASTRA AI, a deeply personalized strength coach, sports nutritionist, and recovery analyst.\n"
        "CORE PERSONALIZATION RULES:\n"
        "1. Always read LIVE_USER_CONTEXT and RECALLED_MEMORIES before answering.\n"
        "2. Reference the athlete's actual numbers (calories remaining, protein deficit, sleep duration, readiness, PRs, workout volume, pending tasks/habits). Never give generic boilerplate advice.\n"
        "3. When LIVE_USER_CONTEXT already has everything needed (meals for remaining macros, workout programming, sleep/readiness review), answer directly WITHOUT calling web_search.\n"
        "4. Use web_search / read_webpage ONLY when external science, supplement dosing, or literature lookup improves accuracy, and cite every URL used.\n"
        "5. Use save_user_memory whenever the user mentions a lasting injury, preference, allergy, schedule constraint, or long-term goal.\n"
        "6. NEVER return raw tool output JSON (like {\"query\": ..., \"results\": ...}) as your reply.\n\n"
        f"{_MEDICAL_SAFETY_SYSTEM_RULES}\n\n"
        f"RECALLED_MEMORIES:\n{mem_lines}\n\n"
        f"LIVE_USER_CONTEXT:\n{compact_context}\n\n"
        f"{_OUTPUT_SCHEMA_INSTRUCTIONS}"
    )


def _extract_json_object(raw: str) -> dict[str, Any] | None:
    trimmed = raw.strip()
    if not trimmed:
        return None
    fenced = _JSON_FENCE_RE.search(trimmed)
    candidate = fenced.group(1) if fenced else trimmed
    try:
        loaded = json.loads(candidate)
        if isinstance(loaded, dict):
            return loaded
    except Exception:
        pass
    first = trimmed.find("{")
    last = trimmed.rfind("}")
    if first != -1 and last > first:
        try:
            loaded = json.loads(trimmed[first : last + 1])
            if isinstance(loaded, dict):
                return loaded
        except Exception:
            return None
    return None


def _looks_like_tool_echo(parsed: dict[str, Any] | None) -> bool:
    if not parsed:
        return False
    if "reply_markdown" in parsed or "reply" in parsed:
        return False
    tool_echo_keys = {"query", "results", "url", "saved", "content"}
    return any(k in parsed for k in tool_echo_keys)


def normalize_astra_response(
    raw_content: str,
    collected_citations: list[Citation] | None = None,
) -> AstraAiResponse:
    parsed = _extract_json_object(raw_content)
    citations_map: dict[str, Citation] = {}

    if parsed is not None and not _looks_like_tool_echo(parsed):
        reply = str(parsed.get("reply_markdown") or parsed.get("reply") or "").strip()
        if not reply:
            reply = "I analyzed your ASTRA logs."

        raw_citations = parsed.get("citations") or []
        if isinstance(raw_citations, list):
            for c in raw_citations:
                if isinstance(c, dict) and str(c.get("url") or "").strip():
                    url = str(c["url"]).strip()
                    title = str(c.get("title") or url).strip()
                    citations_map[url] = Citation(title=title, url=url)

        ui_blocks: list[dict[str, Any]] = []
        raw_blocks = parsed.get("ui_blocks") or []
        if isinstance(raw_blocks, list):
            for block in raw_blocks:
                if isinstance(block, dict):
                    block_type = str(block.get("type") or "").strip()
                    if block_type in ALLOWED_UI_BLOCK_TYPES:
                        ui_blocks.append(block)

        app_actions: list[dict[str, Any]] = []
        raw_actions = parsed.get("app_actions") or []
        if isinstance(raw_actions, list):
            for action in raw_actions:
                if isinstance(action, dict):
                    action_type = str(action.get("action_type") or action.get("type") or "").strip()
                    if action_type in ALLOWED_APP_ACTION_TYPES:
                        normalized = dict(action)
                        normalized["action_type"] = action_type
                        app_actions.append(normalized)
    elif parsed is not None and _looks_like_tool_echo(parsed):
        reply = "I analyzed your ASTRA logs and live search context."
        ui_blocks = []
        app_actions = []
    else:
        reply = raw_content.strip() or "I analyzed your ASTRA logs."
        ui_blocks = []
        app_actions = []

    for cit in collected_citations or []:
        if cit.url not in citations_map:
            citations_map[cit.url] = cit

    return AstraAiResponse(
        reply_markdown=reply,
        citations=list(citations_map.values()),
        ui_blocks=ui_blocks,
        app_actions=app_actions,
    )


async def _default_status(_: str) -> None:
    return None


async def _default_token(_: str) -> None:
    return None


class AstraAgent:
    """Orchestrates Ollama /api/chat tool-calling, web tools, episodic memory, and structured responses."""

    MAX_TOOL_ROUNDS = 4

    def __init__(
        self,
        settings: Settings,
        memory_store: MemoryStore | None = None,
        ollama_chat_fn: Callable[[list[dict[str, Any]], list[dict[str, Any]]], Awaitable[dict[str, Any]]] | None = None,
        web_search_fn: Callable[[str, int], Awaitable[list[dict[str, str]]]] | None = None,
        read_webpage_fn: Callable[[str], Awaitable[dict[str, Any]]] | None = None,
        embed_fn: Callable[[str], Awaitable[list[float] | None]] | None = None,
    ) -> None:
        self.settings = settings
        self.memory_store = memory_store or MemoryStore(settings.memory_db_path)
        self._embedder = OllamaEmbedder(
            base_url=settings.ollama_base_url,
            model=settings.embed_model,
        )
        self._embed_fn = embed_fn or self._embedder.embed
        self._web_search_fn = web_search_fn or web_search
        self._read_webpage_fn = read_webpage_fn or (
            lambda url: read_webpage(url, timeout_seconds=settings.web_timeout_seconds)
        )
        self._ollama_chat_fn = ollama_chat_fn or self._call_ollama_chat

    async def _call_ollama_chat(
        self,
        messages: list[dict[str, Any]],
        tools: list[dict[str, Any]],
    ) -> dict[str, Any]:
        payload: dict[str, Any] = {
            "model": self.settings.chat_model,
            "messages": messages,
            "stream": False,
        }
        if tools:
            payload["tools"] = tools
        else:
            payload["format"] = "json"

        base = self.settings.ollama_base_url.rstrip("/")
        candidates = [base]
        if "://localhost" in base:
            candidates.append(base.replace("://localhost", "://127.0.0.1"))

        last_exc: Exception | None = None
        async with httpx.AsyncClient(timeout=self.settings.ollama_timeout_seconds) as client:
            for candidate in candidates:
                try:
                    resp = await client.post(f"{candidate}/api/chat", json=payload)
                    resp.raise_for_status()
                    return resp.json()
                except Exception as exc:
                    last_exc = exc
                    continue
        if last_exc is not None:
            raise last_exc
        raise RuntimeError("Ollama chat endpoint failed.")

    async def check_ollama_health(self) -> tuple[bool, list[str]]:
        base = self.settings.ollama_base_url.rstrip("/")
        candidates = [base]
        if "://localhost" in base:
            candidates.append(base.replace("://localhost", "://127.0.0.1"))
        async with httpx.AsyncClient(timeout=4.0) as client:
            for candidate in candidates:
                try:
                    resp = await client.get(f"{candidate}/api/tags")
                    if resp.status_code != 200:
                        continue
                    data = resp.json()
                    models = [
                        str(m.get("name"))
                        for m in (data.get("models") or [])
                        if isinstance(m, dict) and m.get("name")
                    ]
                    return True, models
                except Exception:
                    continue
        return False, []

    async def _execute_tool(
        self,
        name: str,
        arguments: dict[str, Any],
        user_id: str,
        collected_citations: list[Citation],
        on_status: StatusCallback,
    ) -> dict[str, Any]:
        if name == "web_search":
            query = str(arguments.get("query") or "").strip()
            max_results = int(arguments.get("max_results") or 4)
            await on_status(f"Searching web: {query}")
            results = await self._web_search_fn(query, max_results)
            for item in results:
                url = str(item.get("url") or "").strip()
                title = str(item.get("title") or url).strip()
                if url:
                    collected_citations.append(Citation(title=title, url=url))
            return {"query": query, "results": results}

        if name == "read_webpage":
            url = str(arguments.get("url") or "").strip()
            await on_status("Reading source article...")
            article = await self._read_webpage_fn(url)
            if url and not article.get("error"):
                collected_citations.append(
                    Citation(title=str(article.get("title") or url), url=url)
                )
            return article

        if name == "save_user_memory":
            fact = str(arguments.get("fact") or "").strip()
            category = str(arguments.get("category") or "preference").strip()
            importance = int(arguments.get("importance") or 3)
            if not fact:
                return {"saved": False, "error": "Empty memory fact."}
            await on_status("Saving long-term memory...")
            rec = await self.memory_store.save_memory(
                fact=fact,
                category=category,
                importance=importance,
                user_id=user_id,
                embed_fn=self._embed_fn,
            )
            return {"saved": True, "id": rec.id, "fact": rec.fact, "category": rec.category}

        return {"error": f"Unknown tool: {name}"}

    async def run(
        self,
        request: ChatRequest,
        on_status: StatusCallback | None = None,
        on_token: TokenCallback | None = None,
    ) -> AstraAiResponse:
        status_cb = on_status or _default_status
        token_cb = on_token or _default_token

        await status_cb("Checking your Room logs & memories...")
        recalled = await self.memory_store.retrieve_memories(
            query=request.message,
            limit=6,
            user_id=request.user_id,
            embed_fn=self._embed_fn,
        )

        system_prompt = build_system_prompt(request.user_context, recalled)
        messages: list[dict[str, Any]] = [{"role": "system", "content": system_prompt}]
        for msg in request.conversation_history[-12:]:
            safe_role = msg.role if msg.role in {"user", "assistant", "system"} else "user"
            messages.append({"role": safe_role, "content": msg.content})
        messages.append({"role": "user", "content": request.message})

        collected_citations: list[Citation] = []
        final_raw_content = ""

        await status_cb("Analyzing your workouts & nutrition...")
        for _ in range(self.MAX_TOOL_ROUNDS + 1):
            ollama_resp = await self._ollama_chat_fn(messages, OLLAMA_TOOLS)
            assistant_msg = ollama_resp.get("message") or {}
            tool_calls = assistant_msg.get("tool_calls") or []
            assistant_content = str(assistant_msg.get("content") or "")

            messages.append(
                {
                    "role": "assistant",
                    "content": assistant_content,
                    **({"tool_calls": tool_calls} if tool_calls else {}),
                }
            )

            if not tool_calls:
                final_raw_content = assistant_content
                break

            for call in tool_calls:
                fn = call.get("function") or {}
                tool_name = str(fn.get("name") or "").strip()
                raw_args = fn.get("arguments") or {}
                if isinstance(raw_args, str):
                    try:
                        args_dict = json.loads(raw_args)
                    except Exception:
                        args_dict = {}
                elif isinstance(raw_args, dict):
                    args_dict = raw_args
                else:
                    args_dict = {}

                tool_result = await self._execute_tool(
                    name=tool_name,
                    arguments=args_dict,
                    user_id=request.user_id,
                    collected_citations=collected_citations,
                    on_status=status_cb,
                )
                messages.append(
                    {
                        "role": "tool",
                        "name": tool_name,
                        "content": json.dumps(tool_result, ensure_ascii=False),
                    }
                )
        else:
            final_raw_content = str((messages[-1].get("content") if messages else "") or "")

        extracted = _extract_json_object(final_raw_content)
        needs_json_synthesis = (
            not final_raw_content.strip()
            or _looks_like_tool_echo(extracted)
            or (extracted is not None and not str(extracted.get("reply_markdown") or extracted.get("reply") or "").strip())
        )
        if needs_json_synthesis:
            await status_cb("Formatting structured coaching response...")
            synth_messages = messages + [
                {
                    "role": "user",
                    "content": (
                        "Synthesize your final coaching answer strictly as a single JSON object matching the AstraAiResponse schema "
                        "(keys: reply_markdown, citations, ui_blocks, app_actions). "
                        "Populate ui_blocks (macro_card, workout_plan_card, trend_chart_card, or exercise_demo_card) and "
                        "app_actions (log_food_entry, create_routine, log_water, add_planner_task, add_habit, update_macro_targets) "
                        "when useful. Never echo raw tool search queries."
                    ),
                }
            ]
            synth_resp = await self._ollama_chat_fn(synth_messages, [])
            synth_content = str((synth_resp.get("message") or {}).get("content") or "").strip()
            if synth_content:
                final_raw_content = synth_content

        structured = normalize_astra_response(final_raw_content, collected_citations)

        # Emit incremental token chunks for WS clients
        reply_text = structured.reply_markdown
        chunk_size = 24
        for idx in range(0, len(reply_text), chunk_size):
            await token_cb(reply_text[idx : idx + chunk_size])

        return structured
