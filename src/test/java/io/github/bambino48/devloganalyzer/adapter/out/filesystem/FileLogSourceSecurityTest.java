package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileTime;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileLogSourceSecurityTest {

    @TempDir
    Path tempDirectory;

    @Test
    void rejectsNullFileAccess() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> new FileLogSource(null));
    }

    @Test
    void rejectsTypeChangeBeforeOpening() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.before = new TestAttributes(false, "original");

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Input source is no longer a regular file.", failure.getMessage());

        Assertions.assertEquals(0, access.openCount);
    }

    @Test
    void rejectsTypeChangeAfterOpening() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.after = new TestAttributes(false, "original");

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Input source changed during opening.", failure.getMessage());

        Assertions.assertEquals(1, access.openCount);
        Assertions.assertEquals(1, access.channel.closeCount);
        Assertions.assertFalse(access.channel.isOpen());
    }

    @Test
    void rejectsIdentityChangeAfterOpening() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.after = new TestAttributes(true, "replacement");

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Input source identity changed during opening.", failure.getMessage());

        Assertions.assertEquals(1, access.channel.closeCount);
        Assertions.assertFalse(access.channel.isOpen());
    }

    @Test
    void rejectsOversizedOpenedChannel() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.channel.reportedSize = FileSourceValidator.MAX_FILE_SIZE_BYTES + 1L;

        FileLogSource source = new FileLogSource(access);

        InputResourceLimitException failure = Assertions.assertThrows(InputResourceLimitException.class,
                () -> openAndClose(source, file));

        Assertions.assertEquals("Opened input exceeds the maximum permitted size.", failure.getMessage());

        Assertions.assertEquals(1, access.channel.closeCount);
        Assertions.assertFalse(access.channel.isOpen());
    }

    @Test
    void preservesPrimaryFailureWhenClosureAlsoFails() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.after = new TestAttributes(true, "replacement");

        access.channel.failOnClose = true;

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Input source identity changed during opening.", failure.getMessage());

        Throwable[] suppressed = failure.getSuppressed();

        Assertions.assertEquals(1, suppressed.length);

        Assertions.assertEquals("Synthetic channel close failure.", suppressed[0].getMessage());

        Assertions.assertEquals(1, access.channel.closeCount);
    }

    @Test
    void closesChannelAfterMetadataReadFailure() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.failAfterOpening = true;

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Synthetic metadata read failure.", failure.getMessage());

        Assertions.assertEquals(1, access.channel.closeCount);
        Assertions.assertFalse(access.channel.isOpen());
    }

    @Test
    void closesChannelAfterUnexpectedRuntimeFailure() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.failUnexpectedlyAfterOpening = true;

        FileLogSource source = new FileLogSource(access);

        IllegalStateException failure = Assertions.assertThrows(IllegalStateException.class,
                () -> openAndClose(source, file));

        Assertions.assertEquals("Synthetic unexpected metadata failure.", failure.getMessage());

        Assertions.assertEquals(1, access.channel.closeCount);
        Assertions.assertFalse(access.channel.isOpen());
    }

    @Test
    void propagatesOpeningFailureWithoutAcquiringChannel() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.failOnOpen = true;

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Synthetic channel opening failure.", failure.getMessage());

        Assertions.assertEquals(1, access.openCount);
        Assertions.assertEquals(0, access.channel.closeCount);
    }

    @Test
    void acceptsUnavailableFileKeys() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.before = new TestAttributes(true, null);
        access.after = new TestAttributes(true, null);

        FileLogSource source = new FileLogSource(access);

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertTrue(access.channel.isOpen());
            Assertions.assertTrue(reader.readNext().isEmpty());
        }

        Assertions.assertEquals(1, access.channel.closeCount);
        Assertions.assertFalse(access.channel.isOpen());
    }

    @Test
    void rejectsLossOfAvailableFileIdentity() throws IOException {

        Path file = createSource();

        TestFileAccess access = new TestFileAccess();

        access.after = new TestAttributes(true, null);

        FileLogSource source = new FileLogSource(access);

        IOException failure = Assertions.assertThrows(IOException.class, () -> openAndClose(source, file));

        Assertions.assertEquals("Input source identity changed during opening.", failure.getMessage());

        Assertions.assertFalse(access.channel.isOpen());
    }

    private Path createSource() throws IOException {

        return Files.createFile(tempDirectory.resolve("security-fixture.log"));
    }

    private void openAndClose(FileLogSource source, Path file) throws IOException {

        try (LogLineReader reader = source.open(file)) {

            reader.readNext();
        }
    }

    private static final class TestFileAccess implements FileLogSource.FileAccess {

        private BasicFileAttributes before = new TestAttributes(true, "original");

        private BasicFileAttributes after = new TestAttributes(true, "original");

        private final TestChannel channel = new TestChannel();

        private int openCount;

        private boolean failOnOpen;

        private boolean failAfterOpening;

        private boolean failUnexpectedlyAfterOpening;

        @Override
        public BasicFileAttributes readAttributes(Path source) throws IOException {

            if (openCount == 0) {
                return before;
            }

            if (failAfterOpening) {
                throw new IOException("Synthetic metadata read failure.");
            }

            if (failUnexpectedlyAfterOpening) {
                throw new IllegalStateException("Synthetic unexpected metadata failure.");
            }

            return after;
        }

        @Override
        public SeekableByteChannel openReadOnly(Path source) throws IOException {

            openCount++;

            if (failOnOpen) {
                throw new IOException("Synthetic channel opening failure.");
            }

            channel.open = true;

            return channel;
        }
    }

    private static final class TestChannel implements SeekableByteChannel {

        private boolean open;

        private boolean failOnClose;

        private int closeCount;

        private long reportedSize;

        @Override
        public int read(ByteBuffer destination) throws IOException {

            if (!open) {
                throw new IOException("Synthetic channel is closed.");
            }

            return -1;
        }

        @Override
        public int write(ByteBuffer source) {
            throw new UnsupportedOperationException("Test channel is read-only.");
        }

        @Override
        public long position() {
            return 0L;
        }

        @Override
        public SeekableByteChannel position(long position) {
            throw new UnsupportedOperationException("Test channel does not support repositioning.");
        }

        @Override
        public long size() {
            return reportedSize;
        }

        @Override
        public SeekableByteChannel truncate(long size) {
            throw new UnsupportedOperationException("Test channel is read-only.");
        }

        @Override
        public boolean isOpen() {
            return open;
        }

        @Override
        public void close() throws IOException {

            closeCount++;
            open = false;

            if (failOnClose) {
                throw new IOException("Synthetic channel close failure.");
            }
        }
    }

    private record TestAttributes(boolean regularFile, Object fileKey) implements BasicFileAttributes {

        @Override
        public FileTime lastModifiedTime() {
            return FileTime.fromMillis(0L);
        }

        @Override
        public FileTime lastAccessTime() {
            return FileTime.fromMillis(0L);
        }

        @Override
        public FileTime creationTime() {
            return FileTime.fromMillis(0L);
        }

        @Override
        public boolean isRegularFile() {
            return regularFile;
        }

        @Override
        public boolean isDirectory() {
            return !regularFile;
        }

        @Override
        public boolean isSymbolicLink() {
            return false;
        }

        @Override
        public boolean isOther() {
            return false;
        }

        @Override
        public long size() {
            return 0L;
        }
    }
}
