package co.talksign.errors;

/** One attempt took longer than the configured timeout. */
public class ApiTimeoutException extends ApiConnectionException {
    public ApiTimeoutException(Throwable cause) {
        super("Request timed out.", cause);
    }
}
