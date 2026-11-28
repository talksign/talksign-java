package co.talksign.errors;

import java.net.http.HttpHeaders;

/** 403: scope, IP allow-list or permission problem. */
public class PermissionDeniedException extends ApiException {
    public PermissionDeniedException(int statusCode, String message, String code, String type, String param,
              String requestId, HttpHeaders headers, String body) {
        super(statusCode, message, code, type, param, requestId, headers, body);
    }
}
