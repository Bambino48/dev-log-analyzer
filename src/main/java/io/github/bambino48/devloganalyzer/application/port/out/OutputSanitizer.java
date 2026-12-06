package io.github.bambino48.devloganalyzer.application.port.out;

/**
 * Defines the capability to neutralize unsafe output content.
 *
 * <p>
 * Implementations must prevent untrusted control sequences from being interpreted by external output mechanisms.
 * </p>
 *
 * <p>
 * Sanitization does not replace sensitive data redaction.
 * </p>
 */
@FunctionalInterface
public interface OutputSanitizer {

    /**
     * Neutralizes unsafe characters and control sequences.
     *
     * <p>
     * The returned content must not contain ISO control characters.
     * </p>
     *
     * @param content
     *            the untrusted content to sanitize
     * @return the sanitized content
     */
    String sanitize(String content);
}
