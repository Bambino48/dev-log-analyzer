package io.github.bambino48.devloganalyzer.adapter.out.parsing;

import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * Recognizes and validates the initial structured plain-text log format.
 *
 * <p>
 * The supported format consists of a local timestamp, a canonical severity token and a non-blank message. Structural
 * separators are ASCII spaces.
 *
 * <p>
 * This component performs no input/output operations and does not construct domain log entries. Malformed content
 * produces an empty result, while violated caller preconditions produce controlled exceptions.
 */
final class PlainTextLogFormat {

    private static final int MAX_LINE_LENGTH = 16_384;

    private static final int TIMESTAMP_LENGTH = 19;

    private static final int MIN_LINE_LENGTH = 26;

    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm:ss", Locale.ROOT).withResolverStyle(ResolverStyle.STRICT);

    /**
     * Prevents instantiation of this stateless format utility.
     */
    private PlainTextLogFormat() {
    }

    /**
     * Extracts validated fields from a physical log line.
     *
     * <p>
     * Consecutive ASCII spaces between structural fields are consumed as separators. The message is preserved from its
     * first non-separator character through the end of the line.
     *
     * @param text
     *            the physical line without line termination characters
     * @return validated fields, or an empty result for malformed content
     * @throws NullPointerException
     *             if the supplied text is null
     * @throws IllegalArgumentException
     *             if the resource limit is exceeded
     */
    static Optional<Fields> extract(final String text) {
        Objects.requireNonNull(text, "Log text must not be null.");

        if (text.length() > MAX_LINE_LENGTH) {
            throw new IllegalArgumentException("Log text exceeds the supported line length.");
        }

        if (text.length() < MIN_LINE_LENGTH) {
            return Optional.empty();
        }

        if (!hasTimestampStructure(text)) {
            return Optional.empty();
        }

        if (text.charAt(TIMESTAMP_LENGTH) != ' ') {
            return Optional.empty();
        }

        final int levelStart = skipSpaces(text, TIMESTAMP_LENGTH);

        if (levelStart == text.length()) {
            return Optional.empty();
        }

        final int levelEnd = text.indexOf(' ', levelStart);

        if (levelEnd < 0) {
            return Optional.empty();
        }

        final Optional<LogLevel> level = LogLevel.fromToken(text.substring(levelStart, levelEnd));

        if (level.isEmpty()) {
            return Optional.empty();
        }

        final int messageStart = skipSpaces(text, levelEnd);

        if (messageStart == text.length()) {
            return Optional.empty();
        }

        final String message = text.substring(messageStart);

        if (message.isBlank()) {
            return Optional.empty();
        }

        if (containsLineTermination(message)) {
            return Optional.empty();
        }

        final LocalDateTime timestamp;

        try {
            timestamp = LocalDateTime.parse(text.substring(0, TIMESTAMP_LENGTH), TIMESTAMP_FORMATTER);
        } catch (final DateTimeParseException exception) {
            return Optional.empty();
        }

        return Optional.of(new Fields(timestamp, level.orElseThrow(), message));
    }

    /**
     * Validates the fixed-width ASCII timestamp structure.
     *
     * @param text
     *            a line satisfying the minimum length requirement
     * @return whether the timestamp has the supported structure
     */
    private static boolean hasTimestampStructure(final String text) {
        for (int index = 0; index < TIMESTAMP_LENGTH; index++) {
            final char character = text.charAt(index);

            switch (index) {
                case 4, 7 -> {
                    if (character != '-') {
                        return false;
                    }
                }
                case 10 -> {
                    if (character != ' ') {
                        return false;
                    }
                }
                case 13, 16 -> {
                    if (character != ':') {
                        return false;
                    }
                }
                default -> {
                    if (character < '0' || character > '9') {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Advances past consecutive ASCII space separators.
     *
     * @param text
     *            the source text
     * @param start
     *            the initial character index
     * @return the first non-space index, or the text length
     */
    private static int skipSpaces(final String text, final int start) {
        int index = start;

        while (index < text.length() && text.charAt(index) == ' ') {
            index++;
        }

        return index;
    }

    /**
     * Detects physical line termination characters.
     *
     * @param message
     *            the extracted message
     * @return whether a carriage return or line feed is present
     */
    private static boolean containsLineTermination(final String message) {
        return message.indexOf('\r') >= 0 || message.indexOf('\n') >= 0;
    }

    /**
     * Contains the validated fields of a supported log line.
     *
     * @param timestamp
     *            the validated local timestamp
     * @param level
     *            the canonical severity level
     * @param message
     *            the original extracted message
     */
    record Fields(LocalDateTime timestamp, LogLevel level, String message) {

        /**
         * Returns a diagnostic representation without exposing the message.
         *
         * @return the redacted diagnostic representation
         */
        @Override
        public String toString() {
            return "Fields[timestamp=" + timestamp + ", level=" + level + ", message=<redacted>]";
        }
    }
}
