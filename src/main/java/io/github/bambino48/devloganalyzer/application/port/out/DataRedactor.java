package io.github.bambino48.devloganalyzer.application.port.out;

/**
 * Defines the capability to redact sensitive log content.
 *
 * <p>
 * A redactor instance belongs to a single processing session and may maintain state across physical lines.
 * </p>
 *
 * <p>
 * Implementations must account for multiline sensitive content and must not disclose uncertain sensitive material.
 * </p>
 *
 * <p>
 * Physical lines must be processed in their original order, including malformed lines and lines excluded from output.
 * </p>
 *
 * <p>
 * Instances are not assumed to be thread-safe or reusable across independent processing sessions.
 * </p>
 */
@FunctionalInterface
public interface DataRedactor {

    /**
     * Redacts sensitive information from sanitized content.
     *
     * <p>
     * Implementations must fail closed when protection cannot be completed safely.
     * </p>
     *
     * @param sanitizedContent
     *            the sanitized physical line content
     * @return the redacted content
     */
    String redact(String sanitizedContent);
}
