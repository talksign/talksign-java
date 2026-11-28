# Changelog

## 0.1.0 (2026-11-29)

- First release. Java 11+ (`java.net.http.HttpClient`, Jackson).
- Builder-style `Talksign` client; `TALKSIGN_API_KEY` / `TALKSIGN_BASE_URL`; per-call `RequestOptions`.
- Resources: `speechToSign()` (realtime, realtimeAudio, create, studio, studioAsync, gloss, video), `avatars()`
  (list, get, create, validate, delete; `idle` loop on avatars), `tokens()`, `jobs()` (create, get, list, cancel,
  waitFor), `uploads()`, `meetings()`, `voice()`, `speechToSpeech()`, `signToSpeech()`, `models()`, `balance()`, `usage()`.
- `tokens().create(...)`: short-lived `tst_…` tokens for browsers and mobile apps.
- Typed exceptions: `BadRequestException`, `AuthenticationException`, `InsufficientBalanceException`,
  `PermissionDeniedException`, `NotFoundException`, `RateLimitException`, `ApiException`, `ApiConnectionException`,
  `ApiTimeoutException`, all extending `TalksignException`.
- Retries for 408 / 429 / 5xx / network errors with exponential backoff, `Retry-After`, `X-Should-Retry`, and one
  auto-generated `Idempotency-Key` per POST reused across retries.
