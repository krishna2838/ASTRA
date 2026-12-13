from __future__ import annotations

from typing import Any, Literal
from urllib.parse import urlparse

from pydantic import BaseModel, Field

ALLOWED_UI_BLOCK_TYPES = {
    "macro_card",
    "workout_plan_card",
    "trend_chart_card",
    "exercise_demo_card",
}

ALLOWED_APP_ACTION_TYPES = {
    "create_routine",
    "log_food_entry",
    "log_water",
    "add_planner_task",
    "add_habit",
    "update_macro_targets",
}


class ChatMessage(BaseModel):
    role: str = "user"
    content: str = ""


class Citation(BaseModel):
    title: str
    url: str

    @property
    def domain(self) -> str:
        parsed = urlparse(self.url)
        return parsed.netloc.removeprefix("www.") or self.url


class ChatRequest(BaseModel):
    message: str = Field(..., min_length=1)
    conversation_history: list[ChatMessage] = Field(default_factory=list)
    user_context: dict[str, Any] = Field(default_factory=dict)
    user_id: str = "default"


class AstraAiResponse(BaseModel):
    reply_markdown: str
    citations: list[Citation] = Field(default_factory=list)
    ui_blocks: list[dict[str, Any]] = Field(default_factory=list)
    app_actions: list[dict[str, Any]] = Field(default_factory=list)


class HealthResponse(BaseModel):
    ok: bool = True
    status: str
    ollama_reachable: bool
    ollama_ok: bool
    active_model: str
    model: str
    embed_model: str
    available_models: list[str] = Field(default_factory=list)
    memory_count: int = 0
