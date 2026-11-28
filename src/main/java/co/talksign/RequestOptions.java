package co.talksign;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/** Per-call overrides. {@code RequestOptions.builder().idempotencyKey("order-42").build()} */
public final class RequestOptions {
    static final RequestOptions NONE = builder().build();

    final String idempotencyKey;
    final Map<String, String> headers;
    final Integer maxRetries;
    final Duration timeout;

    private RequestOptions(Builder b) {
        this.idempotencyKey = b.idempotencyKey;
        this.headers = Map.copyOf(b.headers);
        this.maxRetries = b.maxRetries;
        this.timeout = b.timeout;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String idempotencyKey;
        private final Map<String, String> headers = new LinkedHashMap<>();
        private Integer maxRetries;
        private Duration timeout;

        /** Overrides the auto-generated Idempotency-Key sent with every POST. */
        public Builder idempotencyKey(String key) {
            this.idempotencyKey = key;
            return this;
        }

        /** Adds a header to this call. */
        public Builder header(String name, String value) {
            headers.put(name, value);
            return this;
        }

        /** Retries for this call (overrides the client's). */
        public Builder maxRetries(int n) {
            this.maxRetries = n;
            return this;
        }

        /** Per-attempt timeout for this call. */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public RequestOptions build() {
            return new RequestOptions(this);
        }
    }
}
