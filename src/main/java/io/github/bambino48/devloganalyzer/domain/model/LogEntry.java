package io.github.bambino48.devloganalyzer.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a valid structured log entry.
 *
 * <p>Log entries are immutable and preserve their original
 * physical line number, timestamp, severity level, and message.</p>
 *
 * <p>The message may contain sensitive or untrusted data.
 * It must not be exposed directly through external output
 * or diagnostic channels.</p>
 *
 * @param lineNumber the original physical line number
 * @param timestamp the local timestamp of the log entry
 * @param level the severity level
 * @param message the original log message
 */
public record LogEntry(
        long lineNumber,
        LocalDateTime timestamp,
        LogLevel level,
        String message
) {

    /**
     * Creates a log entry and validates its domain invariants.
     *
     * @throws IllegalArgumentException if the line number is not
     *                                  positive or the message is blank
     * @throws NullPointerException if a required component is null
     */
    public LogEntry {
        if (lineNumber <= 0) {
            throw new IllegalArgumentException(
                    "Line number must be positive."
            );
        }

        Objects.requireNonNull(timestamp, "Timestamp must not be null.");
        Objects.requireNonNull(level, "Log level must not be null.");
        Objects.requireNonNull(message, "Message must not be null.");

        if (message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message must not be blank."
            );
        }
    }

    /**
     * Returns a diagnostic representation without exposing raw log data.
     *
     * @return a restricted representation of this log entry
     */
    @Override
    public String toString() {
        return "LogEntry[lineNumber=" + lineNumber
                + ", timestamp=" + timestamp
                + ", level=" + level
                + ", message=[REDACTED]]";
    }
}
