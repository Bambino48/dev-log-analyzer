package io.github.bambino48.devloganalyzer.application.model;

import io.github.bambino48.devloganalyzer.domain.model.LogEntry;

import java.util.Objects;

/**
 * Represents the outcome of parsing a physical log line.
 *
 * <p>A result is either a valid log entry or a recoverable
 * malformed line.</p>
 *
 * <p>Fatal processing failures must not be represented
 * as malformed lines.</p>
 */
public sealed interface ParseResult
        permits ParseResult.Valid, ParseResult.Malformed {

    /**
     * Returns the original physical line number.
     *
     * @return the line number
     */
    long lineNumber();

    /**
     * Represents a successfully parsed log entry.
     *
     * @param entry the valid domain entry
     */
    record Valid(LogEntry entry) implements ParseResult {

        public Valid {
            Objects.requireNonNull(
                    entry,
                    "Log entry must not be null."
            );
        }

        @Override
        public long lineNumber() {
            return entry.lineNumber();
        }
    }

    /**
     * Represents a recoverable malformed physical line.
     *
     * <p>Raw malformed content is deliberately not retained.</p>
     *
     * @param lineNumber the original physical line number
     */
    record Malformed(long lineNumber) implements ParseResult {

        public Malformed {

            if (lineNumber <= 0L) {
                throw new IllegalArgumentException(
                        "Line number must be positive."
                );
            }
        }
    }
}
