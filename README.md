# Talksign Java SDK

Official Java client for the [Talksign API](https://talksign.co): speech and text to sign-language video
(Echo 2.0), avatars, async jobs, voice, usage, and short-lived tokens for your web and mobile apps.

Java 11+. Built on `java.net.http.HttpClient` and Jackson; no other dependencies.

## Install

Gradle (Kotlin DSL):

```kotlin
implementation("co.talksign:talksign-java:0.1.0")
```

Maven:

```xml
<dependency>
  <groupId>co.talksign</groupId>
  <artifactId>talksign-java</artifactId>
  <version>0.1.0</version>
</dependency>
```

> Not on Maven Central yet. Until then, build from source: `./gradlew publishToMavenLocal`.

## Quickstart

```java
import co.talksign.Talksign;
import co.talksign.models.*;

Talksign client = Talksign.builder().build(); // reads TALKSIGN_API_KEY

RealtimeResponse res = client.speechToSign().realtime(
        SignRequest.of("Hello! Nice to meet you.").avatar("arthur").language("asl"));

for (Clip clip : res.data.playlist) {
    System.out.println(clip.gloss + " " + clip.url);
}
System.out.println("idle loop: " + res.data.idle.url);
```

Client options:

```java
Talksign client = Talksign.builder()
        .apiKey("sk-live-...")                 // default: $TALKSIGN_API_KEY
        .baseUrl("https://api.talksign.co")    // default: $TALKSIGN_BASE_URL or https://api.talksign.co
        .timeout(Duration.ofSeconds(30))       // per attempt, default 60 s
        .maxRetries(3)                         // default 2
        .build();
```

For staging or a proxy, set `TALKSIGN_BASE_URL` (host only, without `/v1`) or call `.baseUrl(...)`.

## Minting a browser / mobile token

Your web page or mobile app must never hold the secret key. Your backend mints a short-lived `tst_…` token and
hands only that to the app. Tokens last 60 to 3600 s (default 600), can only call realtime signing
(`sign:realtime`) and read avatars (`avatars:read`), and bill to your account. Minting is free.

```java
// e.g. a Spring controller; check your own user session first
@PostMapping("/talksign-token")
public Map<String, Object> talksignToken() {
    Token token = client.tokens().create(TokenCreateParams.builder()
            .expiresIn(600)
            .allowedOrigins(List.of("https://app.example.com"))); // web apps (set it in production); omit for native apps
    return Map.of("token", token.token, "expires_at", token.expiresAt.toString());
}
```

The app then uses the token with the [JavaScript SDK](https://github.com/talksign/talksign-node) or the
[React Native SDK](https://github.com/talksign/talksign-react-native).

## Resources

| Accessor | Methods |
|---|---|
| `speechToSign()` | `realtime`, `realtimeAudio`, `create`, `studio`, `studioAsync`, `gloss`, `video` |
| `avatars()` | `list`, `get`, `create`, `validate`, `delete` (avatars carry an `idle` loop) |
| `tokens()` | `create` |
| `jobs()` | `create`, `get`, `list`, `cancel`, `waitFor` |
| `uploads()` | `create` |
| `meetings()` | `create`, `get`, `stop` |
| `voice()` | `create` (MP3 bytes), `createJson`, `voices` |
| `speechToSpeech()` | `create` |
| `signToSpeech()` | `create` (not available yet: answers 501) |
| `models()` | `list`, `warmup` |
| `balance()` | `retrieve` |
| `usage()` | `list` |

Every method has an overload taking `RequestOptions` last:

```java
client.jobs().create(JobCreateParams.of("sign_video").text(longText),
        RequestOptions.builder().idempotencyKey("order-42").timeout(Duration.ofMinutes(2)).build());

Job job = client.speechToSign().studioAsync(SignRequest.of(longText));
job = client.jobs().waitFor(job.id); // polls every 2 s, up to 30 min
```

## Errors

All exceptions are unchecked and extend `TalksignException`.

| Exception | When |
|---|---|
| `BadRequestException` | 400, 409, 413, 422 |
| `AuthenticationException` | 401 (bad, revoked or expired key / token) |
| `InsufficientBalanceException` | 402 (wallet empty, avatar slot / card problem) |
| `PermissionDeniedException` | 403 (scope, IP allow-list) |
| `NotFoundException` | 404 |
| `RateLimitException` | 429 (`retryAfter()`) |
| `ApiException` | base of the above; any other status (5xx, 501) |
| `ApiConnectionException`, `ApiTimeoutException` | no answer |

```java
try {
    client.speechToSign().realtime(SignRequest.of("Hi"));
} catch (InsufficientBalanceException e) {
    // top up
} catch (ApiException e) {
    log.warn("talksign {} {} (request {})", e.statusCode(), e.code(), e.requestId());
}
```

## Retries and idempotency

408, 429, 5xx (not 501), network errors and timeouts are retried twice by default with exponential backoff
(0.5 s, 1 s, 2 s… up to 8 s, with jitter). A `Retry-After` of up to 60 s is honoured, and the server's
`X-Should-Retry` header wins. Every POST gets an `Idempotency-Key` that stays the same across retries, so a
retried call runs and bills at most once; set your own with `RequestOptions.builder().idempotencyKey(...)`.

## Development

```bash
./gradlew build
```

Tests are offline (JUnit 5 + the JDK's built-in `HttpServer`); no real keys, no network.

## License

Apache-2.0
