Android Offline Assistant prototype

Overview
- Kotlin Android app skeleton that talks to a server-backed backend.

What I included
- Gradle project and `app` module
- `MainActivity` with permission requests
- Stubs for `AccessibilityService`, `NotificationListenerService`, and voice service
- Server client flow using OkHttp
- Python backend in `server/` with FastAPI and optional upstream model proxy

Next steps (recommended)
1. Open this folder in Android Studio 2023.3+ and let it sync Gradle.
2. Run the backend in `server/` locally or deploy it to a VM/container host.
3. Set `UPSTREAM_URL` on the backend to a model provider or Ollama endpoint.
4. Point the Android app to the backend URL and test chat from the UI.

Notes about your device
- You reported ~5 GB free storage and 8 GB RAM. That is enough for the Android client, but the model should live on the server now.

If you want, I can next add streaming responses, authentication, or an OpenAI-compatible client/server contract.
