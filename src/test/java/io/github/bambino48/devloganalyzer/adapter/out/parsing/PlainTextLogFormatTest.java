package io.github.bambino48.devloganalyzer.adapter.out.parsing;

import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the initial structured plain-text log format.
 */
class PlainTextLogFormatTest {

    private static final String TIMESTAMP = "2026-12-17 10:30:00";

    private static final String PREFIX = TIMESTAMP + " INFO ";

    private static final LocalDateTime EXPECTED_TIMESTAMP = LocalDateTime.of(2026, 12, 17, 10, 30, 0);

    private static final int MAX_LINE_LENGTH = 16_384;

    @Test
    void shouldExtractCanonicalFields() {
        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(PREFIX + "Application started")
                .orElseThrow();

        assertEquals(EXPECTED_TIMESTAMP, fields.timestamp());
        assertEquals(LogLevel.INFO, fields.level());
        assertEquals("Application started", fields.message());
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    void shouldAcceptEveryCanonicalSeverity(final LogLevel level) {
        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(TIMESTAMP + " " + level.name() + " Message")
                .orElseThrow();

        assertEquals(level, fields.level());
    }

    @ParameterizedTest
    @MethodSource("caseInsensitiveSeverities")
    void shouldRecognizeSeverityIndependentlyOfCase(final String token, final LogLevel expectedLevel) {

        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(TIMESTAMP + " " + token + " Message")
                .orElseThrow();

        assertEquals(expectedLevel, fields.level());
    }

    static Stream<Arguments> caseInsensitiveSeverities() {
        return Stream.of(Arguments.of("trace", LogLevel.TRACE), Arguments.of("debug", LogLevel.DEBUG),
                Arguments.of("info", LogLevel.INFO), Arguments.of("warn", LogLevel.WARN),
                Arguments.of("error", LogLevel.ERROR), Arguments.of("fatal", LogLevel.FATAL),
                Arguments.of("TrAcE", LogLevel.TRACE), Arguments.of("DeBuG", LogLevel.DEBUG),
                Arguments.of("InFo", LogLevel.INFO), Arguments.of("WaRn", LogLevel.WARN),
                Arguments.of("ErRoR", LogLevel.ERROR), Arguments.of("FaTaL", LogLevel.FATAL));
    }

    @ParameterizedTest
    @MethodSource("validSeparators")
    void shouldAcceptSupportedStructuralSeparators(final String line, final String expectedMessage) {

        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(line).orElseThrow();

        assertEquals(EXPECTED_TIMESTAMP, fields.timestamp());
        assertEquals(LogLevel.INFO, fields.level());
        assertEquals(expectedMessage, fields.message());
    }

    static Stream<Arguments> validSeparators() {
        return Stream.of(Arguments.of(TIMESTAMP + " INFO Message", "Message"),
                Arguments.of(TIMESTAMP + "  INFO Message", "Message"),
                Arguments.of(TIMESTAMP + " INFO   Message", "Message"),
                Arguments.of(TIMESTAMP + "   INFO    Message", "Message"),
                Arguments.of(TIMESTAMP + " INFO Message  ", "Message  "),
                Arguments.of(TIMESTAMP + " INFO First  second", "First  second"),
                Arguments.of(TIMESTAMP + " INFO First\tsecond", "First\tsecond"));
    }

    @ParameterizedTest
    @MethodSource("validTimestamps")
    void shouldAcceptValidCalendarTimestamps(final String timestamp, final LocalDateTime expectedTimestamp) {

        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(timestamp + " INFO Message").orElseThrow();

        assertEquals(expectedTimestamp, fields.timestamp());
    }

    static Stream<Arguments> validTimestamps() {
        return Stream.of(Arguments.of("2024-02-29 00:00:00", LocalDateTime.of(2024, 2, 29, 0, 0, 0)),
                Arguments.of("2026-12-31 23:59:59", LocalDateTime.of(2026, 12, 31, 23, 59, 59)),
                Arguments.of("2000-02-29 12:30:45", LocalDateTime.of(2000, 2, 29, 12, 30, 45)),
                Arguments.of("0001-01-01 00:00:00", LocalDateTime.of(1, 1, 1, 0, 0, 0)),
                Arguments.of("9999-12-31 23:59:59", LocalDateTime.of(9999, 12, 31, 23, 59, 59)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026-02-29 10:30:00", "2026-02-30 10:30:00", "1900-02-29 10:30:00", "2026-04-31 10:30:00",
            "2026-00-17 10:30:00", "2026-13-17 10:30:00", "2026-12-00 10:30:00", "2026-12-32 10:30:00",
            "2026-12-17 24:00:00", "2026-12-17 25:30:00", "2026-12-17 10:60:00", "2026-12-17 10:30:60"})
    void shouldRejectInvalidCalendarTimestamps(final String timestamp) {
        assertTrue(PlainTextLogFormat.extract(timestamp + " INFO Message").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026/12-17 10:30:00", "2026-12/17 10:30:00", "2026-12-17T10:30:00", "2026-12-17\t10:30:00",
            "2026-12-17  10:30:00", "2026-12-17 10-30:00", "2026-12-17 10:30-00", "/026-12-17 10:30:00",
            ":026-12-17 10:30:00", "A026-12-17 10:30:00", "\uFF122026-12-17 10:30:00", "2026-1-17 10:30:00",
            "2026-12-7 10:30:00", "2026-12-17 1:30:00", "2026-12-17 10:3:00", "2026-12-17 10:30:0",
            "2026-12-17 10:30:00.123", "2026-12-17 10:30:00Z", "2026-12-17 10:30:00+01:00", " 2026-12-17 10:30:00",
            "+2026-12-17 10:30:00"})
    void shouldRejectUnsupportedTimestampStructures(final String timestamp) {

        assertTrue(PlainTextLogFormat.extract(timestamp + " INFO Message").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"NOTICE", "CRITICAL", "WARNING", "UNKNOWN", "INFORMATION", "1", "INFO!", "IN FO", "INFO\t",
            "\u0130NFO", "\uFF29NFO"})
    void shouldRejectUnsupportedSeverityTokens(final String token) {
        assertTrue(PlainTextLogFormat.extract(TIMESTAMP + " " + token + " Message").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "INFO", "Application started", "2026-12-17 10:30:00",
            "2026-12-17 10:30:00 INFO", "2026-12-17 10:30:00 INFO ", "2026-12-17 10:30:00 INFO  ",
            "2026-12-17 10:30:00 INFO\tMessage", "2026-12-17 10:30:00\tINFO Message", "2026-12-17 10:30:00INFO Message",
            "2026-12-17 10:30:00       ", "2026-12-17 10:30:00 INVALID", "2026-12-17 10:30:00 INFO \t",
            "2026-12-17 10:30:00 INFO \u2003", "2026-12-17 10:30:00 INFO First\nSecond",
            "2026-12-17 10:30:00 INFO First\rSecond", "2026-12-17 10:30:00 INFO First\r\nSecond",
            "    at example.Application.main(Application.java:10)", "{\"level\":\"INFO\",\"message\":\"Started\"}",
            "<34>Dec 17 10:30:00 application started", "\uFEFF2026-12-17 10:30:00 INFO Message"})
    void shouldRejectMalformedPhysicalLines(final String line) {
        assertTrue(PlainTextLogFormat.extract(line).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "Application started", "First  second   third", "First\tsecond",
            "Message with trailing spaces  ", "Application d\u00E9marr\u00E9e", "\u65E5\u672C\u8A9E",
            "\uD83D\uDE80 Deployment completed", "Message\uFEFFcontent"})
    void shouldPreserveMessageContent(final String message) {
        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(PREFIX + message).orElseThrow();

        assertEquals(message, fields.message());
    }

    @Test
    void shouldAcceptMaximumSupportedLineLength() {
        final String message = "A".repeat(MAX_LINE_LENGTH - PREFIX.length());

        final String line = PREFIX + message;

        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(line).orElseThrow();

        assertEquals(MAX_LINE_LENGTH, line.length());
        assertEquals(message, fields.message());
    }

    @Test
    void shouldRejectOversizedInputAsPreconditionFailure() {
        final String line = "A".repeat(MAX_LINE_LENGTH + 1);

        final IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> PlainTextLogFormat.extract(line));

        assertEquals("Log text exceeds the supported line length.", exception.getMessage());
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectNullInputAsPreconditionFailure(final String line) {
        final NullPointerException exception = assertThrows(NullPointerException.class,
                () -> PlainTextLogFormat.extract(line));

        assertEquals("Log text must not be null.", exception.getMessage());
    }

    @Test
    void shouldRejectLongUnsupportedSeverityWithoutFallback() {
        final String token = "A".repeat(10_000);

        final Optional<PlainTextLogFormat.Fields> result = PlainTextLogFormat
                .extract(TIMESTAMP + " " + token + " Message");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotExposeMessageInDiagnosticRepresentation() {
        final String message = "synthetic-secret-value";

        final PlainTextLogFormat.Fields fields = PlainTextLogFormat.extract(PREFIX + message).orElseThrow();

        final String diagnostic = fields.toString();

        assertFalse(diagnostic.contains(message));
        assertTrue(diagnostic.contains("message=<redacted>"));
        assertTrue(diagnostic.contains("INFO"));
    }

    @Test
    void shouldProduceEquivalentImmutableFieldValues() {
        final PlainTextLogFormat.Fields first = PlainTextLogFormat.extract(PREFIX + "Message").orElseThrow();

        final PlainTextLogFormat.Fields second = PlainTextLogFormat.extract(PREFIX + "Message").orElseThrow();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
