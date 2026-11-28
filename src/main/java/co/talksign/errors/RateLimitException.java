package co.talksign.errors;

import co.talksign.RetryAfter;
import java.net.http.HttpHeaders;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/** 429: rate limited. {@link #retryAfter()} is set when the server sent Retry-After. */
public class RateLimitException extends ApiException {
    public RateLimitException(int statusCode, String message, String code, String type, String param,
                              String requestId, HttpHeaders headers, String body) {
        super(statusCode, message, code, type, param, requestId, headers, body);
    }

    /** How long the server asked to wait, if it said. */
    public Optional<Duration> retryAfter() {
        return header("Retry-After").flatMap(v -> RetryAfter.parse(v, Instant.now()));
    }
}
