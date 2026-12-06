/**
 * Contains adapters for protecting untrusted log content.
 *
 * <p>
 * Security adapters implement output sanitization and sensitive data redaction policies.
 * </p>
 *
 * <p>
 * Implementations must fail closed when protection cannot be completed safely and must account for sensitive content
 * spanning multiple physical lines.
 * </p>
 */
package io.github.bambino48.devloganalyzer.adapter.out.security;
