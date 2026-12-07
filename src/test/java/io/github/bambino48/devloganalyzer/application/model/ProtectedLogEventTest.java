
package io.github.bambino48.devloganalyzer.application.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import io.github.bambino48.devloganalyzer.domain.model.LogLevel;

@DisplayName("Protected log event application contract")
class ProtectedLogEventTest {

    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 1, 15, 10, 30, 45);

    private static final String MESSAGE = "Synthetic protected event";

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    @DisplayName("Should preserve valid event components for every severity")
    void shouldPreserveValidEventComponents(LogLevel level) {

        ProtectedLogEvent event = new ProtectedLogEvent(42L, TIMESTAMP, level, MESSAGE);

        assertAll(() -> assertEquals(42L, event.lineNumber()), () -> assertEquals(TIMESTAMP, event.timestamp()),
                () -> assertEquals(level, event.level()), () -> assertEquals(MESSAGE, event.message()));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, Long.MAX_VALUE})
    @DisplayName("Should accept positive line number boundaries")
    void shouldAcceptPositiveLineNumberBoundaries(long lineNumber) {

        ProtectedLogEvent event = new ProtectedLogEvent(lineNumber, TIMESTAMP, LogLevel.INFO, MESSAGE);

        assertEquals(lineNumber, event.lineNumber());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, Long.MIN_VALUE})
    @DisplayName("Should reject non-positive line numbers")
    void shouldRejectNonPositiveLineNumbers(long lineNumber) {

        assertThrows(IllegalArgumentException.class,
                () -> new ProtectedLogEvent(lineNumber, TIMESTAMP, LogLevel.INFO, MESSAGE));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null timestamp")
    void shouldRejectNullTimestamp(LocalDateTime timestamp) {

        assertThrows(NullPointerException.class, () -> new ProtectedLogEvent(1L, timestamp, LogLevel.INFO, MESSAGE));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null severity")
    void shouldRejectNullSeverity(LogLevel level) {

        assertThrows(NullPointerException.class, () -> new ProtectedLogEvent(1L, TIMESTAMP, level, MESSAGE));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null protected message")
    void shouldRejectNullProtectedMessage(String message) {

        assertThrows(NullPointerException.class, () -> new ProtectedLogEvent(1L, TIMESTAMP, LogLevel.INFO, message));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    @DisplayName("Should accept empty and space-only protected messages")
    void shouldAcceptEmptyAndSpaceOnlyMessages(String message) {

        ProtectedLogEvent event = new ProtectedLogEvent(1L, TIMESTAMP, LogLevel.INFO, message);

        assertEquals(message, event.message());
    }

    @Test
    @DisplayName("Should preserve valid Unicode message content")
    void shouldPreserveUnicodeMessageContent() {

        String unicodeMessage = "Événement système — 日本語 — \uD83D\uDE80";

        ProtectedLogEvent event = new ProtectedLogEvent(1L, TIMESTAMP, LogLevel.INFO, unicodeMessage);

        assertEquals(unicodeMessage, event.message());
    }

    @ParameterizedTest(name = "Should reject ISO control code point {0}")
    @MethodSource("isoControlCodePoints")
    void shouldRejectEveryIsoControlCodePoint(int codePoint) {

        String unsafeMessage = "Synthetic prefix" + Character.toString(codePoint) + "Synthetic suffix";

        assertThrows(IllegalArgumentException.class,
                () -> new ProtectedLogEvent(1L, TIMESTAMP, LogLevel.INFO, unsafeMessage));
    }

    private static IntStream isoControlCodePoints() {

        return IntStream.concat(IntStream.rangeClosed(0x0000, 0x001F), IntStream.rangeClosed(0x007F, 0x009F));
    }

    @ParameterizedTest
    @ValueSource(strings = {"\033[31mSynthetic message", "Synthetic\r\nsecond line", "Synthetic\000message", "\033[2J"})
    @DisplayName("Should reject messages containing control sequences")
    void shouldRejectMessagesContainingControlSequences(String message) {

        assertThrows(IllegalArgumentException.class,
                () -> new ProtectedLogEvent(1L, TIMESTAMP, LogLevel.INFO, message));
    }

    @ParameterizedTest(name = "Should accept boundary code point {0}")
    @ValueSource(ints = {0x0020, 0x007E, 0x00A0})
    void shouldAcceptNonControlBoundaryCodePoints(int codePoint) {

        String message = Character.toString(codePoint);

        ProtectedLogEvent event = new ProtectedLogEvent(1L, TIMESTAMP, LogLevel.INFO, message);

        assertEquals(message, event.message());
    }

    @Test
    @DisplayName("Should hide protected message content in diagnostics")
    void shouldHideProtectedMessageInDiagnostics() {

        String privateMessage = "SYNTHETIC_PROTECTED_CONTENT_FOR_TESTING";

        ProtectedLogEvent event = new ProtectedLogEvent(42L, TIMESTAMP, LogLevel.ERROR, privateMessage);

        String diagnostic = event.toString();

        assertAll(() -> assertFalse(diagnostic.contains(privateMessage)),
                () -> assertTrue(diagnostic.contains("[REDACTED]")),
                () -> assertTrue(diagnostic.contains("lineNumber=42")),
                () -> assertTrue(diagnostic.contains("level=ERROR")));
    }
}
