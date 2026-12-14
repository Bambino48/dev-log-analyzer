
package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

/**
 * Enforces a maximum number of bytes delivered from an input stream.
 *
 * <p>
 * An additional byte may be consumed to distinguish an exact-limit input from an oversized input. That byte is never
 * delivered to the caller.
 * </p>
 *
 * <p>
 * Once the limit is exceeded, subsequent read operations fail closed. Instances are not thread-safe.
 * </p>
 */
final class BoundedInputStream extends InputStream {

    private final InputStream delegate;

    private final long maxBytes;

    private long bytesRead;

    private boolean limitExceeded;

    /**
     * Creates a bounded input stream.
     *
     * @param delegate
     *            the underlying input stream
     * @param maxBytes
     *            the maximum number of permitted input bytes
     */
    BoundedInputStream(InputStream delegate, long maxBytes) {

        if (delegate == null) {
            throw new IllegalArgumentException("Input stream must not be null.");
        }

        if (maxBytes <= 0L) {
            throw new IllegalArgumentException("Input byte limit must be positive.");
        }

        this.delegate = delegate;
        this.maxBytes = maxBytes;
    }

    @Override
    public int read() throws IOException {

        ensureLimitNotExceeded();

        if (bytesRead == maxBytes) {
            return checkEndOfInput();
        }

        int value = delegate.read();

        if (value != -1) {
            bytesRead++;
        }

        return value;
    }

    @Override
    public int read(byte[] buffer, int offset, int length) throws IOException {

        Objects.checkFromIndexSize(offset, length, buffer.length);

        if (length == 0) {
            return 0;
        }

        ensureLimitNotExceeded();

        if (bytesRead == maxBytes) {
            return checkEndOfInput();
        }

        int permittedLength = (int) Math.min((long) length, maxBytes - bytesRead);

        int count = delegate.read(buffer, offset, permittedLength);

        if (count > 0) {
            bytesRead += count;
        }

        return count;
    }

    /**
     * Returns the number of bytes delivered to the caller.
     *
     * @return the consumed byte count
     */
    long bytesRead() {
        return bytesRead;
    }

    private int checkEndOfInput() throws IOException {

        if (delegate.read() == -1) {
            return -1;
        }

        limitExceeded = true;

        throw resourceLimitFailure();
    }

    private void ensureLimitNotExceeded() throws IOException {

        if (limitExceeded) {
            throw resourceLimitFailure();
        }
    }

    private InputResourceLimitException resourceLimitFailure() {

        return new InputResourceLimitException("Input byte limit exceeded.");
    }

    @Override
    public boolean markSupported() {
        return false;
    }

    @Override
    public void close() throws IOException {
        delegate.close();
    }
}
