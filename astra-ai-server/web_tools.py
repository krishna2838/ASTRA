from __future__ import annotations

import asyncio
import html
import re
from typing import Any
from urllib.parse import urlparse

import httpx
import trafilatura
from duckduckgo_search import DDGS

_TAG_RE = re.compile(r"<[^>]+>")
_TITLE_RE = re.compile(r"<title[^>]*>(.*?)</title>", re.IGNORECASE | re.DOTALL)


def _sync_ddgs_search(query: str, max_results: int) -> list[dict[str, str]]:
    results: list[dict[str, str]] = []
    with DDGS() as ddgs:
        raw_iter = ddgs.text(query, max_results=max_results)
        for item in raw_iter or []:
            if not isinstance(item, dict):
                continue
            title = str(item.get("title") or "").strip()
            url = str(item.get("href") or item.get("url") or "").strip()
            snippet = str(item.get("body") or item.get("snippet") or "").strip()
            if title and url:
                results.append({"title": title, "url": url, "snippet": snippet})
    return results[:max_results]


async def _wikipedia_fallback_search(query: str, max_results: int) -> list[dict[str, str]]:
    try:
        headers = {"User-Agent": "ASTRA-AI-Coach/1.0"}
        params = {
            "action": "query",
            "list": "search",
            "format": "json",
            "utf8": "1",
            "srlimit": str(max_results),
            "srsearch": query,
        }
        async with httpx.AsyncClient(timeout=6.0, headers=headers) as client:
            resp = await client.get("https://en.wikipedia.org/w/api.php", params=params)
            if resp.status_code != 200:
                return []
            items = ((resp.json().get("query") or {}).get("search") or [])
            results: list[dict[str, str]] = []
            for item in items[:max_results]:
                title = str(item.get("title") or "").strip()
                if not title:
                    continue
                slug = title.replace(" ", "_")
                raw_snippet = str(item.get("snippet") or "")
                clean_snippet = html.unescape(_TAG_RE.sub("", raw_snippet)).strip()
                results.append(
                    {
                        "title": title,
                        "url": f"https://en.wikipedia.org/wiki/{slug}",
                        "snippet": clean_snippet,
                    }
                )
            return results
    except Exception:
        return []


def _filter_relevant_results(query: str, items: list[dict[str, str]]) -> list[dict[str, str]]:
    tokens = {t for t in re.findall(r"[a-z0-9]+", query.lower()) if len(t) >= 4}
    if not tokens:
        return items
    matched = [
        item for item in items
        if any(tok in f"{item.get('title','')} {item.get('snippet','')} {item.get('url','')}".lower() for tok in tokens)
    ]
    return matched


async def web_search(query: str, max_results: int = 4) -> list[dict[str, str]]:
    """Zero-cost DuckDuckGo text search with Wikimedia Action API JSON fallback."""
    cleaned_query = query.strip()
    if not cleaned_query:
        return []
    bounded = max(1, min(8, int(max_results)))
    try:
        ddg_results = await asyncio.to_thread(_sync_ddgs_search, cleaned_query, bounded)
        relevant = _filter_relevant_results(cleaned_query, ddg_results)
        if relevant:
            return relevant
    except Exception:
        pass
    return await _wikipedia_fallback_search(cleaned_query, bounded)


def _truncate_cleanly(text: str, max_chars: int) -> str:
    collapsed = " ".join(text.split())
    if len(collapsed) <= max_chars:
        return collapsed
    cut = collapsed[: max_chars - 3].rsplit(" ", 1)[0].strip()
    if not cut:
        cut = collapsed[: max_chars - 3].strip()
    return f"{cut}..."


def _extract_html_title(raw_html: str) -> str:
    match = _TITLE_RE.search(raw_html)
    if not match:
        return ""
    return html.unescape(" ".join(match.group(1).split())).strip()


async def read_webpage(
    url: str,
    max_chars: int = 2500,
    timeout_seconds: float = 10.0,
) -> dict[str, Any]:
    """Fetches a URL with httpx and extracts clean article text via trafilatura (~2,500 chars max)."""
    parsed = urlparse(url.strip())
    if parsed.scheme not in {"http", "https"} or not parsed.netloc:
        return {"url": url, "title": "", "content": "", "error": "Invalid HTTP/HTTPS URL."}

    headers = {
        "User-Agent": (
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) "
            "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
        )
    }
    try:
        async with httpx.AsyncClient(follow_redirects=True, timeout=timeout_seconds, headers=headers) as client:
            resp = await client.get(url)
            resp.raise_for_status()
            raw_html = resp.text
    except Exception as exc:
        return {"url": url, "title": "", "content": "", "error": str(exc)}

    title = _extract_html_title(raw_html)
    extracted = trafilatura.extract(
        raw_html,
        include_comments=False,
        include_tables=True,
        no_fallback=False,
    )
    if not extracted:
        stripped = html.unescape(_TAG_RE.sub(" ", raw_html))
        extracted = stripped

    safe_content = _truncate_cleanly(extracted or "", max_chars=max(200, min(5000, int(max_chars))))
    return {
        "url": str(url),
        "title": title or parsed.netloc,
        "content": safe_content,
    }
