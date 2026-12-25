# Mobile Architecture & Reliability Checklist
- State management: immutable UI state + explicit loading/error/empty states.
- Persistence: local cache/queue first; handle partial writes and retries safely.
- Networking: explicit timeouts, retry backoff, and graceful offline fallback.
- Security: keep credentials/tokens out of source files and logs.
