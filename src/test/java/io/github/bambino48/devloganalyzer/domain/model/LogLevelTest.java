package io.github.bambino48.devloganalyzer.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Log level contract")
class LogLevelTest {

    @Test
    @DisplayName("Should expose exactly the six supported severity levels")
    void shouldExposeSupportedSeverityLevels() {

        EnumSet<LogLevel> expectedLevels = EnumSet.of(LogLevel.TRACE, LogLevel.DEBUG, LogLevel.INFO, LogLevel.WARN,
                LogLevel.ERROR, LogLevel.FATAL);

        EnumSet<LogLevel> actualLevels = EnumSet.allOf(LogLevel.class);

        assertEquals(expectedLevels, actualLevels);
    }

    @ParameterizedTest
    @CsvSource({"TRACE, 10", "DEBUG, 20", "INFO, 30", "WARN, 40", "ERROR, 50", "FATAL, 60"})
    @DisplayName("Should expose the expected explicit severity")
    void shouldExposeExpectedSeverity(LogLevel level, int expectedSeverity) {

        assertEquals(expectedSeverity, level.severity());
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    @DisplayName("Should compare every severity against every supported threshold")
    void shouldCompareEverySeverityAgainstEveryThreshold(LogLevel level) {

        for (LogLevel threshold : LogLevel.values()) {

            boolean expected = expectedSeverity(level) >= expectedSeverity(threshold);

            assertEquals(expected, level.isAtLeast(threshold));
        }
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    @DisplayName("Should compare every severity using strict ordering")
    void shouldCompareEverySeverityUsingStrictOrdering(LogLevel level) {

        for (LogLevel other : LogLevel.values()) {

            boolean expected = expectedSeverity(level) > expectedSeverity(other);

            assertEquals(expected, level.isMoreSevereThan(other));
        }
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null minimum severity")
    void shouldRejectNullMinimumSeverity(LogLevel minimum) {

        assertThrows(NullPointerException.class, () -> LogLevel.INFO.isAtLeast(minimum));
    }

    @ParameterizedTest
    @NullSource
    @DisplayName("Should reject a null compared severity")
    void shouldRejectNullComparedSeverity(LogLevel other) {

        assertThrows(NullPointerException.class, () -> LogLevel.INFO.isMoreSevereThan(other));
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    @DisplayName("Should resolve every canonical severity token")
    void shouldResolveEveryCanonicalSeverityToken(LogLevel level) {

        assertEquals(Optional.of(level), LogLevel.fromToken(level.name()));
    }

    @ParameterizedTest
    @CsvSource({"trace, TRACE", "debug, DEBUG", "info, INFO", "warn, WARN", "error, ERROR", "fatal, FATAL"})
    @DisplayName("Should resolve lowercase severity tokens")
    void shouldResolveLowercaseSeverityTokens(String token, LogLevel expected) {

        assertEquals(Optional.of(expected), LogLevel.fromToken(token));
    }

    @ParameterizedTest
    @CsvSource({"TrAcE, TRACE", "DeBuG, DEBUG", "InFo, INFO", "WaRn, WARN", "ErRoR, ERROR", "FaTaL, FATAL"})
    @DisplayName("Should resolve mixed-case severity tokens")
    void shouldResolveMixedCaseSeverityTokens(String token, LogLevel expected) {

        assertEquals(Optional.of(expected), LogLevel.fromToken(token));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @DisplayName("Should reject null and empty severity tokens")
    void shouldRejectNullAndEmptySeverityTokens(String token) {

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I", "ERR", "UNKNOWN", "WARNING", "CRITICAL", "NOTICE", "OFF", "ALL"})
    @DisplayName("Should reject unsupported severity tokens")
    void shouldRejectUnsupportedSeverityTokens(String token) {

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"NONE", "ALERT", "PANIC", "EVENT"})
    @DisplayName("Should reject unknown alphabetic tokens of supported length")
    void shouldRejectUnknownAlphabeticTokens(String token) {

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {" INFO", "INFO ", " INFO ", "IN FO", "\tINFO", "INFO\n", "INFO\r", "INFO\u0000"})
    @DisplayName("Should reject whitespace and control characters")
    void shouldRejectWhitespaceAndControlCharacters(String token) {

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"INF0", "ERR0R", "WARN!", "[INFO]", "INFO_", "DE-BG", "INFO1"})
    @DisplayName("Should reject numeric and punctuation characters")
    void shouldRejectNumericAndPunctuationCharacters(String token) {

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"\u0131NFO", "\u0130NFO", "\uFF29NFO", "INF\u039F", "D\u00C9BUG"})
    @DisplayName("Should reject non-ASCII severity tokens")
    void shouldRejectNonAsciiSeverityTokens(String token) {

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    @Test
    @DisplayName("Should reject an excessively long severity token")
    void shouldRejectExcessivelyLongSeverityToken() {

        String token = "A".repeat(16_384);

        assertTrue(LogLevel.fromToken(token).isEmpty());
    }

    private static int expectedSeverity(LogLevel level) {

        return switch (level) {
            case TRACE -> 10;
            case DEBUG -> 20;
            case INFO -> 30;
            case WARN -> 40;
            case ERROR -> 50;
            case FATAL -> 60;
        };
    }
}
