package co.talksign.errors;

import java.net.http.HttpHeaders;

/** 401: missing, malformed, revoked or expired key / token. */
public class AuthenticationException extends ApiException {
    public AuthenticationException(int statusCode, String message, String code, String type, String param,
              String requestId, HttpHeaders headers, String body) {
        super(statusCode, message, code, type, param, requestId, headers, body);
    }
}
