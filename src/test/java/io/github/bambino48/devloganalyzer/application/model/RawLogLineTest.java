
package io.github.bambino48.devloganalyzer.application.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Raw log line application contract")
class RawLogLineTest {

    private static final String CONTENT = "2026-01-15 10:30:45 INFO Synthetic event";

    @Test
    @DisplayName("Should preserve the original line number and content")
    void shouldPreserveOriginalLineComponents() {

        RawLogLine line = new RawLogLine(42L, CONTENT);

        assertAll(() -> assertEquals(42L, line.lineNumber()), () -> assertEquals(CONTENT, line.content()));
    }

    @ParameterizedTest
    @ValueSource(longs = {1L, Long.MAX_VALUE})
    @DisplayName("Should accept positive line number boundaries")
    void shouldAcceptPositiveLineNumberBoundaries(long lineNumber) {

        RawLogLine line = new RawLogLine(lineNumber, CONTENT);

        assertEquals(lineNumber, line.lineNumber());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L, Long.MIN_VALUE})
    @DisplayName("Should reject non-positive line numbers")
    void shouldRejectNonPositiveLineNumbers(long lineNumber) {

        assertThrows(IllegalArgumentException.class, () -> new RawLogLine(lineNumber, CONTENT));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject null raw content")
    void shouldRejectNullContent(String content) {

        assertThrows(NullPointerException.class, () -> new RawLogLine(1L, content));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   ", "\t", "\t  "})
    @DisplayName("Should accept empty and blank raw content")
    void shouldAcceptEmptyAndBlankContent(String content) {

        RawLogLine line = new RawLogLine(1L, content);

        assertEquals(content, line.content());
    }

    @Test
    @DisplayName("Should preserve leading and trailing whitespace")
    void shouldPreserveOriginalWhitespace() {

        String originalContent = "  INFO Synthetic event  ";

        RawLogLine line = new RawLogLine(1L, originalContent);

        assertEquals(originalContent, line.content());
    }

    @Test
    @DisplayName("Should preserve untrusted control characters")
    void shouldPreserveUntrustedControlCharacters() {

        String originalContent = "Synthetic\tcontent\033[31m\000";

        RawLogLine line = new RawLogLine(1L, originalContent);

        assertEquals(originalContent, line.content());
    }

    @Test
    @DisplayName("Should preserve Unicode content")
    void shouldPreserveUnicodeContent() {

        String originalContent = "Événement système — 日本語 — \uD83D\uDE80";

        RawLogLine line = new RawLogLine(1L, originalContent);

        assertEquals(originalContent, line.content());
    }

    @Test
    @DisplayName("Should hide raw content in diagnostic output")
    void shouldHideRawContentInDiagnosticOutput() {

        String privateContent = "SYNTHETIC_PRIVATE_CONTENT_FOR_TESTING";

        RawLogLine line = new RawLogLine(42L, privateContent);

        String diagnostic = line.toString();

        assertAll(() -> assertFalse(diagnostic.contains(privateContent)),
                () -> assertTrue(diagnostic.contains("[REDACTED]")),
                () -> assertTrue(diagnostic.contains("lineNumber=42")));
    }
}
