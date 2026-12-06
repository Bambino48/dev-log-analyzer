package io.github.bambino48.devloganalyzer.application.port.in;

import io.github.bambino48.devloganalyzer.domain.model.AnalysisResult;

import java.nio.file.Path;

/**
 * Defines the application contract for analyzing a log file.
 *
 * <p>
 * Implementations coordinate input validation, log processing, statistical aggregation, and resource management
 * according to application policies.
 * </p>
 *
 * <p>
 * The source file must not be modified by the analysis operation.
 * </p>
 */
@FunctionalInterface
public interface AnalyzeLogsUseCase {

    /**
     * Analyzes the specified log file.
     *
     * <p>
     * A successful result represents a completed analysis. Fatal processing failures must not be represented as
     * successful analysis results.
     * </p>
     *
     * @param source
     *            the path of the log file to analyze
     * @return the completed statistical analysis result
     */
    AnalysisResult analyze(Path source);
}
