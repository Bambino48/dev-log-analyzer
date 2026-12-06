package io.github.bambino48.devloganalyzer.application.port.out;

import io.github.bambino48.devloganalyzer.application.model.RawLogLine;

import java.io.IOException;
import java.util.Optional;

/**
 * Defines an incremental reader of physical log lines.
 *
 * <p>
 * Implementations must enforce the applicable encoding, line length, and input size policies.
 * </p>
 *
 * <p>
 * The reader must be closed when processing completes or when a fatal failure occurs.
 * </p>
 */
public interface LogLineReader extends AutoCloseable {

    /**
     * Reads the next physical line.
     *
     * <p>
     * An empty optional represents the end of input, not an empty physical line or a processing failure.
     * </p>
     *
     * @return the next physical line, or an empty optional at end of input
     * @throws IOException
     *             if reading fails
     */
    Optional<RawLogLine> readNext() throws IOException;

    /**
     * Releases resources owned by this reader.
     *
     * @throws IOException
     *             if resource closure fails
     */
    @Override
    void close() throws IOException;
}
