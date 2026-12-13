from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path

from dotenv import load_dotenv

SERVER_ROOT = Path(__file__).resolve().parent
load_dotenv(SERVER_ROOT / ".env")


@dataclass(frozen=True)
class Settings:
    ollama_base_url: str
    chat_model: str
    embed_model: str
    memory_db_path: Path
    ollama_timeout_seconds: float
    web_timeout_seconds: float


def get_settings() -> Settings:
    default_db = str(SERVER_ROOT / "astra_memory.db")
    raw_db = os.getenv("MEMORY_DB_PATH", default_db).strip() or default_db
    return Settings(
        ollama_base_url=os.getenv("OLLAMA_BASE_URL", "http://127.0.0.1:11434").rstrip("/"),
        chat_model=os.getenv("CHAT_MODEL", "qwen2.5:7b").strip() or "qwen2.5:7b",
        embed_model=os.getenv("EMBED_MODEL", "nomic-embed-text").strip() or "nomic-embed-text",
        memory_db_path=Path(raw_db),
        ollama_timeout_seconds=float(os.getenv("OLLAMA_TIMEOUT_SECONDS", "60")),
        web_timeout_seconds=float(os.getenv("WEB_TIMEOUT_SECONDS", "10")),
    )
