
package io.github.bambino48.devloganalyzer.domain.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Log entry domain contract")
class LogEntryTest {

    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 1, 15, 10, 30, 45);

    private static final String MESSAGE = "Synthetic application event";

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    @DisplayName("Should preserve valid entry components for every severity")
    void shouldPreserveValidEntryComponents(LogLevel level) {

        LogEntry entry = new LogEntry(42L, TIMESTAMP, level, MESSAGE);

        assertAll(() -> assertEquals(42L, entry.lineNumber()), () -> assertEquals(TIMESTAMP, entry.timestamp()),
                () -> assertEquals(level, entry.level()), () -> assertEquals(MESSAGE, entry.message()));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, Long.MAX_VALUE})
    @DisplayName("Should accept positive line number boundaries")
    void shouldAcceptPositiveLineNumberBoundaries(long lineNumber) {

        LogEntry entry = new LogEntry(lineNumber, TIMESTAMP, LogLevel.INFO, MESSAGE);

        assertEquals(lineNumber, entry.lineNumber());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, Long.MIN_VALUE})
    @DisplayName("Should reject non-positive line numbers")
    void shouldRejectNonPositiveLineNumbers(long lineNumber) {

        assertThrows(IllegalArgumentException.class, () -> new LogEntry(lineNumber, TIMESTAMP, LogLevel.INFO, MESSAGE));
    }

    @Test
    @DisplayName("Should reject a null timestamp")
    void shouldRejectNullTimestamp() {

        assertThrows(NullPointerException.class, () -> new LogEntry(1L, null, LogLevel.INFO, MESSAGE));
    }

    @Test
    @DisplayName("Should reject a null severity")
    void shouldRejectNullSeverity() {

        assertThrows(NullPointerException.class, () -> new LogEntry(1L, TIMESTAMP, null, MESSAGE));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null message")
    void shouldRejectNullMessage(String message) {

        assertThrows(NullPointerException.class, () -> new LogEntry(1L, TIMESTAMP, LogLevel.INFO, message));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "\t", "\n", "\r\n"})
    @DisplayName("Should reject empty or blank messages")
    void shouldRejectBlankMessages(String message) {

        assertThrows(IllegalArgumentException.class, () -> new LogEntry(1L, TIMESTAMP, LogLevel.INFO, message));
    }

    @Test
    @DisplayName("Should preserve meaningful message whitespace")
    void shouldPreserveMeaningfulMessageWhitespace() {

        String originalMessage = "  Synthetic event with internal spaces  ";

        LogEntry entry = new LogEntry(1L, TIMESTAMP, LogLevel.INFO, originalMessage);

        assertEquals(originalMessage, entry.message());
    }

    @Test
    @DisplayName("Should hide raw message content in diagnostic output")
    void shouldHideRawMessageInDiagnosticOutput() {

        String sensitiveMessage = "SYNTHETIC_PRIVATE_MESSAGE_FOR_TESTING";

        LogEntry entry = new LogEntry(42L, TIMESTAMP, LogLevel.ERROR, sensitiveMessage);

        String diagnostic = entry.toString();

        assertAll(() -> assertFalse(diagnostic.contains(sensitiveMessage)),
                () -> assertTrue(diagnostic.contains("[REDACTED]")),
                () -> assertTrue(diagnostic.contains("lineNumber=42")),
                () -> assertTrue(diagnostic.contains("level=ERROR")));
    }

    @Test
    @DisplayName("Should preserve Unicode message content")
    void shouldPreserveUnicodeMessageContent() {

        String unicodeMessage = "Événement système — 日本語 — \uD83D\uDE80";

        LogEntry entry = new LogEntry(1L, TIMESTAMP, LogLevel.INFO, unicodeMessage);

        assertEquals(unicodeMessage, entry.message());
    }
}
