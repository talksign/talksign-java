package co.talksign;

import co.talksign.models.Token;
import co.talksign.models.TokenCreateParams;

/** Short-lived browser / mobile tokens. */
public final class TokensService {
    private final Transport t;

    TokensService(Transport t) {
        this.t = t;
    }

    /** Mints a short-lived token ({@code tst_…}) with your secret key. Hand only the token to the browser or mobile app:
     * it can call realtime signing and read avatars, billed to your account. Free. */
    public Token create(TokenCreateParams params) {
        return create(params, RequestOptions.NONE);
    }

    /** Mints a short-lived token ({@code tst_…}) with your secret key. Hand only the token to the browser or mobile app:
     * it can call realtime signing and read avatars, billed to your account. Free. */
    public Token create(TokenCreateParams params, RequestOptions options) {
        return t.json("POST", "/tokens", null, Transport.Body.json(params == null ? TokenCreateParams.create() : params), Token.class, options);
    }
}
