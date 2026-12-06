package io.github.bambino48.devloganalyzer.application.port.out;

import io.github.bambino48.devloganalyzer.domain.model.AnalysisResult;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Defines the capability to write a statistical analysis report.
 *
 * <p>
 * Implementations must preserve existing files and must not expose raw log messages or sensitive data.
 * </p>
 *
 * <p>
 * The report contains statistical information derived from a completed analysis.
 * </p>
 */
@FunctionalInterface
public interface ReportWriter {

    /**
     * Writes a statistical report to a new destination file.
     *
     * <p>
     * The destination must be created exclusively. Existing files must not be overwritten.
     * </p>
     *
     * <p>
     * Implementations must release resources when writing completes or fails.
     * </p>
     *
     * <p>
     * Partial output failures must not be reported as successful exports. Cleanup must not remove files whose ownership
     * cannot be established.
     * </p>
     *
     * @param destination
     *            the destination report path
     * @param result
     *            the completed analysis result
     * @throws IOException
     *             if the report cannot be written or an output failure occurs
     */
    void write(Path destination, AnalysisResult result) throws IOException;
}
