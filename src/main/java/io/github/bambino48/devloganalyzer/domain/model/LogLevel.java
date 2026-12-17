package io.github.bambino48.devloganalyzer.domain.model;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Represents the supported severity levels of a log entry.
 *
 * <p>
 * Each constant identifies a recognized severity level within the DevLogAnalyzer domain model. Explicit severity values
 * define the business ordering independently of enum declaration positions.
 * </p>
 */
public enum LogLevel {

    /**
     * Fine-grained execution tracing.
     */
    TRACE(10),

    /**
     * Diagnostic information for debugging.
     */
    DEBUG(20),

    /**
     * Information about normal application operation.
     */
    INFO(30),

    /**
     * A potentially problematic situation.
     */
    WARN(40),

    /**
     * An error affecting application operation.
     */
    ERROR(50),

    /**
     * A critical application failure.
     */
    FATAL(60);

    private static final int MIN_TOKEN_LENGTH = 4;

    private static final int MAX_TOKEN_LENGTH = 5;

    private final int severity;

    LogLevel(int severity) {
        this.severity = severity;
    }

    /**
     * Returns the internal severity value of this level.
     *
     * @return the severity value
     */
    public int severity() {
        return severity;
    }

    /**
     * Determines whether this level meets or exceeds a minimum severity.
     *
     * @param minimum
     *            the minimum required severity
     * @return whether this level meets or exceeds the minimum
     * @throws NullPointerException
     *             if the minimum level is null
     */
    public boolean isAtLeast(LogLevel minimum) {
        Objects.requireNonNull(minimum, "Minimum log level must not be null.");

        return severity >= minimum.severity;
    }

    /**
     * Determines whether this level is strictly more severe than another level.
     *
     * @param other
     *            the level to compare
     * @return whether this level is strictly more severe
     * @throws NullPointerException
     *             if the other level is null
     */
    public boolean isMoreSevereThan(LogLevel other) {
        Objects.requireNonNull(other, "Compared log level must not be null.");

        return severity > other.severity;
    }

    /**
     * Resolves a canonical severity token using case-insensitive ASCII matching.
     *
     * <p>
     * Null, malformed, unsupported and non-ASCII tokens are rejected without exposing their content. Whitespace and
     * format-specific aliases are not normalized by this method.
     * </p>
     *
     * @param token
     *            the severity token
     * @return the recognized level, or an empty optional
     */
    public static Optional<LogLevel> fromToken(String token) {

        if (token == null) {
            return Optional.empty();
        }

        if (token.length() < MIN_TOKEN_LENGTH || token.length() > MAX_TOKEN_LENGTH) {
            return Optional.empty();
        }

        for (int index = 0; index < token.length(); index++) {

            char character = token.charAt(index);

            if (!isAsciiLetter(character)) {
                return Optional.empty();
            }
        }

        return switch (token.toUpperCase(Locale.ROOT)) {
            case "TRACE" -> Optional.of(TRACE);
            case "DEBUG" -> Optional.of(DEBUG);
            case "INFO" -> Optional.of(INFO);
            case "WARN" -> Optional.of(WARN);
            case "ERROR" -> Optional.of(ERROR);
            case "FATAL" -> Optional.of(FATAL);
            default -> Optional.empty();
        };
    }

    private static boolean isAsciiLetter(char character) {
        return (character >= 'A' && character <= 'Z') || (character >= 'a' && character <= 'z');
    }
}
