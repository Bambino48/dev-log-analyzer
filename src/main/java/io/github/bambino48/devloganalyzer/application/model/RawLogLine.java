package io.github.bambino48.devloganalyzer.application.model;

import java.util.Objects;

/**
 * Represents an unparsed physical line from a log source.
 *
 * <p>The content is untrusted and may contain sensitive data.
 * Empty and blank lines are permitted at this processing stage.</p>
 *
 * @param lineNumber the physical line number
 * @param content the original line content
 */
public record RawLogLine(
        long lineNumber,
        String content
) {

    /**
     * Validates the structural invariants of a raw log line.
     *
     * @throws IllegalArgumentException if the line number is not positive
     * @throws NullPointerException if the content is null
     */
    public RawLogLine {

        if (lineNumber <= 0L) {
            throw new IllegalArgumentException(
                    "Line number must be positive."
            );
        }

        Objects.requireNonNull(
                content,
                "Line content must not be null."
        );
    }

    /**
     * Returns a diagnostic representation without raw content.
     *
     * @return a restricted representation of this line
     */
    @Override
    public String toString() {
        return "RawLogLine[lineNumber=" + lineNumber
                + ", content=[REDACTED]]";
    }
}
