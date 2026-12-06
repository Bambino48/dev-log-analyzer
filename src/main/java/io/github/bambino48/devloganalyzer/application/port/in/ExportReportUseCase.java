package io.github.bambino48.devloganalyzer.application.port.in;

import java.nio.file.Path;

/**
 * Defines the application contract for exporting a statistical analysis report.
 *
 * <p>
 * The export operation must preserve the source file and must not overwrite an existing destination.
 * </p>
 *
 * <p>
 * DevLogAnalyzer V1 supports JSON as its report export format.
 * </p>
 */
@FunctionalInterface
public interface ExportReportUseCase {

    /**
     * Analyzes a log file and exports its statistical report as JSON.
     *
     * <p>
     * A normal return indicates that the export operation completed successfully.
     * </p>
     *
     * <p>
     * Fatal analysis or export failures must be propagated through controlled application errors.
     * </p>
     *
     * @param source
     *            the log file to analyze
     * @param destination
     *            the destination JSON report path
     */
    void export(Path source, Path destination);
}
