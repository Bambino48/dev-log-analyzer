package io.github.bambino48.devloganalyzer.application.port.out;

import io.github.bambino48.devloganalyzer.application.model.ParseResult;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;

/**
 * Defines the capability to parse a physical log line.
 *
 * <p>
 * Parsing converts untrusted raw input into either a valid domain entry or a recoverable malformed result.
 * </p>
 *
 * <p>
 * Implementations must preserve the physical line number and must not disclose raw content through diagnostics.
 * </p>
 */
@FunctionalInterface
public interface LogParser {

    /**
     * Parses a physical log line.
     *
     * @param line
     *            the raw physical line
     * @return the parsing outcome
     */
    ParseResult parse(RawLogLine line);
}
