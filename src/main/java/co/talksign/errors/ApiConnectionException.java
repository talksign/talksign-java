package co.talksign.errors;

/** The request never got an answer (DNS, socket, TLS…). */
public class ApiConnectionException extends TalksignException {
    public ApiConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
