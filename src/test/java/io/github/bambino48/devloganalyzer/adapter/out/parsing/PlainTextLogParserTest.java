package io.github.bambino48.devloganalyzer.adapter.out.parsing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.bambino48.devloganalyzer.application.model.ParseResult;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.out.LogParser;
import io.github.bambino48.devloganalyzer.domain.model.LogEntry;
import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

final class PlainTextLogParserTest {

    private static final String TIMESTAMP = "2026-12-17 14:30:00";

    private static final LocalDateTime EXPECTED_TIMESTAMP = LocalDateTime.of(2026, 12, 17, 14, 30, 0);

    private static final String PREFIX = TIMESTAMP + " INFO ";

    private static final int MAX_LINE_LENGTH = 16_384;

    private final LogParser parser = new PlainTextLogParser();

    @Test
    void parsesCanonicalLogEntry() {
        final RawLogLine line = new RawLogLine(42, TIMESTAMP + " ERROR Database connection failed");

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        final LogEntry expected = new LogEntry(42, EXPECTED_TIMESTAMP, LogLevel.ERROR, "Database connection failed");

        assertEquals(expected, result.entry());
        assertEquals(42L, result.lineNumber());
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    void parsesEverySupportedLogLevel(final LogLevel level) {
        final RawLogLine line = new RawLogLine(1, TIMESTAMP + " " + level.name() + " Synthetic event");

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(level, result.entry().level());
        assertEquals(EXPECTED_TIMESTAMP, result.entry().timestamp());
        assertEquals("Synthetic event", result.entry().message());
    }

    @ParameterizedTest
    @ValueSource(strings = {"info", "Info", "iNfO", "INFO"})
    void parsesCaseInsensitiveLogLevels(final String token) {
        final RawLogLine line = new RawLogLine(7, TIMESTAMP + " " + token + " Synthetic event");

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(LogLevel.INFO, result.entry().level());
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 42L, 2_147_483_648L, Long.MAX_VALUE})
    void preservesPhysicalLineNumber(final long lineNumber) {
        final RawLogLine line = new RawLogLine(lineNumber, PREFIX + "Synthetic event");

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(lineNumber, result.lineNumber());
        assertEquals(lineNumber, result.entry().lineNumber());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Synthetic event", "Multiple   internal spaces", "Message with trailing spaces   ",
            "Message\twith\ttabs", "Unicode message: caf\u00E9", "Unicode message: \uD83D\uDE80",
            "Embedded BOM: \uFEFF", "Control character: \u001B[31m"})
    void preservesExtractedMessage(final String message) {
        final RawLogLine line = new RawLogLine(3, PREFIX + message);

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(message, result.entry().message());
    }

    @Test
    void acceptsSupportedFieldSeparators() {
        final RawLogLine line = new RawLogLine(5, TIMESTAMP + "   WARN    Synthetic warning");

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(LogLevel.WARN, result.entry().level());
        assertEquals("Synthetic warning", result.entry().message());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "Invalid log line", "2026-02-30 14:30:00 INFO Invalid date",
            "2026-12-17 25:30:00 INFO Invalid time", "2026-12-17 14:30:00 NOTICE Unsupported level",
            "2026-12-17 14:30:00 INFO", "2026-12-17 14:30:00 INFO   ", "2026-12-17T14:30:00 INFO Unsupported timestamp",
            "2026-12-17 14:30:00.123 INFO Unsupported precision", "2026-12-17 14:30:00Z INFO Unsupported offset",
            " 2026-12-17 14:30:00 INFO Leading whitespace", "{\"level\":\"INFO\",\"message\":\"Synthetic event\"}",
            "Dec 17 14:30:00 host application: Synthetic event",
            "\tat example.SyntheticService.execute(SyntheticService.java:42)", "2026-12-17 14:30:00 INFO First\nSecond",
            "2026-12-17 14:30:00 INFO First\rSecond"})
    void returnsMalformedForUnsupportedContent(final String content) {
        final RawLogLine line = new RawLogLine(17, content);

        final ParseResult.Malformed result = assertInstanceOf(ParseResult.Malformed.class, parser.parse(line));

        assertEquals(17L, result.lineNumber());
        assertEquals(new ParseResult.Malformed(17), result);
    }

    @Test
    void preservesLargeMalformedLineNumber() {
        final RawLogLine line = new RawLogLine(Long.MAX_VALUE, "Malformed synthetic content");

        final ParseResult.Malformed result = assertInstanceOf(ParseResult.Malformed.class, parser.parse(line));

        assertEquals(Long.MAX_VALUE, result.lineNumber());
    }

    @Test
    void acceptsMaximumSupportedLineLength() {
        final String message = "x".repeat(MAX_LINE_LENGTH - PREFIX.length());

        final RawLogLine line = new RawLogLine(10, PREFIX + message);

        assertEquals(MAX_LINE_LENGTH, line.content().length());

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(message, result.entry().message());
    }

    @Test
    void propagatesResourceLimitViolation() {
        final String message = "x".repeat(MAX_LINE_LENGTH - PREFIX.length() + 1);

        final RawLogLine line = new RawLogLine(11, PREFIX + message);

        assertThrows(IllegalArgumentException.class, () -> parser.parse(line));
    }

    @Test
    void rejectsOversizedMalformedContentAsFatal() {
        final RawLogLine line = new RawLogLine(12, "x".repeat(MAX_LINE_LENGTH + 1));

        assertThrows(IllegalArgumentException.class, () -> parser.parse(line));
    }

    @ParameterizedTest
    @NullSource
    void rejectsNullInput(final RawLogLine line) {
        final NullPointerException exception = assertThrows(NullPointerException.class, () -> parser.parse(line));

        assertEquals("Log line must not be null.", exception.getMessage());
    }

    @Test
    void doesNotExposeValidMessageInDiagnostics() {
        final String sensitiveMarker = "SYNTHETIC_SENSITIVE_MARKER";

        final RawLogLine line = new RawLogLine(13, PREFIX + sensitiveMarker);

        final ParseResult.Valid result = assertInstanceOf(ParseResult.Valid.class, parser.parse(line));

        assertEquals(sensitiveMarker, result.entry().message());

        assertFalse(result.toString().contains(sensitiveMarker));
        assertFalse(result.entry().toString().contains(sensitiveMarker));
    }

    @Test
    void doesNotExposeMalformedContentInDiagnostics() {
        final String sensitiveMarker = "SYNTHETIC_MALFORMED_SECRET";

        final RawLogLine line = new RawLogLine(14, sensitiveMarker);

        final ParseResult.Malformed result = assertInstanceOf(ParseResult.Malformed.class, parser.parse(line));

        assertEquals(14L, result.lineNumber());
        assertFalse(result.toString().contains(sensitiveMarker));
    }

    @Test
    void doesNotExposeOversizedContentInExceptionMessage() {
        final String sensitiveMarker = "SYNTHETIC_OVERSIZED_SECRET";

        final String content = sensitiveMarker + "x".repeat(MAX_LINE_LENGTH);

        final RawLogLine line = new RawLogLine(15, content);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> parser.parse(line));

        assertFalse(exception.getMessage().contains(sensitiveMarker));
    }

    @Test
    void processesSuccessiveLinesIndependently() {
        final ParseResult.Valid first = assertInstanceOf(ParseResult.Valid.class,
                parser.parse(new RawLogLine(1, PREFIX + "First event")));

        final ParseResult.Malformed second = assertInstanceOf(ParseResult.Malformed.class,
                parser.parse(new RawLogLine(2, "Malformed event")));

        final ParseResult.Valid third = assertInstanceOf(ParseResult.Valid.class,
                parser.parse(new RawLogLine(3, TIMESTAMP + " ERROR Third event")));

        assertEquals(1L, first.lineNumber());
        assertEquals("First event", first.entry().message());

        assertEquals(2L, second.lineNumber());

        assertEquals(3L, third.lineNumber());
        assertEquals(LogLevel.ERROR, third.entry().level());
        assertEquals("Third event", third.entry().message());
    }

    @Test
    void producesDeterministicResults() {
        final RawLogLine valid = new RawLogLine(21, PREFIX + "Deterministic event");

        final RawLogLine malformed = new RawLogLine(22, "Malformed deterministic event");

        assertEquals(parser.parse(valid), parser.parse(valid));
        assertEquals(parser.parse(malformed), parser.parse(malformed));
    }
}
