package io.github.bambino48.devloganalyzer.application.model;

import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a log event prepared for external output.
 *
 * <p>The message must have passed the applicable
 * sanitization and sensitive data redaction policies
 * before this representation is created.</p>
 *
 * <p>This type enforces structural invariants and rejects
 * control characters. It does not independently prove
 * that all sensitive information has been removed.</p>
 *
 * @param lineNumber the original physical line number
 * @param timestamp the event timestamp
 * @param level the event severity level
 * @param message the protected message
 */
public record ProtectedLogEvent(
        long lineNumber,
        LocalDateTime timestamp,
        LogLevel level,
        String message
) {

    /**
     * Creates a structurally valid protected log event.
     *
     * @throws IllegalArgumentException if the line number
     *         is invalid or the message contains control characters
     * @throws NullPointerException if a required component is null
     */
    public ProtectedLogEvent {

        if (lineNumber <= 0L) {
            throw new IllegalArgumentException(
                    "Line number must be positive."
            );
        }

        Objects.requireNonNull(
                timestamp,
                "Timestamp must not be null."
        );

        Objects.requireNonNull(
                level,
                "Log level must not be null."
        );

        Objects.requireNonNull(
                message,
                "Protected message must not be null."
        );

        if (message.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(
                    "Protected message contains control characters."
            );
        }
    }

    /**
     * Returns a restricted diagnostic representation.
     *
     * @return the event metadata without message content
     */
    @Override
    public String toString() {
        return "ProtectedLogEvent[lineNumber=" + lineNumber
                + ", timestamp=" + timestamp
                + ", level=" + level
                + ", message=[REDACTED]]";
    }
}
