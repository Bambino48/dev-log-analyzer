package io.github.bambino48.devloganalyzer.domain.model;

/**
 * Represents the supported severity levels of a log entry.
 *
 * <p>
 * Each constant identifies a recognized severity level within the DevLogAnalyzer domain model.
 * </p>
 */
public enum LogLevel {

    /**
     * Fine-grained execution tracing.
     */
    TRACE,
    /**
     * Diagnostic information for debugging.
     */
    DEBUG,
    /**
     * Information about normal application operation.
     */
    INFO,
    /**
     * A potentially problematic situation.
     */
    WARN,
    /**
     * An error affecting application operation.
     */
    ERROR,
    /**
     * A critical application failure.
     */
    FATAL
}
