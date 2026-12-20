package io.github.bambino48.devloganalyzer.application.usecase;

import io.github.bambino48.devloganalyzer.adapter.out.filesystem.FileLogSource;
import io.github.bambino48.devloganalyzer.adapter.out.parsing.PlainTextLogParser;
import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.exception.LogAnalysisException;
import io.github.bambino48.devloganalyzer.application.model.ParseResult;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import io.github.bambino48.devloganalyzer.application.port.out.LogParser;
import io.github.bambino48.devloganalyzer.application.port.out.LogSource;
import io.github.bambino48.devloganalyzer.domain.model.AnalysisResult;
import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class AnalyzeLogsServiceTest {

    private static final Path SOURCE = Path.of("synthetic.log");

    private static final String VALID_LINE = "2026-12-19 10:00:00 INFO Application started";

    private static final String INVALID_LINE = "Synthetic malformed log entry";

    private final LogParser parser = new PlainTextLogParser();

    @TempDir
    Path temporaryDirectory;

    @Test
    void shouldAnalyzeEmptyInput() {

        final TestReader reader = new TestReader(List.of());

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(0L, result.totalLines());
        assertEquals(0L, result.validEntries());
        assertEquals(0L, result.malformedLines());

        for (LogLevel level : LogLevel.values()) {
            assertEquals(0L, result.count(level));
        }

        assertEquals(1, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldCountSingleValidLine() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE)));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(1L, result.totalLines());
        assertEquals(1L, result.validEntries());
        assertEquals(0L, result.malformedLines());
        assertEquals(1L, result.count(LogLevel.INFO));
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldCountSingleMalformedLine() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, INVALID_LINE)));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(1L, result.totalLines());
        assertEquals(0L, result.validEntries());
        assertEquals(1L, result.malformedLines());
        assertEquals(0L, result.count(LogLevel.INFO));
    }

    @Test
    void shouldContinueAfterMalformedLines() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE),
                new RawLogLine(2L, INVALID_LINE), new RawLogLine(3L, "2026-12-19 10:01:00 ERROR Synthetic failure"),
                new RawLogLine(4L, ""), new RawLogLine(5L, "2026-12-19 10:02:00 WARN Synthetic warning")));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(5L, result.totalLines());
        assertEquals(3L, result.validEntries());
        assertEquals(2L, result.malformedLines());

        assertEquals(1L, result.count(LogLevel.INFO));
        assertEquals(1L, result.count(LogLevel.ERROR));
        assertEquals(1L, result.count(LogLevel.WARN));

        assertEquals(6, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldCountAllMalformedLines() {

        final TestReader reader = new TestReader(
                List.of(new RawLogLine(1L, ""), new RawLogLine(2L, " "), new RawLogLine(3L, INVALID_LINE)));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(3L, result.totalLines());
        assertEquals(0L, result.validEntries());
        assertEquals(3L, result.malformedLines());
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    void shouldCountEachSupportedSeverity(final LogLevel level) {

        final String content = "2026-12-19 10:00:00 " + level.name() + " Synthetic event";

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, content)));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(1L, result.validEntries());
        assertEquals(1L, result.count(level));
    }

    @Test
    void shouldAccumulateRepeatedSeverity() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE), new RawLogLine(2L, VALID_LINE),
                new RawLogLine(3L, VALID_LINE)));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(3L, result.totalLines());
        assertEquals(3L, result.validEntries());
        assertEquals(3L, result.count(LogLevel.INFO));
    }

    @Test
    void shouldKeepSuccessiveAnalysesIndependent() {

        final LogSource source = path -> new TestReader(List.of(new RawLogLine(1L, VALID_LINE)));

        final AnalyzeLogsService service = new AnalyzeLogsService(source, parser);

        final AnalysisResult first = service.analyze(SOURCE);
        final AnalysisResult second = service.analyze(SOURCE);

        assertEquals(first, second);
        assertEquals(1L, second.totalLines());
        assertEquals(1L, second.count(LogLevel.INFO));
    }

    @Test
    void shouldTranslateOpeningFailure() {

        final IOException failure = new IOException("Synthetic opening failure.");

        final LogSource source = path -> {
            throw failure;
        };

        final AnalyzeLogsService service = new AnalyzeLogsService(source, parser);

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class, () -> service.analyze(SOURCE));

        assertSame(failure, exception.getCause());
    }

    @Test
    void shouldTranslateFirstReadingFailureAndCloseReader() {

        final TestReader reader = new TestReader(List.of());

        final IOException failure = new IOException("Synthetic reading failure.");

        reader.readFailure = failure;
        reader.failAtReadCall = 1;

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class,
                () -> service(reader).analyze(SOURCE));

        assertSame(failure, exception.getCause());
        assertEquals(1, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldAbortAfterPartialProcessing() {

        final TestReader reader = new TestReader(
                List.of(new RawLogLine(1L, VALID_LINE), new RawLogLine(2L, VALID_LINE)));

        final IOException failure = new IOException("Synthetic partial processing failure.");

        reader.readFailure = failure;
        reader.failAtReadCall = 2;

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class,
                () -> service(reader).analyze(SOURCE));

        assertSame(failure, exception.getCause());
        assertEquals(2, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldTreatResourceLimitFailureAsFatal() {

        final TestReader reader = new TestReader(List.of());

        final InputResourceLimitException failure = new InputResourceLimitException(
                "Synthetic resource limit exceeded.");

        reader.readFailure = failure;
        reader.failAtReadCall = 1;

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class,
                () -> service(reader).analyze(SOURCE));

        assertSame(failure, exception.getCause());
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldTreatEncodingFailureAsFatal() {

        final TestReader reader = new TestReader(List.of());

        final MalformedInputException failure = new MalformedInputException(1);

        reader.readFailure = failure;
        reader.failAtReadCall = 1;

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class,
                () -> service(reader).analyze(SOURCE));

        assertSame(failure, exception.getCause());
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldPropagateUnexpectedParserFailure() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE)));

        final IllegalStateException failure = new IllegalStateException("Synthetic parser failure.");

        final LogParser failingParser = line -> {
            throw failure;
        };

        final AnalyzeLogsService service = new AnalyzeLogsService(path -> reader, failingParser);

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service.analyze(SOURCE));

        assertSame(failure, exception);
        assertEquals(1, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldRejectSuccessfulResultWhenClosureFails() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE)));

        final IOException failure = new IOException("Synthetic closure failure.");

        reader.closeFailure = failure;

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class,
                () -> service(reader).analyze(SOURCE));

        assertSame(failure, exception.getCause());
        assertEquals(2, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldPreservePrimaryFailureAndSuppressedClosureFailure() {

        final TestReader reader = new TestReader(List.of());

        final IOException readFailure = new IOException("Synthetic reading failure.");

        final IOException closeFailure = new IOException("Synthetic closure failure.");

        reader.readFailure = readFailure;
        reader.failAtReadCall = 1;
        reader.closeFailure = closeFailure;

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class,
                () -> service(reader).analyze(SOURCE));

        assertSame(readFailure, exception.getCause());
        assertEquals(1, readFailure.getSuppressed().length);
        assertSame(closeFailure, readFailure.getSuppressed()[0]);
        assertEquals(1, reader.closeCalls);
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectMissingSourceDependency(final LogSource source) {

        assertThrows(NullPointerException.class, () -> new AnalyzeLogsService(source, parser));
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectMissingParserDependency(final LogParser missingParser) {

        assertThrows(NullPointerException.class,
                () -> new AnalyzeLogsService(path -> new TestReader(List.of()), missingParser));
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectMissingAnalysisPath(final Path source) {

        final TestReader reader = new TestReader(List.of());

        assertThrows(NullPointerException.class, () -> service(reader).analyze(source));

        assertEquals(0, reader.readCalls);
        assertEquals(0, reader.closeCalls);
    }

    @Test
    void shouldRejectMissingReader() {

        final AnalyzeLogsService service = new AnalyzeLogsService(path -> null, parser);

        assertThrows(NullPointerException.class, () -> service.analyze(SOURCE));
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectMissingReadResult(final Optional<RawLogLine> invalidResult) {

        final TestReader reader = new TestReader(List.of());

        reader.overrideReadResult = true;
        reader.overriddenReadResult = invalidResult;

        assertThrows(NullPointerException.class, () -> service(reader).analyze(SOURCE));

        assertEquals(1, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldRejectMissingParserResult() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE)));

        final AnalyzeLogsService service = new AnalyzeLogsService(path -> reader, line -> null);

        assertThrows(NullPointerException.class, () -> service.analyze(SOURCE));

        assertEquals(1, reader.readCalls);
        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldRejectInconsistentReaderLineNumber() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(2L, VALID_LINE)));

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service(reader).analyze(SOURCE));

        assertEquals("Log reader returned an inconsistent line number.", exception.getMessage());

        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldRejectInconsistentParserLineNumber() {

        final TestReader reader = new TestReader(List.of(new RawLogLine(1L, VALID_LINE)));

        final LogParser inconsistentParser = line -> new ParseResult.Malformed(2L);

        final AnalyzeLogsService service = new AnalyzeLogsService(path -> reader, inconsistentParser);

        final IllegalStateException exception = assertThrows(IllegalStateException.class,
                () -> service.analyze(SOURCE));

        assertEquals("Log parser returned an inconsistent line number.", exception.getMessage());

        assertEquals(1, reader.closeCalls);
    }

    @Test
    void shouldNotExposeSensitiveInputInAnalysisResult() {

        final String sensitiveValue = "SYNTHETIC_SECRET_28";

        final TestReader reader = new TestReader(List.of(
                new RawLogLine(1L, "2026-12-19 10:00:00 INFO " + sensitiveValue), new RawLogLine(2L, sensitiveValue)));

        final AnalysisResult result = service(reader).analyze(SOURCE);

        assertEquals(1L, result.validEntries());
        assertEquals(1L, result.malformedLines());
        assertFalse(result.toString().contains(sensitiveValue));
    }

    @Test
    void shouldNotExposeSensitiveOpeningDiagnostic() {

        final String sensitiveValue = "SYNTHETIC_PRIVATE_PATH";

        final LogSource source = path -> {
            throw new IOException(sensitiveValue);
        };

        final AnalyzeLogsService service = new AnalyzeLogsService(source, parser);

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class, () -> service.analyze(SOURCE));

        assertFalse(exception.getMessage().contains(sensitiveValue));
        assertFalse(exception.toString().contains(sensitiveValue));
    }

    @Test
    void shouldAnalyzeRealSyntheticFileWithoutModification() throws IOException {

        final Path file = temporaryDirectory.resolve("mixed.log");

        final String content = VALID_LINE + "\n" + INVALID_LINE + "\n" + "2026-12-19 10:01:00 ERROR Synthetic error\n"
                + "\n" + "2026-12-19 10:02:00 WARN Synthetic warning";

        final byte[] originalBytes = content.getBytes(StandardCharsets.UTF_8);

        Files.write(file, originalBytes);

        final AnalyzeLogsService service = new AnalyzeLogsService(new FileLogSource(), parser);

        final AnalysisResult result = service.analyze(file);

        assertEquals(5L, result.totalLines());
        assertEquals(3L, result.validEntries());
        assertEquals(2L, result.malformedLines());

        assertEquals(1L, result.count(LogLevel.INFO));
        assertEquals(1L, result.count(LogLevel.ERROR));
        assertEquals(1L, result.count(LogLevel.WARN));

        assertArrayEquals(originalBytes, Files.readAllBytes(file));
    }

    @Test
    void shouldRejectRealFileWithInvalidUtf8() throws IOException {

        final Path file = temporaryDirectory.resolve("invalid-encoding.log");

        Files.write(file, new byte[]{(byte) 0xC3, (byte) 0x28});

        final AnalyzeLogsService service = new AnalyzeLogsService(new FileLogSource(), parser);

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class, () -> service.analyze(file));

        assertTrue(exception.getCause() instanceof IOException);
    }

    @Test
    void shouldRejectRealFileWithOversizedPhysicalLine() throws IOException {

        final Path file = temporaryDirectory.resolve("oversized-line.log");

        Files.writeString(file, "A".repeat(16_385), StandardCharsets.UTF_8);

        final AnalyzeLogsService service = new AnalyzeLogsService(new FileLogSource(), parser);

        final LogAnalysisException exception = assertThrows(LogAnalysisException.class, () -> service.analyze(file));

        assertTrue(exception.getCause() instanceof InputResourceLimitException);
    }

    private AnalyzeLogsService service(final TestReader reader) {

        return new AnalyzeLogsService(path -> reader, parser);
    }

    /**
     * Deterministic test double for incremental reading and closure.
     */
    private static final class TestReader implements LogLineReader {

        private final List<RawLogLine> lines;

        private int position;

        private int readCalls;

        private int closeCalls;

        private int failAtReadCall = -1;

        private IOException readFailure;

        private IOException closeFailure;

        private boolean overrideReadResult;

        private Optional<RawLogLine> overriddenReadResult = Optional.empty();

        private TestReader(final List<RawLogLine> lines) {

            this.lines = List.copyOf(lines);
        }

        @Override
        public Optional<RawLogLine> readNext() throws IOException {

            readCalls++;

            if (readFailure != null && readCalls == failAtReadCall) {
                throw readFailure;
            }

            if (overrideReadResult) {
                return overriddenReadResult;
            }

            if (position >= lines.size()) {
                return Optional.empty();
            }

            final RawLogLine line = lines.get(position);
            position++;
            return Optional.of(line);
        }

        @Override
        public void close() throws IOException {

            closeCalls++;

            if (closeFailure != null) {
                throw closeFailure;
            }
        }
    }
}
