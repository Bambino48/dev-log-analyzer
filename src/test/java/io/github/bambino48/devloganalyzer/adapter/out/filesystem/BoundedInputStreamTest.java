
package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class BoundedInputStreamTest {

    @Test
    void rejectsNullDelegate() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            try (BoundedInputStream stream = new BoundedInputStream(null, 10L)) {
                Assertions.fail("Unexpected stream creation: " + stream.bytesRead());
            }
        });
    }

    @Test
    void rejectsZeroLimit() {

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new BoundedInputStream(new ByteArrayInputStream(new byte[0]), 0L));
    }

    @Test
    void rejectsNegativeLimit() {

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> new BoundedInputStream(new ByteArrayInputStream(new byte[0]), -1L));
    }

    @Test
    void acceptsEmptyStream() throws IOException {

        try (BoundedInputStream stream = createStream(0, 10L)) {

            Assertions.assertEquals(-1, stream.read());
            Assertions.assertEquals(0L, stream.bytesRead());
        }
    }

    @Test
    void countsSingleByteReads() throws IOException {

        try (BoundedInputStream stream = createStream(3, 10L)) {

            Assertions.assertEquals(0, stream.read());
            Assertions.assertEquals(1, stream.read());
            Assertions.assertEquals(2, stream.read());
            Assertions.assertEquals(3L, stream.bytesRead());
            Assertions.assertEquals(-1, stream.read());
        }
    }

    @Test
    void acceptsExactLimitWithSingleByteReads() throws IOException {

        try (BoundedInputStream stream = createStream(2, 2L)) {

            Assertions.assertEquals(0, stream.read());
            Assertions.assertEquals(1, stream.read());
            Assertions.assertEquals(-1, stream.read());
            Assertions.assertEquals(2L, stream.bytesRead());
        }
    }

    @Test
    void rejectsSingleByteReadBeyondLimit() throws IOException {

        try (BoundedInputStream stream = createStream(3, 2L)) {

            Assertions.assertEquals(0, stream.read());
            Assertions.assertEquals(1, stream.read());

            Assertions.assertThrows(InputResourceLimitException.class, stream::read);

            Assertions.assertEquals(2L, stream.bytesRead());
        }
    }

    @Test
    void readsMultipleBytes() throws IOException {

        try (BoundedInputStream stream = createStream(4, 10L)) {

            byte[] buffer = new byte[4];

            Assertions.assertEquals(4, stream.read(buffer, 0, buffer.length));

            Assertions.assertArrayEquals(new byte[]{0, 1, 2, 3}, buffer);

            Assertions.assertEquals(4L, stream.bytesRead());
        }
    }

    @Test
    void respectsBufferOffset() throws IOException {

        try (BoundedInputStream stream = createStream(3, 10L)) {

            byte[] buffer = new byte[]{9, 9, 9, 9, 9};

            Assertions.assertEquals(3, stream.read(buffer, 1, 3));

            Assertions.assertArrayEquals(new byte[]{9, 0, 1, 2, 9}, buffer);
        }
    }

    @Test
    void restrictsBulkReadToRemainingLimit() throws IOException {

        try (BoundedInputStream stream = createStream(5, 3L)) {

            byte[] buffer = new byte[10];

            Assertions.assertEquals(3, stream.read(buffer, 0, buffer.length));

            Assertions.assertEquals(3L, stream.bytesRead());

            Assertions.assertThrows(InputResourceLimitException.class,
                    () -> Assertions.fail("Unexpected read result: " + stream.read(buffer, 0, buffer.length)));
        }
    }

    @Test
    void acceptsExactLimitWithBulkReads() throws IOException {

        try (BoundedInputStream stream = createStream(3, 3L)) {

            byte[] buffer = new byte[10];

            Assertions.assertEquals(3, stream.read(buffer, 0, buffer.length));

            Assertions.assertEquals(-1, stream.read(buffer, 0, buffer.length));

            Assertions.assertEquals(3L, stream.bytesRead());
        }
    }

    @Test
    void handlesEndOfInputDuringBulkRead() throws IOException {

        try (BoundedInputStream stream = createStream(0, 10L)) {

            byte[] buffer = new byte[4];

            Assertions.assertEquals(-1, stream.read(buffer, 0, buffer.length));

            Assertions.assertEquals(0L, stream.bytesRead());
        }
    }

    @Test
    void acceptsZeroLengthRead() throws IOException {

        try (BoundedInputStream stream = createStream(3, 10L)) {

            Assertions.assertEquals(0, stream.read(new byte[0], 0, 0));

            Assertions.assertEquals(0L, stream.bytesRead());
        }
    }

    @Test
    void rejectsInvalidBufferRange() throws IOException {

        try (BoundedInputStream stream = createStream(3, 10L)) {

            byte[] buffer = new byte[4];

            Assertions.assertThrows(IndexOutOfBoundsException.class,
                    () -> Assertions.fail("Unexpected read result: " + stream.read(buffer, -1, 2)));

            Assertions.assertThrows(IndexOutOfBoundsException.class,
                    () -> Assertions.fail("Unexpected read result: " + stream.read(buffer, 0, -1)));

            Assertions.assertThrows(IndexOutOfBoundsException.class,
                    () -> Assertions.fail("Unexpected read result: " + stream.read(buffer, 3, 2)));

            Assertions.assertEquals(0L, stream.bytesRead());
        }
    }

    @Test
    void maintainsSharedCounterAcrossReadMethods() throws IOException {

        try (BoundedInputStream stream = createStream(5, 4L)) {

            Assertions.assertEquals(0, stream.read());

            byte[] buffer = new byte[10];

            Assertions.assertEquals(3, stream.read(buffer, 0, buffer.length));

            Assertions.assertEquals(4L, stream.bytesRead());

            Assertions.assertThrows(InputResourceLimitException.class, stream::read);
        }
    }

    @Test
    void rejectsFurtherReadsAfterLimitFailure() throws IOException {

        try (BoundedInputStream stream = createStream(2, 1L)) {

            Assertions.assertEquals(0, stream.read());

            Assertions.assertThrows(InputResourceLimitException.class, stream::read);

            Assertions.assertThrows(InputResourceLimitException.class, stream::read);

            Assertions.assertThrows(InputResourceLimitException.class,
                    () -> Assertions.fail("Unexpected read result: " + stream.read(new byte[4])));

            Assertions.assertEquals(1L, stream.bytesRead());
        }
    }

    @Test
    void countsSkippedBytes() throws IOException {

        try (BoundedInputStream stream = createStream(4, 3L)) {

            Assertions.assertEquals(2L, stream.skip(2L));
            Assertions.assertEquals(2L, stream.bytesRead());

            Assertions.assertEquals(2, stream.read());

            Assertions.assertThrows(InputResourceLimitException.class, stream::read);
        }
    }

    @Test
    void rejectsSkippingBeyondLimit() throws IOException {

        try (BoundedInputStream stream = createStream(5, 3L)) {

            Assertions.assertThrows(InputResourceLimitException.class,
                    () -> Assertions.fail("Unexpected skip result: " + stream.skip(4L)));

            Assertions.assertEquals(3L, stream.bytesRead());
        }
    }

    @Test
    void countsReadNBytesOperations() throws IOException {

        try (BoundedInputStream stream = createStream(4, 3L)) {

            Assertions.assertArrayEquals(new byte[]{0, 1, 2}, stream.readNBytes(3));

            Assertions.assertEquals(3L, stream.bytesRead());

            Assertions.assertThrows(InputResourceLimitException.class, () -> stream.readNBytes(1));
        }
    }

    @Test
    void preventsReadAllBytesFromBypassingLimit() throws IOException {

        try (BoundedInputStream stream = createStream(5, 3L)) {

            Assertions.assertThrows(InputResourceLimitException.class, stream::readAllBytes);

            Assertions.assertEquals(3L, stream.bytesRead());
        }
    }

    @Test
    void transfersInputWithinLimit() throws IOException {

        try (BoundedInputStream stream = createStream(3, 3L);
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Assertions.assertEquals(3L, stream.transferTo(output));

            Assertions.assertArrayEquals(new byte[]{0, 1, 2}, output.toByteArray());

            Assertions.assertEquals(3L, stream.bytesRead());
        }
    }

    @Test
    void preventsTransferFromBypassingLimit() throws IOException {

        try (BoundedInputStream stream = createStream(5, 3L);
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            Assertions.assertThrows(InputResourceLimitException.class, () -> stream.transferTo(output));

            Assertions.assertArrayEquals(new byte[]{0, 1, 2}, output.toByteArray());
        }
    }

    @Test
    void doesNotSupportMarkAndReset() throws IOException {

        try (BoundedInputStream stream = createStream(3, 10L)) {

            Assertions.assertFalse(stream.markSupported());

            Assertions.assertThrows(IOException.class, stream::reset);
        }
    }

    @Test
    void closesUnderlyingStream() throws IOException {

        CloseTrackingInputStream delegate = new CloseTrackingInputStream();

        try (BoundedInputStream stream = new BoundedInputStream(delegate, 10L)) {

            Assertions.assertFalse(delegate.closed);
            Assertions.assertEquals(-1, stream.read());
        }

        Assertions.assertTrue(delegate.closed);
    }

    @Test
    void propagatesUnderlyingReadFailure() throws IOException {

        try (BoundedInputStream stream = new BoundedInputStream(new FailingInputStream(), 10L)) {

            Assertions.assertThrows(IOException.class, stream::read);

            Assertions.assertEquals(0L, stream.bytesRead());
        }
    }

    private BoundedInputStream createStream(int size, long limit) {

        byte[] bytes = new byte[size];

        for (int index = 0; index < size; index++) {
            bytes[index] = (byte) index;
        }

        return new BoundedInputStream(new ByteArrayInputStream(bytes), limit);
    }

    private static final class CloseTrackingInputStream extends InputStream {

        private boolean closed;

        @Override
        public int read() {
            return -1;
        }

        @Override
        public void close() {
            closed = true;
        }
    }

    private static final class FailingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("Synthetic input failure.");
        }
    }
}
