package co.talksign.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Mints a short-lived browser / mobile token. All fields optional. */
public final class TokenCreateParams {
    @JsonProperty("expires_in")
    private Integer expiresIn;
    @JsonProperty("scopes")
    private List<String> scopes;
    @JsonProperty("allowed_origins")
    private List<String> allowedOrigins;

    /** Creates the params. */
    public static TokenCreateParams create() {
        TokenCreateParams p = new TokenCreateParams();
        return p;
    }

    /** Same as {@link #create()}. */
    public static TokenCreateParams builder() {
        return create();
    }

    /** Lifetime in seconds: 60 to 3600 (server default 600). */
    public TokenCreateParams expiresIn(Integer expiresIn) {
        this.expiresIn = expiresIn;
        return this;
    }

    /** Scopes: {@code sign:realtime}, {@code avatars:read} (default both). */
    public TokenCreateParams scopes(List<String> scopes) {
        this.scopes = scopes;
        return this;
    }

    /** Up to 10 exact web origins allowed to use the token. Set it for web apps; native apps send no Origin. */
    public TokenCreateParams allowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
        return this;
    }

    public Integer getExpiresIn() {
        return expiresIn;
    }

    public List<String> getScopes() {
        return scopes;
    }

    public List<String> getAllowedOrigins() {
        return allowedOrigins;
    }
}
