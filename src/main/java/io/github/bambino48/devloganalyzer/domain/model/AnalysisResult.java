package io.github.bambino48.devloganalyzer.domain.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents the immutable statistical result of a log analysis.
 *
 * <p>
 * All counters are non-negative and must satisfy the consistency invariants of
 * the domain.</p>
 *
 * @param totalLines the total number of physical lines
 * @param validEntries the number of valid log entries
 * @param malformedLines the number of malformed lines
 * @param severityCounts the occurrence count of each severity level
 */
public record AnalysisResult(
        long totalLines,
        long validEntries,
        long malformedLines,
        Map<LogLevel, Long> severityCounts
        ) {

    /**
     * Creates an analysis result and validates its invariants.
     *
     * @throws IllegalArgumentException if counters are inconsistent, negative,
     * or exceed their range
     * @throws NullPointerException if a required value is null
     */
    public AnalysisResult {

        requireNonNegative(totalLines, "Total lines");
        requireNonNegative(validEntries, "Valid entries");
        requireNonNegative(malformedLines, "Malformed lines");

        if (validEntries > totalLines
                || malformedLines != totalLines - validEntries) {

            throw new IllegalArgumentException(
                    "Line counters are inconsistent."
            );
        }

        Objects.requireNonNull(
                severityCounts,
                "Severity counts must not be null."
        );

        EnumMap<LogLevel, Long> normalizedCounts
                = new EnumMap<>(LogLevel.class);

        for (LogLevel level : LogLevel.values()) {
            normalizedCounts.put(level, 0L);
        }

        for (Map.Entry<LogLevel, Long> entry : severityCounts.entrySet()) {

            LogLevel level = Objects.requireNonNull(
                    entry.getKey(),
                    "Severity level must not be null."
            );

            Long count = Objects.requireNonNull(
                    entry.getValue(),
                    "Severity count must not be null."
            );

            requireNonNegative(count, "Severity count");

            normalizedCounts.put(level, count);
        }

        long severityTotal = 0L;

        try {
            for (long count : normalizedCounts.values()) {
                severityTotal = Math.addExact(severityTotal, count);
            }
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException(
                    "Severity count total exceeds the supported range.",
                    exception
            );
        }

        if (severityTotal != validEntries) {
            throw new IllegalArgumentException(
                    "Severity counts must equal valid entries."
            );
        }

        severityCounts = Collections.unmodifiableMap(normalizedCounts);
    }

    /**
     * Returns the occurrence count of a severity level.
     *
     * @param level the severity level
     * @return the occurrence count
     */
    public long count(LogLevel level) {
        Objects.requireNonNull(
                level,
                "Severity level must not be null."
        );

        return severityCounts.get(level);
    }

    /**
     * Returns the percentage of ERROR entries.
     *
     * @return the error rate
     */
    public double errorRate() {
        return rate(LogLevel.ERROR);
    }

    /**
     * Returns the percentage of WARN entries.
     *
     * @return the warning rate
     */
    public double warnRate() {
        return rate(LogLevel.WARN);
    }

    /**
     * Returns the percentage of FATAL entries.
     *
     * @return the fatal rate
     */
    public double fatalRate() {
        return rate(LogLevel.FATAL);
    }

    private double rate(LogLevel level) {

        if (validEntries == 0L) {
            return 0.0;
        }

        return ((double) count(level) / validEntries) * 100.0;
    }

    private static void requireNonNegative(long value, String name) {

        if (value < 0L) {
            throw new IllegalArgumentException(
                    name + " must not be negative."
            );
        }
    }
}
