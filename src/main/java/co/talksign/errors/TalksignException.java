package co.talksign.errors;

/** Base class of every exception thrown by the Talksign SDK. */
public class TalksignException extends RuntimeException {
    public TalksignException(String message) {
        super(message);
    }

    public TalksignException(String message, Throwable cause) {
        super(message, cause);
    }
}
