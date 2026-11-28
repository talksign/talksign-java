package co.talksign.errors;

import java.net.http.HttpHeaders;
import java.util.Optional;

/** The API answered with a non-2xx status. Status-specific subclasses exist for common cases. */
public class ApiException extends TalksignException {
    private final int statusCode;
    private final String code;
    private final String type;
    private final String param;
    private final String requestId;
    private final HttpHeaders headers;
    private final String body;

    public ApiException(int statusCode, String message, String code, String type, String param,
                        String requestId, HttpHeaders headers, String body) {
        super(format(statusCode, message, code, requestId));
        this.statusCode = statusCode;
        this.code = code;
        this.type = type;
        this.param = param;
        this.requestId = requestId;
        this.headers = headers;
        this.body = body;
    }

    private static String format(int status, String message, String code, String requestId) {
        String msg = message == null || message.isEmpty() ? "Request failed with status " + status : message;
        StringBuilder sb = new StringBuilder().append(status).append(' ').append(msg);
        if (code != null && !code.isEmpty()) sb.append(" (").append(code).append(')');
        if (requestId != null && !requestId.isEmpty()) sb.append(" [request ").append(requestId).append(']');
        return sb.toString();
    }

    /** HTTP status code. */
    public int statusCode() { return statusCode; }
    /** Machine-readable error code, e.g. {@code insufficient_credits}. May be null. */
    public String code() { return code; }
    /** Error type. May be null. */
    public String type() { return type; }
    /** The request parameter at fault. May be null. */
    public String param() { return param; }
    /** Request id to quote to support. May be null. */
    public String requestId() { return requestId; }
    /** Response headers. */
    public HttpHeaders headers() { return headers; }
    /** Raw response body. */
    public String body() { return body; }

    /** A header value, if present. */
    public Optional<String> header(String name) {
        return headers == null ? Optional.empty() : headers.firstValue(name);
    }
}
