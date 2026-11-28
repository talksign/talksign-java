package co.talksign.errors;

import java.net.http.HttpHeaders;

/** 400 / 409 / 413 / 422: the request was invalid (see code() and param()). */
public class BadRequestException extends ApiException {
    public BadRequestException(int statusCode, String message, String code, String type, String param,
              String requestId, HttpHeaders headers, String body) {
        super(statusCode, message, code, type, param, requestId, headers, body);
    }
}
