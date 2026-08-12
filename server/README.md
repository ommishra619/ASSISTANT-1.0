# Assistant Backend

This server exposes a simple `/v1/chat` endpoint for the Android app.

## Run locally

```bash
cd server
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
set UPSTREAM_URL=http://localhost:11434
set MODEL_NAME=llama3.2:3b
uvicorn main:app --host 0.0.0.0 --port 8000
```

If you do not set `UPSTREAM_URL`, the server returns a stub response so the app still works for UI testing.

## Deploy to cloud

- Container: build `server/Dockerfile` and run it on a VM or container service.
- Model provider: point `UPSTREAM_URL` at an OpenAI-compatible API or Ollama instance.
- Android client: set the app's server URL to `https://your-domain.example.com`.
