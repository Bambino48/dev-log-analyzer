package io.github.bambino48.devloganalyzer.application.port.in;

import io.github.bambino48.devloganalyzer.domain.model.MatchSummary;

import java.nio.file.Path;

/**
 * Defines the application contract for searching log entries.
 *
 * <p>
 * Search operations perform literal keyword matching against protected log messages.
 * </p>
 *
 * <p>
 * Raw sensitive values must not be used as searchable output content or exposed through diagnostic channels.
 * </p>
 */
@FunctionalInterface
public interface SearchLogsUseCase {

    /**
     * Searches the specified log file for a literal keyword.
     *
     * <p>
     * Implementations must apply sensitive data redaction and output sanitization before message matching.
     * </p>
     *
     * <p>
     * All matches must be counted, including those omitted because of application-level output limits.
     * </p>
     *
     * @param source
     *            the log file to process
     * @param keyword
     *            the literal search keyword
     * @param caseSensitive
     *            whether matching is case-sensitive
     * @return the summary of the completed search operation
     */
    MatchSummary search(Path source, String keyword, boolean caseSensitive);
}
