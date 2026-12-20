package io.github.bambino48.devloganalyzer.application.exception;

import java.io.IOException;
import java.io.Serial;
import java.util.Objects;

/**
 * Indicates that a log analysis could not complete because of an operational input failure.
 *
 * <p>
 * The public diagnostic message is controlled and does not contain source paths or raw log content. The original cause
 * is retained for restricted internal diagnostics.
 * </p>
 */
public final class LogAnalysisException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates a fatal analysis failure from an input operation failure.
     *
     * @param cause
     *            the original input operation failure
     */
    public LogAnalysisException(final IOException cause) {
        super("Log analysis could not be completed.",
                Objects.requireNonNull(cause, "Analysis failure cause must not be null."));
    }
}
