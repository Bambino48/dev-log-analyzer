package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Optional;

/**
 * Reads physical log lines with bounded character accumulation.
 *
 * <p>
 * Supports LF, CRLF and a final unterminated line. An isolated carriage return is preserved as content rather than
 * interpreted as a line separator.
 * </p>
 *
 * <p>
 * The supplied reader must enforce the applicable character encoding policy. This component owns the supplied reader
 * and is responsible for closing it.
 * </p>
 *
 * <p>
 * Instances belong to a single processing session and are not thread-safe.
 * </p>
 */
final class BoundedLogReader implements LogLineReader {

    static final int MAX_LINE_LENGTH = 16_384;

    private static final int BUFFER_SIZE = 8_192;

    private static final int END_OF_INPUT = -1;

    private static final int BYTE_ORDER_MARK = 0xFEFF;

    private final BufferedReader reader;

    private final int maxLineLength;

    private long lineNumber;

    private boolean firstCharacter = true;

    private boolean endOfInput;

    private boolean failed;

    private boolean closed;

    /**
     * Creates a bounded physical line reader.
     *
     * @param reader
     *            the underlying character reader
     * @param maxLineLength
     *            the maximum physical line length in UTF-16 code units
     */
    BoundedLogReader(Reader reader, int maxLineLength) {

        if (reader == null) {
            throw new IllegalArgumentException("Character reader must not be null.");
        }

        if (maxLineLength <= 0) {
            throw new IllegalArgumentException("Line length limit must be positive.");
        }

        this.reader = new BufferedReader(reader, BUFFER_SIZE);
        this.maxLineLength = maxLineLength;
    }

    @Override
    public Optional<RawLogLine> readNext() throws IOException {

        ensureReadable();

        if (endOfInput) {
            return Optional.empty();
        }

        try {
            return readPhysicalLine();
        } catch (IOException exception) {
            failed = true;
            throw exception;
        }
    }

    private Optional<RawLogLine> readPhysicalLine() throws IOException {

        StringBuilder content = new StringBuilder(Math.min(maxLineLength, 256));

        boolean pendingCarriageReturn = false;

        while (true) {

            int character = readCharacter();

            if (character == END_OF_INPUT) {

                endOfInput = true;

                if (pendingCarriageReturn) {
                    appendCharacter(content, '\r');
                }

                if (content.isEmpty()) {
                    return Optional.empty();
                }

                return completeLine(content);
            }

            if (character == '\n') {
                return completeLine(content);
            }

            if (pendingCarriageReturn) {
                appendCharacter(content, '\r');
                pendingCarriageReturn = false;
            }

            if (character == '\r') {
                pendingCarriageReturn = true;
            } else {
                appendCharacter(content, (char) character);
            }
        }
    }

    private int readCharacter() throws IOException {

        int character = reader.read();

        if (firstCharacter) {

            firstCharacter = false;

            if (character == BYTE_ORDER_MARK) {
                return reader.read();
            }
        }

        return character;
    }

    private void appendCharacter(StringBuilder content, char character) throws IOException {

        if (content.length() >= maxLineLength) {
            throw new InputResourceLimitException("Physical log line length limit exceeded.");
        }

        content.append(character);
    }

    private Optional<RawLogLine> completeLine(StringBuilder content) {

        lineNumber++;

        return Optional.of(new RawLogLine(lineNumber, content.toString()));
    }

    private void ensureReadable() throws IOException {

        if (closed) {
            throw new IOException("Log reader is closed.");
        }

        if (failed) {
            throw new IOException("Log reader cannot resume after a processing failure.");
        }
    }

    @Override
    public void close() throws IOException {

        if (!closed) {

            closed = true;

            reader.close();
        }
    }
}
