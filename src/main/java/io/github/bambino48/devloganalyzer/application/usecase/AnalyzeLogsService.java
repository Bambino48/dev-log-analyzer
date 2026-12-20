package io.github.bambino48.devloganalyzer.application.usecase;

import io.github.bambino48.devloganalyzer.application.exception.LogAnalysisException;
import io.github.bambino48.devloganalyzer.application.model.ParseResult;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.in.AnalyzeLogsUseCase;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import io.github.bambino48.devloganalyzer.application.port.out.LogParser;
import io.github.bambino48.devloganalyzer.application.port.out.LogSource;
import io.github.bambino48.devloganalyzer.domain.model.AnalysisResult;
import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

import java.io.IOException;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Objects;
import java.util.Optional;

/**
 * Coordinates incremental log analysis through application ports.
 *
 * <p>
 * Malformed physical lines are counted without interrupting processing. Fatal failures prevent the publication of a
 * successful analysis result.
 * </p>
 *
 * <p>
 * Raw log content is not retained or emitted by this service.
 * </p>
 */
public final class AnalyzeLogsService implements AnalyzeLogsUseCase {

    private final LogSource logSource;

    private final LogParser logParser;

    /**
     * Creates an analysis service with its required dependencies.
     *
     * @param logSource
     *            the source of physical log lines
     * @param logParser
     *            the physical log line parser
     */
    public AnalyzeLogsService(final LogSource logSource, final LogParser logParser) {
        this.logSource = Objects.requireNonNull(logSource, "Log source must not be null.");

        this.logParser = Objects.requireNonNull(logParser, "Log parser must not be null.");
    }

    /**
     * Performs a complete incremental analysis of the specified source.
     *
     * @param source
     *            the source file path
     * @return the completed analysis result
     * @throws LogAnalysisException
     *             if an input operation fails
     */
    @Override
    public AnalysisResult analyze(final Path source) {

        Objects.requireNonNull(source, "Analysis source must not be null.");

        long totalLines = 0L;
        long validEntries = 0L;
        long malformedLines = 0L;

        final EnumMap<LogLevel, Long> severityCounts = new EnumMap<>(LogLevel.class);

        try (LogLineReader reader = Objects.requireNonNull(logSource.open(source), "Log source returned no reader.")) {

            while (true) {

                final Optional<RawLogLine> nextLine = Objects.requireNonNull(reader.readNext(),
                        "Log reader returned no read result.");

                if (nextLine.isEmpty()) {
                    break;
                }

                final RawLogLine line = nextLine.orElseThrow();

                totalLines = Math.incrementExact(totalLines);

                if (line.lineNumber() != totalLines) {
                    throw new IllegalStateException("Log reader returned an inconsistent line number.");
                }

                final ParseResult result = Objects.requireNonNull(logParser.parse(line),
                        "Log parser returned no result.");

                if (result.lineNumber() != line.lineNumber()) {
                    throw new IllegalStateException("Log parser returned an inconsistent line number.");
                }

                switch (result) {

                    case ParseResult.Valid valid -> {

                        validEntries = Math.incrementExact(validEntries);

                        severityCounts.merge(valid.entry().level(), 1L, Math::addExact);
                    }

                    case ParseResult.Malformed malformed -> {

                        malformedLines = Math.incrementExact(malformedLines);
                    }
                }
            }

        } catch (IOException exception) {
            throw new LogAnalysisException(exception);
        }

        return new AnalysisResult(totalLines, validEntries, malformedLines, severityCounts);
    }
}
