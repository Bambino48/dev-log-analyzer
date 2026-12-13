package io.github.bambino48.devloganalyzer.application.exception;

import java.io.IOException;
import java.io.Serial;

/**
 * Indicates that an input processing resource limit has been exceeded.
 *
 * <p>
 * Resource-limit failures are fatal and must not be treated as recoverable malformed log lines.
 * </p>
 */
public final class InputResourceLimitException extends IOException {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Creates a resource-limit failure.
     *
     * @param message
     *            the controlled diagnostic message
     */
    public InputResourceLimitException(String message) {
        super(message);
    }
}
