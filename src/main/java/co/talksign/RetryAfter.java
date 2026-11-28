package co.talksign;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Parses Retry-After (delta-seconds or HTTP date). */
public final class RetryAfter {
    private RetryAfter() {}

    public static Optional<Duration> parse(String value, Instant now) {
        if (value == null || value.isBlank()) return Optional.empty();
        try {
            double s = Double.parseDouble(value.trim());
            return Optional.of(Duration.ofMillis(Math.max(0, Math.round(s * 1000))));
        } catch (NumberFormatException ignored) {
            // not a number: try an HTTP date
        }
        try {
            Instant t = ZonedDateTime.parse(value.trim(), DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
            Duration d = Duration.between(now, t);
            return Optional.of(d.isNegative() ? Duration.ZERO : d);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}
