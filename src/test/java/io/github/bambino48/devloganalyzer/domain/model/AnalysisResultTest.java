
package io.github.bambino48.devloganalyzer.domain.model;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Analysis result domain contract")
class AnalysisResultTest {

    private static final double RATE_TOLERANCE = 0.000001;

    @Test
    @DisplayName("Should preserve consistent analysis counters")
    void shouldPreserveConsistentAnalysisCounters() {

        AnalysisResult result = new AnalysisResult(10L, 8L, 2L,
                Map.of(LogLevel.INFO, 4L, LogLevel.WARN, 2L, LogLevel.ERROR, 1L, LogLevel.FATAL, 1L));

        assertAll(() -> assertEquals(10L, result.totalLines()), () -> assertEquals(8L, result.validEntries()),
                () -> assertEquals(2L, result.malformedLines()), () -> assertEquals(4L, result.count(LogLevel.INFO)),
                () -> assertEquals(2L, result.count(LogLevel.WARN)),
                () -> assertEquals(1L, result.count(LogLevel.ERROR)),
                () -> assertEquals(1L, result.count(LogLevel.FATAL)));
    }

    @Test
    @DisplayName("Should normalize missing severity counts to zero")
    void shouldNormalizeMissingSeverityCountsToZero() {

        AnalysisResult result = new AnalysisResult(5L, 5L, 0L, Map.of(LogLevel.INFO, 5L));

        assertAll(() -> assertEquals(6, result.severityCounts().size()),
                () -> assertEquals(0L, result.count(LogLevel.TRACE)),
                () -> assertEquals(0L, result.count(LogLevel.DEBUG)),
                () -> assertEquals(5L, result.count(LogLevel.INFO)),
                () -> assertEquals(0L, result.count(LogLevel.WARN)),
                () -> assertEquals(0L, result.count(LogLevel.ERROR)),
                () -> assertEquals(0L, result.count(LogLevel.FATAL)));
    }

    @Test
    @DisplayName("Should calculate severity rates using valid entries")
    void shouldCalculateSeverityRatesUsingValidEntries() {

        AnalysisResult result = new AnalysisResult(10L, 8L, 2L,
                Map.of(LogLevel.INFO, 4L, LogLevel.WARN, 2L, LogLevel.ERROR, 1L, LogLevel.FATAL, 1L));

        assertAll(() -> assertEquals(12.5, result.errorRate(), RATE_TOLERANCE),
                () -> assertEquals(25.0, result.warnRate(), RATE_TOLERANCE),
                () -> assertEquals(12.5, result.fatalRate(), RATE_TOLERANCE));
    }

    @Test
    @DisplayName("Should accept an empty analysis without invalid rates")
    void shouldAcceptEmptyAnalysis() {

        AnalysisResult result = new AnalysisResult(0L, 0L, 0L, Map.of());

        assertAll(() -> assertEquals(0L, result.totalLines()), () -> assertEquals(0L, result.validEntries()),
                () -> assertEquals(0L, result.malformedLines()), () -> assertEquals(0.0, result.errorRate()),
                () -> assertEquals(0.0, result.warnRate()), () -> assertEquals(0.0, result.fatalRate()),
                () -> assertTrue(result.severityCounts().values().stream().allMatch(count -> count == 0L)));
    }

    @Test
    @DisplayName("Should return zero rates when all lines are malformed")
    void shouldReturnZeroRatesForMalformedOnlyAnalysis() {

        AnalysisResult result = new AnalysisResult(10L, 0L, 10L, Map.of());

        assertAll(() -> assertEquals(10L, result.totalLines()), () -> assertEquals(0L, result.validEntries()),
                () -> assertEquals(10L, result.malformedLines()), () -> assertEquals(0.0, result.errorRate()),
                () -> assertEquals(0.0, result.warnRate()), () -> assertEquals(0.0, result.fatalRate()));
    }

    @ParameterizedTest
    @EnumSource(value = LogLevel.class, names = {"ERROR", "WARN", "FATAL"})
    @DisplayName("Should calculate a one hundred percent severity rate")
    void shouldCalculateFullSeverityRate(LogLevel level) {

        AnalysisResult result = new AnalysisResult(5L, 5L, 0L, Map.of(level, 5L));

        double expectedErrorRate = level == LogLevel.ERROR ? 100.0 : 0.0;

        double expectedWarnRate = level == LogLevel.WARN ? 100.0 : 0.0;

        double expectedFatalRate = level == LogLevel.FATAL ? 100.0 : 0.0;

        assertAll(() -> assertEquals(expectedErrorRate, result.errorRate(), RATE_TOLERANCE),
                () -> assertEquals(expectedWarnRate, result.warnRate(), RATE_TOLERANCE),
                () -> assertEquals(expectedFatalRate, result.fatalRate(), RATE_TOLERANCE));
    }

    @Test
    @DisplayName("Should preserve fractional severity rates")
    void shouldPreserveFractionalSeverityRates() {

        AnalysisResult result = new AnalysisResult(3L, 3L, 0L, Map.of(LogLevel.INFO, 2L, LogLevel.ERROR, 1L));

        assertEquals(33.33333333333333, result.errorRate(), RATE_TOLERANCE);
    }

    @ParameterizedTest
    @CsvSource({"-1, 0, 0", "0, -1, 0", "0, 0, -1"})
    @DisplayName("Should reject negative analysis counters")
    void shouldRejectNegativeAnalysisCounters(long totalLines, long validEntries, long malformedLines) {

        assertThrows(IllegalArgumentException.class,
                () -> new AnalysisResult(totalLines, validEntries, malformedLines, Map.of()));
    }

    @ParameterizedTest
    @CsvSource({"5, 6, 0", "10, 7, 2", "10, 7, 4"})
    @DisplayName("Should reject inconsistent line counters")
    void shouldRejectInconsistentLineCounters(long totalLines, long validEntries, long malformedLines) {

        assertThrows(IllegalArgumentException.class, () -> new AnalysisResult(totalLines, validEntries, malformedLines,
                Map.of(LogLevel.INFO, validEntries)));
    }

    @Test
    @DisplayName("Should reject a null severity count map")
    void shouldRejectNullSeverityCountMap() {

        assertThrows(NullPointerException.class, () -> new AnalysisResult(0L, 0L, 0L, null));
    }

    @Test
    @DisplayName("Should reject a null severity key")
    void shouldRejectNullSeverityKey() {

        Map<LogLevel, Long> counts = new HashMap<>();

        counts.put(null, 1L);

        assertThrows(NullPointerException.class, () -> new AnalysisResult(1L, 1L, 0L, counts));
    }

    @Test
    @DisplayName("Should reject a null severity count")
    void shouldRejectNullSeverityCount() {

        Map<LogLevel, Long> counts = new EnumMap<>(LogLevel.class);

        counts.put(LogLevel.INFO, null);

        assertThrows(NullPointerException.class, () -> new AnalysisResult(0L, 0L, 0L, counts));
    }

    @Test
    @DisplayName("Should reject a negative severity count")
    void shouldRejectNegativeSeverityCount() {

        assertThrows(IllegalArgumentException.class, () -> new AnalysisResult(0L, 0L, 0L, Map.of(LogLevel.ERROR, -1L)));
    }

    @ParameterizedTest
    @ValueSource(longs = {4L, 6L})
    @DisplayName("Should reject severity totals inconsistent with valid entries")
    void shouldRejectInconsistentSeverityTotal(long severityCount) {

        assertThrows(IllegalArgumentException.class,
                () -> new AnalysisResult(5L, 5L, 0L, Map.of(LogLevel.INFO, severityCount)));
    }

    @Test
    @DisplayName("Should reject severity count overflow")
    void shouldRejectSeverityCountOverflow() {

        Map<LogLevel, Long> counts = Map.of(LogLevel.INFO, Long.MAX_VALUE, LogLevel.ERROR, 1L);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new AnalysisResult(Long.MAX_VALUE, Long.MAX_VALUE, 0L, counts));

        assertInstanceOf(ArithmeticException.class, exception.getCause());
    }

    @Test
    @DisplayName("Should accept counters at the maximum supported value")
    void shouldAcceptMaximumSupportedCounters() {

        AnalysisResult result = new AnalysisResult(Long.MAX_VALUE, Long.MAX_VALUE, 0L,
                Map.of(LogLevel.ERROR, Long.MAX_VALUE));

        assertAll(() -> assertEquals(Long.MAX_VALUE, result.totalLines()),
                () -> assertEquals(Long.MAX_VALUE, result.validEntries()),
                () -> assertEquals(Long.MAX_VALUE, result.count(LogLevel.ERROR)),
                () -> assertEquals(100.0, result.errorRate(), RATE_TOLERANCE));
    }

    @Test
    @DisplayName("Should isolate the result from input map modifications")
    void shouldIsolateResultFromInputMapModifications() {

        Map<LogLevel, Long> counts = new EnumMap<>(LogLevel.class);

        counts.put(LogLevel.INFO, 5L);

        AnalysisResult result = new AnalysisResult(5L, 5L, 0L, counts);

        counts.put(LogLevel.INFO, 100L);
        counts.put(LogLevel.ERROR, 10L);
        counts.clear();

        assertAll(() -> assertEquals(5L, result.count(LogLevel.INFO)),
                () -> assertEquals(0L, result.count(LogLevel.ERROR)),
                () -> assertEquals(6, result.severityCounts().size()));
    }

    @Test
    @DisplayName("Should expose an unmodifiable severity count map")
    void shouldExposeUnmodifiableSeverityCountMap() {

        AnalysisResult result = new AnalysisResult(5L, 5L, 0L, Map.of(LogLevel.INFO, 5L));

        Map<LogLevel, Long> exposedCounts = result.severityCounts();

        assertAll(() -> assertThrows(UnsupportedOperationException.class, () -> exposedCounts.put(LogLevel.INFO, 10L)),
                () -> assertThrows(UnsupportedOperationException.class, () -> exposedCounts.remove(LogLevel.INFO)),
                () -> assertThrows(UnsupportedOperationException.class, exposedCounts::clear),
                () -> assertEquals(5L, result.count(LogLevel.INFO)));
    }

    @Test
    @DisplayName("Should reject a null severity when retrieving a count")
    void shouldRejectNullSeverityLookup() {

        AnalysisResult result = new AnalysisResult(0L, 0L, 0L, Map.of());

        assertThrows(NullPointerException.class, () -> result.count(null));
    }

    @ParameterizedTest
    @EnumSource(LogLevel.class)
    @DisplayName("Should return the count of every supported severity")
    void shouldReturnCountForEverySeverity(LogLevel level) {

        AnalysisResult result = new AnalysisResult(7L, 7L, 0L, Map.of(level, 7L));

        assertEquals(7L, result.count(level));
    }
}
