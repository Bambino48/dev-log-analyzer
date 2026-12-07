
package io.github.bambino48.devloganalyzer.application.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.bambino48.devloganalyzer.domain.model.LogEntry;
import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

@DisplayName("Parse result application contract")
class ParseResultTest {

    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 1, 15, 10, 30, 45);

    private static final String MESSAGE = "Synthetic application event";

    @Test
    @DisplayName("Should preserve the original valid log entry")
    void shouldPreserveOriginalValidLogEntry() {

        LogEntry entry = new LogEntry(42L, TIMESTAMP, LogLevel.INFO, MESSAGE);

        ParseResult.Valid result = new ParseResult.Valid(entry);

        assertAll(() -> assertSame(entry, result.entry()), () -> assertEquals(42L, result.lineNumber()));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, Long.MAX_VALUE})
    @DisplayName("Should delegate valid result line numbers to the log entry")
    void shouldDelegateValidResultLineNumber(long lineNumber) {

        LogEntry entry = new LogEntry(lineNumber, TIMESTAMP, LogLevel.INFO, MESSAGE);

        ParseResult result = new ParseResult.Valid(entry);

        assertEquals(lineNumber, result.lineNumber());
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null log entry")
    void shouldRejectNullLogEntry(LogEntry entry) {

        assertThrows(NullPointerException.class, () -> new ParseResult.Valid(entry));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, 42L, Long.MAX_VALUE})
    @DisplayName("Should preserve positive malformed line numbers")
    void shouldPreservePositiveMalformedLineNumbers(long lineNumber) {

        ParseResult result = new ParseResult.Malformed(lineNumber);

        assertEquals(lineNumber, result.lineNumber());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, Long.MIN_VALUE})
    @DisplayName("Should reject non-positive malformed line numbers")
    void shouldRejectNonPositiveMalformedLineNumbers(long lineNumber) {

        assertThrows(IllegalArgumentException.class, () -> new ParseResult.Malformed(lineNumber));
    }

    @Test
    @DisplayName("Should hide raw log messages in valid result diagnostics")
    void shouldHideRawMessageInValidResultDiagnostics() {

        String privateMessage = "SYNTHETIC_PRIVATE_MESSAGE_FOR_TESTING";

        LogEntry entry = new LogEntry(42L, TIMESTAMP, LogLevel.ERROR, privateMessage);

        ParseResult.Valid result = new ParseResult.Valid(entry);

        String diagnostic = result.toString();

        assertAll(() -> assertFalse(diagnostic.contains(privateMessage)),
                () -> assertTrue(diagnostic.contains("[REDACTED]")),
                () -> assertTrue(diagnostic.contains("lineNumber=42")));
    }
}
