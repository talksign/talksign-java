package co.talksign;

import co.talksign.errors.ApiConnectionException;
import co.talksign.errors.ApiException;
import co.talksign.errors.ApiTimeoutException;
import co.talksign.errors.AuthenticationException;
import co.talksign.errors.BadRequestException;
import co.talksign.errors.InsufficientBalanceException;
import co.talksign.errors.NotFoundException;
import co.talksign.errors.PermissionDeniedException;
import co.talksign.errors.RateLimitException;
import co.talksign.errors.TalksignException;
import co.talksign.models.FilePart;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JavaType;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/** HTTP layer: auth, headers, JSON, retries with backoff, Idempotency-Key, typed errors. */
final class Transport {
    private static final Duration MAX_RETRY_AFTER = Duration.ofSeconds(60);

    final String baseUrl;
    private final String apiKey;
    private final Duration timeout;
    private final int maxRetries;
    private final HttpClient http;
    private final String talksignVersion;
    private final Map<String, String> headers;
    private final Talksign.Sleeper sleeper;

    Transport(Talksign.Builder b) {
        this.baseUrl = b.baseUrl;
        this.apiKey = b.apiKey;
        this.timeout = b.timeout;
        this.maxRetries = b.maxRetries;
        this.http = b.httpClient != null ? b.httpClient
                : HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).followRedirects(HttpClient.Redirect.NORMAL).build();
        this.talksignVersion = b.talksignVersion;
        this.headers = Map.copyOf(b.headers);
        this.sleeper = b.sleeper;
    }

    /** A request body: JSON value or pre-encoded multipart. */
    static final class Body {
        final byte[] bytes;
        final String contentType;

        private Body(byte[] bytes, String contentType) {
            this.bytes = bytes;
            this.contentType = contentType;
        }

        static Body json(Object value) {
            try {
                return new Body(Talksign.json().writeValueAsBytes(value), "application/json");
            } catch (JsonProcessingException e) {
                throw new TalksignException("Could not encode the request body: " + e.getMessage(), e);
            }
        }

        static Body multipart(String fileField, FilePart file, Map<String, String> fields) {
            String boundary = "talksign-" + UUID.randomUUID();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try {
                for (Map.Entry<String, String> f : fields.entrySet()) {
                    if (f.getValue() == null) continue;
                    out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + f.getKey() + "\"\r\n\r\n"
                            + f.getValue() + "\r\n").getBytes(StandardCharsets.UTF_8));
                }
                out.write(("--" + boundary + "\r\nContent-Disposition: form-data; name=\"" + fileField + "\"; filename=\""
                        + file.filename().replace("\"", "") + "\"\r\nContent-Type: " + file.contentType() + "\r\n\r\n")
                        .getBytes(StandardCharsets.UTF_8));
                out.write(file.bytes());
                out.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new TalksignException("Could not encode the upload: " + e.getMessage(), e);
            }
            return new Body(out.toByteArray(), "multipart/form-data; boundary=" + boundary);
        }
    }

    static Map<String, String> query() {
        return new LinkedHashMap<>();
    }

    static String esc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8).replace("+", "%20");
    }

    <T> T json(String method, String path, Map<String, String> query, Body body, Class<T> type, RequestOptions opts) {
        return decode(send(method, path, query, body, "application/json", opts, HttpResponse.BodyHandlers.ofByteArray()).body(),
                Talksign.json().constructType(type));
    }

    <T> T json(String method, String path, Map<String, String> query, Body body, TypeReference<T> type, RequestOptions opts) {
        return decode(send(method, path, query, body, "application/json", opts, HttpResponse.BodyHandlers.ofByteArray()).body(),
                Talksign.json().getTypeFactory().constructType(type));
    }

    byte[] bytes(String method, String path, Body body, String accept, RequestOptions opts) {
        return send(method, path, null, body, accept, opts, HttpResponse.BodyHandlers.ofByteArray()).body();
    }

    InputStream stream(String method, String path, String accept, RequestOptions opts) {
        return send(method, path, null, null, accept, opts, HttpResponse.BodyHandlers.ofInputStream()).body();
    }

    private static <T> T decode(byte[] data, JavaType type) {
        if (data == null || data.length == 0) return null;
        try {
            return Talksign.json().readValue(data, type);
        } catch (IOException e) {
            throw new TalksignException("Could not decode the response: " + e.getMessage(), e);
        }
    }

    private <B> HttpResponse<B> send(String method, String path, Map<String, String> query, Body body, String accept,
                                     RequestOptions opts, HttpResponse.BodyHandler<B> handler) {
        if (opts == null) opts = RequestOptions.NONE;
        int retries = opts.maxRetries != null ? Math.max(0, opts.maxRetries) : maxRetries;
        Duration attemptTimeout = opts.timeout != null ? opts.timeout : timeout;
        String idem = "POST".equals(method)
                ? (opts.idempotencyKey != null ? opts.idempotencyKey : "ts-" + UUID.randomUUID())
                : null;
        HttpRequest request = build(method, path, query, body, accept, opts, idem, attemptTimeout);

        for (int attempt = 0; ; attempt++) {
            HttpResponse<B> res;
            try {
                res = http.send(request, handler);
            } catch (HttpTimeoutException e) {
                if (attempt < retries) {
                    pause(backoff(attempt, Optional.empty()));
                    continue;
                }
                throw new ApiTimeoutException(e);
            } catch (IOException e) {
                if (attempt < retries) {
                    pause(backoff(attempt, Optional.empty()));
                    continue;
                }
                throw new ApiConnectionException("Connection error: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new TalksignException("Interrupted", e);
            }
            int status = res.statusCode();
            if (status >= 200 && status < 300) return res;

            String text = readError(res.body());
            JsonNode err = parse(text);
            if (attempt < retries && shouldRetry(status, res.headers(), err)) {
                pause(backoff(attempt, res.headers().firstValue("Retry-After").flatMap(v -> RetryAfter.parse(v, Instant.now()))));
                continue;
            }
            throw toException(status, res.headers(), err, text);
        }
    }

    private HttpRequest build(String method, String path, Map<String, String> query, Body body, String accept,
                              RequestOptions opts, String idem, Duration attemptTimeout) {
        StringBuilder url = new StringBuilder(baseUrl).append("/v1").append(path);
        if (query != null && !query.isEmpty()) {
            String sep = "?";
            for (Map.Entry<String, String> q : query.entrySet()) {
                if (q.getValue() == null) continue;
                url.append(sep).append(esc(q.getKey())).append('=').append(esc(q.getValue()));
                sep = "&";
            }
        }
        HttpRequest.Builder rb = HttpRequest.newBuilder(URI.create(url.toString()));
        if (attemptTimeout != null && !attemptTimeout.isZero()) rb.timeout(attemptTimeout);
        rb.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(body.bytes));
        rb.header("Accept", accept);
        headers.forEach(rb::setHeader);
        rb.setHeader("Authorization", "Bearer " + apiKey);
        rb.setHeader("User-Agent", "talksign-java/" + Talksign.VERSION + " java/" + System.getProperty("java.version"));
        rb.setHeader("X-Talksign-Client", "talksign-java/" + Talksign.VERSION);
        if (body != null) rb.setHeader("Content-Type", body.contentType);
        if (idem != null) rb.setHeader("Idempotency-Key", idem);
        if (talksignVersion != null) rb.setHeader("Talksign-Version", talksignVersion);
        opts.headers.forEach(rb::setHeader);
        return rb.build();
    }

    private static String readError(Object body) {
        try {
            if (body instanceof byte[]) return new String((byte[]) body, StandardCharsets.UTF_8);
            if (body instanceof InputStream) {
                try (InputStream in = (InputStream) body) {
                    return new String(in.readNBytes(1 << 20), StandardCharsets.UTF_8);
                }
            }
        } catch (IOException ignored) {
            // fall through
        }
        return "";
    }

    private static JsonNode parse(String text) {
        if (text == null || text.isBlank()) return null;
        try {
            return Talksign.json().readTree(text);
        } catch (IOException e) {
            return null;
        }
    }

    private static String field(JsonNode err, String name) {
        if (err == null) return null;
        JsonNode inner = err.path("error");
        if (inner.isObject() && inner.hasNonNull(name)) return inner.get(name).asText();
        return err.hasNonNull(name) && err.get(name).isValueNode() ? err.get(name).asText() : null;
    }

    static boolean shouldRetry(int status, HttpHeaders headers, JsonNode err) {
        String explicit = headers.firstValue("X-Should-Retry").orElse("").toLowerCase(Locale.ROOT);
        if (explicit.equals("true")) return true;
        if (explicit.equals("false")) return false;
        if (status == 409) return "idempotency_in_progress".equals(field(err, "code"));
        return status == 408 || status == 429 || (status >= 500 && status != 501);
    }

    /** 0.5 s, 1 s, 2 s… (max 8 s, up to 25 % jitter); a Retry-After of ≤ 60 s wins. */
    static Duration backoff(int attempt, Optional<Duration> retryAfter) {
        if (retryAfter.isPresent() && retryAfter.get().compareTo(MAX_RETRY_AFTER) <= 0) return retryAfter.get();
        double base = Math.min(500 * Math.pow(2, attempt), 8000);
        return Duration.ofMillis(Math.round(base * (1 - ThreadLocalRandom.current().nextDouble() * 0.25)));
    }

    private void pause(Duration d) {
        try {
            sleeper.sleep(d);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TalksignException("Interrupted while waiting to retry", e);
        }
    }

    static ApiException toException(int status, HttpHeaders h, JsonNode err, String text) {
        String message = field(err, "message");
        String code = field(err, "code");
        String type = field(err, "type");
        String param = field(err, "param");
        String requestId = err != null && err.hasNonNull("request_id") ? err.get("request_id").asText()
                : h.firstValue("X-Request-Id").orElse(null);
        switch (status) {
            case 400: case 409: case 413: case 422:
                return new BadRequestException(status, message, code, type, param, requestId, h, text);
            case 401:
                return new AuthenticationException(status, message, code, type, param, requestId, h, text);
            case 402:
                return new InsufficientBalanceException(status, message, code, type, param, requestId, h, text);
            case 403:
                return new PermissionDeniedException(status, message, code, type, param, requestId, h, text);
            case 404:
                return new NotFoundException(status, message, code, type, param, requestId, h, text);
            case 429:
                return new RateLimitException(status, message, code, type, param, requestId, h, text);
            default:
                return new ApiException(status, message, code, type, param, requestId, h, text);
        }
    }
}
