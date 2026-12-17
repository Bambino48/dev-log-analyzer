package io.github.bambino48.devloganalyzer.adapter.out.parsing;

import java.util.Objects;
import java.util.Optional;

import io.github.bambino48.devloganalyzer.application.model.ParseResult;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.out.LogParser;
import io.github.bambino48.devloganalyzer.domain.model.LogEntry;

/**
 * Parses individual physical lines using the canonical V1 plain-text format.
 *
 * <p>
 * This adapter delegates format recognition to {@link PlainTextLogFormat} and converts recognized fields into domain
 * log entries.
 *
 * <p>
 * The parser is stateless and does not perform file access, message sanitization, diagnostic logging or resource
 * recovery.
 */
public final class PlainTextLogParser implements LogParser {

    /**
     * Creates a stateless plain-text log parser.
     */
    public PlainTextLogParser() {
    }

    /**
     * Parses a physical log line while preserving its original line number.
     *
     * <p>
     * Malformed content produces a recoverable malformed result. Precondition failures are propagated rather than
     * converted into malformed results.
     *
     * @param line
     *            the physical log line
     * @return the valid or malformed parsing result
     * @throws NullPointerException
     *             if the supplied line is null
     * @throws IllegalArgumentException
     *             if the line exceeds the supported resource limit
     */
    @Override
    public ParseResult parse(final RawLogLine line) {
        Objects.requireNonNull(line, "Log line must not be null.");

        final Optional<PlainTextLogFormat.Fields> extracted = PlainTextLogFormat.extract(line.content());

        if (extracted.isEmpty()) {
            return new ParseResult.Malformed(line.lineNumber());
        }

        final PlainTextLogFormat.Fields fields = extracted.orElseThrow();

        final LogEntry entry = new LogEntry(line.lineNumber(), fields.timestamp(), fields.level(), fields.message());

        return new ParseResult.Valid(entry);
    }
}
