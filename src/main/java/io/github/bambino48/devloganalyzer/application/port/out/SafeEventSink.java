package io.github.bambino48.devloganalyzer.application.port.out;

import io.github.bambino48.devloganalyzer.application.model.ProtectedLogEvent;

import java.io.IOException;

/**
 * Defines the capability to receive protected log events.
 *
 * <p>
 * Events are delivered incrementally in their original processing order.
 * </p>
 *
 * <p>
 * This contract does not accept raw log lines or unprotected domain entries.
 * </p>
 *
 * <p>
 * Implementations must not silently discard output failures.
 * </p>
 */
@FunctionalInterface
public interface SafeEventSink {

    /**
     * Receives a protected log event for external output.
     *
     * @param event
     *            the protected event
     * @throws IOException
     *             if the output operation fails
     */
    void accept(ProtectedLogEvent event) throws IOException;
}
