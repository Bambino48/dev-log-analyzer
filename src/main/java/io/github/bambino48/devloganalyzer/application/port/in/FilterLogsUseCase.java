package io.github.bambino48.devloganalyzer.application.port.in;

import io.github.bambino48.devloganalyzer.domain.model.LogLevel;
import io.github.bambino48.devloganalyzer.domain.model.MatchSummary;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Defines the application contract for filtering log entries.
 *
 * <p>
 * Filtering preserves the original order of matching entries and applies application-level output limits.
 * </p>
 *
 * <p>
 * Only protected log data may be released through external output channels.
 * </p>
 */
@FunctionalInterface
public interface FilterLogsUseCase {

    /**
     * Filters entries by severity and an optional time range.
     *
     * <p>
     * Multiple severity levels are combined using OR semantics. Severity and time range criteria are combined using AND
     * semantics when both criteria are provided.
     * </p>
     *
     * <p>
     * Time boundaries are inclusive. Both time boundaries must be provided together or both must be null.
     * </p>
     *
     * @param source
     *            the log file to process
     * @param levels
     *            the selected severity levels; an empty set indicates no severity restriction
     * @param from
     *            the inclusive lower time boundary, or null
     * @param to
     *            the inclusive upper time boundary, or null
     * @return the summary of the completed filtering operation
     */
    MatchSummary filter(Path source, Set<LogLevel> levels, LocalDateTime from, LocalDateTime to);
}
