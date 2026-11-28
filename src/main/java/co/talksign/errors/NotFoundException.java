package co.talksign.errors;

import java.net.http.HttpHeaders;

/** 404: the resource or endpoint does not exist. */
public class NotFoundException extends ApiException {
    public NotFoundException(int statusCode, String message, String code, String type, String param,
              String requestId, HttpHeaders headers, String body) {
        super(statusCode, message, code, type, param, requestId, headers, body);
    }
}
