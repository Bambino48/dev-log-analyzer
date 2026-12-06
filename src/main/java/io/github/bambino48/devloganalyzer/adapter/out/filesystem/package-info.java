/**
 * Contains filesystem adapters for incremental log reading.
 *
 * <p>
 * Implementations enforce applicable file validation, read-only access, strict character decoding, input size limits,
 * and physical line length limits.
 * </p>
 *
 * <p>
 * Source files must be preserved and opened resources must be released deterministically.
 * </p>
 */
package io.github.bambino48.devloganalyzer.adapter.out.filesystem;
