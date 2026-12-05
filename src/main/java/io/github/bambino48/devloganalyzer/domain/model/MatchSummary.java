package io.github.bambino48.devloganalyzer.domain.model;

/**
 * Represents the immutable summary of a completed matching operation.
 *
 * <p>
 * The summary distinguishes the total number of matches from the number of
 * matches displayed to the user.</p>
 *
 * <p>
 * Output limits are enforced by the application layer, independently of this
 * domain model.</p>
 *
 * @param totalMatches the total number of matching entries
 * @param displayedMatches the number of displayed entries
 */
public record MatchSummary(
        long totalMatches,
        long displayedMatches
        ) {

    /**
     * Creates a matching summary and validates its invariants.
     *
     * @throws IllegalArgumentException if counters are negative or displayed
     * matches exceed total matches
     */
    public MatchSummary {

        if (totalMatches < 0L) {
            throw new IllegalArgumentException(
                    "Total matches must not be negative."
            );
        }

        if (displayedMatches < 0L) {
            throw new IllegalArgumentException(
                    "Displayed matches must not be negative."
            );
        }

        if (displayedMatches > totalMatches) {
            throw new IllegalArgumentException(
                    "Displayed matches must not exceed total matches."
            );
        }
    }

    /**
     * Indicates whether some matching entries were not displayed.
     *
     * @return true if the output was truncated
     */
    public boolean outputTruncated() {
        return displayedMatches < totalMatches;
    }

    /**
     * Returns the number of matching entries that were not displayed.
     *
     * @return the number of omitted matches
     */
    public long omittedMatches() {
        return totalMatches - displayedMatches;
    }
}
