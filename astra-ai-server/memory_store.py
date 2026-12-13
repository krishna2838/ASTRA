from __future__ import annotations

import json
import math
import re
import sqlite3
from dataclasses import dataclass
from datetime import datetime, timezone
from pathlib import Path
from typing import Awaitable, Callable

import httpx

EmbedCallable = Callable[[str], Awaitable[list[float] | None]]

_TOKEN_RE = re.compile(r"[a-z0-9]+")


def _cosine_similarity(a: list[float], b: list[float]) -> float:
    if not a or not b or len(a) != len(b):
        return 0.0
    dot = sum(x * y for x, y in zip(a, b))
    norm_a = math.sqrt(sum(x * x for x in a))
    norm_b = math.sqrt(sum(y * y for y in b))
    if norm_a == 0.0 or norm_b == 0.0:
        return 0.0
    return dot / (norm_a * norm_b)


def _keyword_similarity(query: str, text: str) -> float:
    q_tokens = set(_TOKEN_RE.findall(query.lower()))
    t_tokens = set(_TOKEN_RE.findall(text.lower()))
    if not q_tokens or not t_tokens:
        return 0.0
    intersection = len(q_tokens & t_tokens)
    if intersection == 0:
        return 0.0
    jaccard = intersection / len(q_tokens | t_tokens)
    recall = intersection / len(q_tokens)
    return 0.65 * recall + 0.35 * jaccard


@dataclass(frozen=True)
class MemoryRecord:
    id: int
    user_id: str
    category: str
    fact: str
    importance: int
    score: float
    created_at: str
    updated_at: str


class OllamaEmbedder:
    """Async Ollama embedding helper with safe fallback if model or daemon is unavailable."""

    def __init__(self, base_url: str, model: str, timeout_seconds: float = 8.0) -> None:
        self.base_url = base_url.rstrip("/")
        self.model = model
        self.timeout_seconds = timeout_seconds

    async def embed(self, text: str) -> list[float] | None:
        cleaned = text.strip()
        if not cleaned:
            return None
        try:
            async with httpx.AsyncClient(timeout=self.timeout_seconds) as client:
                resp = await client.post(
                    f"{self.base_url}/api/embed",
                    json={"model": self.model, "input": cleaned},
                )
                if resp.status_code == 200:
                    data = resp.json()
                    embeddings = data.get("embeddings")
                    if isinstance(embeddings, list) and embeddings and isinstance(embeddings[0], list):
                        return [float(x) for x in embeddings[0]]
                # Legacy Ollama endpoint fallback
                legacy = await client.post(
                    f"{self.base_url}/api/embeddings",
                    json={"model": self.model, "prompt": cleaned},
                )
                if legacy.status_code == 200:
                    vec = legacy.json().get("embedding")
                    if isinstance(vec, list) and vec:
                        return [float(x) for x in vec]
        except Exception:
            return None
        return None


class MemoryStore:
    """Persistent SQLite episodic memory with embedding cosine search and keyword fallback."""

    def __init__(self, db_path: str | Path) -> None:
        self.db_path = Path(db_path)
        self.db_path.parent.mkdir(parents=True, exist_ok=True)
        self._init_schema()

    def _connect(self) -> sqlite3.Connection:
        conn = sqlite3.connect(self.db_path, timeout=10.0)
        conn.row_factory = sqlite3.Row
        return conn

    def _init_schema(self) -> None:
        with self._connect() as conn:
            conn.execute(
                """
                CREATE TABLE IF NOT EXISTS memories (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id TEXT NOT NULL DEFAULT 'default',
                    category TEXT NOT NULL DEFAULT 'preference',
                    fact TEXT NOT NULL,
                    embedding_json TEXT,
                    importance INTEGER NOT NULL DEFAULT 3,
                    created_at TEXT NOT NULL,
                    updated_at TEXT NOT NULL,
                    UNIQUE(user_id, fact)
                )
                """
            )
            conn.commit()

    def count_memories(self, user_id: str | None = None) -> int:
        with self._connect() as conn:
            if user_id is None:
                row = conn.execute("SELECT COUNT(*) AS cnt FROM memories").fetchone()
            else:
                row = conn.execute(
                    "SELECT COUNT(*) AS cnt FROM memories WHERE user_id = ?",
                    (user_id,),
                ).fetchone()
            return int(row["cnt"]) if row else 0

    async def save_memory(
        self,
        fact: str,
        category: str = "preference",
        importance: int = 3,
        user_id: str = "default",
        embed_fn: EmbedCallable | None = None,
    ) -> MemoryRecord:
        cleaned_fact = " ".join(fact.strip().split())
        if not cleaned_fact:
            raise ValueError("Memory fact cannot be empty.")
        safe_category = category.strip().lower() or "preference"
        clamped_importance = max(1, min(5, int(importance)))
        now_iso = datetime.now(timezone.utc).isoformat()

        embedding = await embed_fn(cleaned_fact) if embed_fn is not None else None
        embedding_json = json.dumps(embedding) if embedding else None

        with self._connect() as conn:
            existing = conn.execute(
                "SELECT id, created_at FROM memories WHERE user_id = ? AND LOWER(fact) = LOWER(?)",
                (user_id, cleaned_fact),
            ).fetchone()
            if existing is not None:
                mem_id = int(existing["id"])
                created_at = str(existing["created_at"])
                conn.execute(
                    """
                    UPDATE memories
                    SET category = ?, fact = ?, embedding_json = COALESCE(?, embedding_json),
                        importance = ?, updated_at = ?
                    WHERE id = ?
                    """,
                    (safe_category, cleaned_fact, embedding_json, clamped_importance, now_iso, mem_id),
                )
            else:
                cursor = conn.execute(
                    """
                    INSERT INTO memories (user_id, category, fact, embedding_json, importance, created_at, updated_at)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                    """,
                    (user_id, safe_category, cleaned_fact, embedding_json, clamped_importance, now_iso, now_iso),
                )
                mem_id = int(cursor.lastrowid)
                created_at = now_iso
            conn.commit()

        return MemoryRecord(
            id=mem_id,
            user_id=user_id,
            category=safe_category,
            fact=cleaned_fact,
            importance=clamped_importance,
            score=1.0,
            created_at=created_at,
            updated_at=now_iso,
        )

    async def retrieve_memories(
        self,
        query: str,
        limit: int = 6,
        user_id: str = "default",
        embed_fn: EmbedCallable | None = None,
        min_score: float = 0.05,
    ) -> list[MemoryRecord]:
        with self._connect() as conn:
            rows = conn.execute(
                """
                SELECT id, user_id, category, fact, embedding_json, importance, created_at, updated_at
                FROM memories
                WHERE user_id = ?
                ORDER BY updated_at DESC
                LIMIT 200
                """,
                (user_id,),
            ).fetchall()

        if not rows:
            return []

        query_vec = await embed_fn(query) if (embed_fn is not None and query.strip()) else None
        scored: list[MemoryRecord] = []

        for row in rows:
            fact_text = str(row["fact"])
            category_text = str(row["category"])
            importance = int(row["importance"])
            stored_vec: list[float] | None = None
            raw_emb = row["embedding_json"]
            if raw_emb:
                try:
                    parsed = json.loads(raw_emb)
                    if isinstance(parsed, list):
                        stored_vec = [float(x) for x in parsed]
                except Exception:
                    stored_vec = None

            if query_vec and stored_vec and len(query_vec) == len(stored_vec):
                sim = _cosine_similarity(query_vec, stored_vec)
            else:
                sim = _keyword_similarity(query, f"{category_text} {fact_text}")

            # Slight importance tie-break boost while preserving zero matches below min_score
            effective_score = sim + (0.04 * (importance - 1) if sim > 0.0 else 0.0)
            if not query.strip():
                effective_score = 0.2 + 0.1 * importance

            if effective_score >= min_score or len(rows) <= limit:
                scored.append(
                    MemoryRecord(
                        id=int(row["id"]),
                        user_id=str(row["user_id"]),
                        category=category_text,
                        fact=fact_text,
                        importance=importance,
                        score=round(effective_score, 4),
                        created_at=str(row["created_at"]),
                        updated_at=str(row["updated_at"]),
                    )
                )

        scored.sort(key=lambda r: (r.score, r.importance, r.updated_at), reverse=True)
        return scored[:limit]

    def list_memories(self, limit: int = 50, user_id: str = "default") -> list[MemoryRecord]:
        with self._connect() as conn:
            rows = conn.execute(
                """
                SELECT id, user_id, category, fact, importance, created_at, updated_at
                FROM memories
                WHERE user_id = ?
                ORDER BY updated_at DESC
                LIMIT ?
                """,
                (user_id, limit),
            ).fetchall()
        return [
            MemoryRecord(
                id=int(r["id"]),
                user_id=str(r["user_id"]),
                category=str(r["category"]),
                fact=str(r["fact"]),
                importance=int(r["importance"]),
                score=1.0,
                created_at=str(r["created_at"]),
                updated_at=str(r["updated_at"]),
            )
            for r in rows
        ]

    def delete_memory(self, memory_id: int) -> bool:
        with self._connect() as conn:
            cur = conn.execute("DELETE FROM memories WHERE id = ?", (memory_id,))
            conn.commit()
            return cur.rowcount > 0
