import os
import time
from typing import Optional

import httpx
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field


class ChatRequest(BaseModel):
    message: str = Field(min_length=1)
    stream: bool = False
    session_id: Optional[str] = None


class ChatResponse(BaseModel):
    reply: str
    model: Optional[str] = None
    latency_ms: int
    backend: str


app = FastAPI(title="Assistant Backend", version="0.1.0")


@app.get("/health")
def health() -> dict:
    return {"ok": True}


@app.post("/v1/chat", response_model=ChatResponse)
async def chat(request: ChatRequest) -> ChatResponse:
    started = time.perf_counter()
    upstream = os.getenv("UPSTREAM_URL", "").strip()
    model = os.getenv("MODEL_NAME", "server-backend")

    if upstream:
        payload = {
            "model": model,
            "messages": [
                {"role": "system", "content": os.getenv("SYSTEM_PROMPT", "You are a helpful Android assistant.")},
                {"role": "user", "content": request.message},
            ],
            "stream": False,
        }

        async with httpx.AsyncClient(timeout=120.0) as client:
            try:
                response = await client.post(upstream.rstrip("/") + "/v1/chat/completions", json=payload)
                response.raise_for_status()
            except httpx.HTTPError as exc:
                raise HTTPException(status_code=502, detail=f"Upstream error: {exc}") from exc

        data = response.json()
        reply = data["choices"][0]["message"]["content"]
        latency_ms = int((time.perf_counter() - started) * 1000)
        return ChatResponse(reply=reply, model=model, latency_ms=latency_ms, backend="upstream")

    reply = (
        "Backend is running, but UPSTREAM_URL is not set. "
        "Configure an OpenAI-compatible provider, Ollama, or a local model server. "
        f"You said: {request.message}"
    )
    latency_ms = int((time.perf_counter() - started) * 1000)
    return ChatResponse(reply=reply, model=model, latency_ms=latency_ms, backend="stub")
