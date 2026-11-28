package co.talksign;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

/** Sign video to speech (Palm 2.0). Not available in the API yet. */
public final class SignToSpeechService {
    private final Transport t;

    SignToSpeechService(Transport t) {
        this.t = t;
    }

    /** Currently answers 501 {@code not_available} (thrown as ApiException). Not retried. */
    public JsonNode create(Map<String, Object> body) {
        return create(body, RequestOptions.NONE);
    }

    /** Currently answers 501 {@code not_available} (thrown as ApiException). Not retried. */
    public JsonNode create(Map<String, Object> body, RequestOptions options) {
        RequestOptions o = RequestOptions.builder().maxRetries(0).build();
        if (options != RequestOptions.NONE) o = options;
        return t.json("POST", "/sign-to-speech", null, Transport.Body.json(body == null ? Map.of() : body), JsonNode.class, o);
    }
}
