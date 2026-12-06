package io.github.bambino48.devloganalyzer.application.port.out;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Defines the capability to open a log source for reading.
 *
 * <p>
 * Implementations must preserve source content and enforce the applicable file validation and resource limits.
 * </p>
 */
@FunctionalInterface
public interface LogSource {

    /**
     * Opens a log source for incremental reading.
     *
     * <p>
     * The caller owns the returned reader and is responsible for closing it.
     * </p>
     *
     * @param source
     *            the source file path
     * @return an open log line reader
     * @throws IOException
     *             if the source cannot be opened
     */
    LogLineReader open(Path source) throws IOException;
}
