package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.List;

/** A short-lived token ({@code tst_…}) to hand to a browser or mobile app. */
public class Token {
    public String object;
    public String token;
    @JsonProperty("expires_at")
    public Instant expiresAt;
    @JsonProperty("expires_in")
    public int expiresIn;
    public List<String> scopes;
    @JsonProperty("allowed_origins")
    public List<String> allowedOrigins;
}
