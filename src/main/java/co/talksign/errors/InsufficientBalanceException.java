package co.talksign.errors;

import java.net.http.HttpHeaders;

/** 402: not enough wallet funds, or an avatar slot / card problem. */
public class InsufficientBalanceException extends ApiException {
    public InsufficientBalanceException(int statusCode, String message, String code, String type, String param,
              String requestId, HttpHeaders headers, String body) {
        super(statusCode, message, code, type, param, requestId, headers, body);
    }
}
