from __future__ import annotations

import json
from typing import Any

from fastapi import FastAPI, HTTPException, WebSocket, WebSocketDisconnect
from fastapi.middleware.cors import CORSMiddleware
from pydantic import ValidationError

from agent import AstraAgent
from config import Settings, get_settings
from memory_store import MemoryStore
from models import AstraAiResponse, ChatRequest, HealthResponse


def create_app(
    settings: Settings | None = None,
    agent_override: AstraAgent | None = None,
) -> FastAPI:
    resolved_settings = settings or get_settings()
    memory_store = MemoryStore(resolved_settings.memory_db_path)
    agent = agent_override or AstraAgent(settings=resolved_settings, memory_store=memory_store)

    app = FastAPI(title="ASTRA AI Brain Server", version="1.0.0")
    app.add_middleware(
        CORSMiddleware,
        allow_origins=["*"],
        allow_credentials=False,
        allow_methods=["*"],
        allow_headers=["*"],
    )
    app.state.settings = resolved_settings
    app.state.memory_store = agent.memory_store
    app.state.agent = agent

    @app.get("/health", response_model=HealthResponse)
    async def health() -> HealthResponse:
        reachable, available_models = await app.state.agent.check_ollama_health()
        active_model = resolved_settings.chat_model
        return HealthResponse(
            ok=True,
            status="ok" if reachable else "degraded",
            ollama_reachable=reachable,
            ollama_ok=reachable,
            active_model=active_model,
            model=active_model,
            embed_model=resolved_settings.embed_model,
            available_models=available_models,
            memory_count=app.state.agent.memory_store.count_memories(),
        )

    @app.post("/api/v1/chat", response_model=AstraAiResponse)
    async def chat(request: ChatRequest) -> AstraAiResponse:
        try:
            return await app.state.agent.run(request)
        except Exception as exc:
            raise HTTPException(status_code=502, detail=f"ASTRA AI backend error: {exc}") from exc

    @app.websocket("/ws/chat")
    async def ws_chat(websocket: WebSocket) -> None:
        await websocket.accept()
        try:
            raw_text = await websocket.receive_text()
            payload_dict: dict[str, Any] = json.loads(raw_text)
            request = ChatRequest.model_validate(payload_dict)

            async def send_status(status_msg: str) -> None:
                await websocket.send_json({"type": "status", "message": status_msg})

            async def send_token(delta: str) -> None:
                await websocket.send_json({"type": "token", "delta": delta})

            response = await app.state.agent.run(
                request,
                on_status=send_status,
                on_token=send_token,
            )
            await websocket.send_json(
                {
                    "type": "done",
                    "response": response.model_dump(),
                }
            )
        except WebSocketDisconnect:
            return
        except (json.JSONDecodeError, ValidationError) as exc:
            await websocket.send_json({"type": "error", "detail": str(exc)})
        except Exception as exc:
            await websocket.send_json({"type": "error", "detail": f"ASTRA AI backend error: {exc}"})
        finally:
            try:
                await websocket.close()
            except Exception:
                pass

    return app


app = create_app()
