package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import io.github.bambino48.devloganalyzer.application.port.out.LogSource;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.channels.Channels;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Objects;

/**
 * Opens validated local log files for bounded incremental processing.
 *
 * <p>
 * Input files are opened without write access. Detectable symbolic links and unsupported filesystem objects are
 * rejected.
 * </p>
 *
 * <p>
 * Filesystem checks reduce race-condition exposure but do not establish an immutable snapshot or an atomic filesystem
 * authorization boundary.
 * </p>
 */
public final class FileLogSource implements LogSource {

    private final FileSourceValidator validator = new FileSourceValidator();

    private final FileAccess fileAccess;

    /**
     * Creates a local filesystem log source.
     */
    public FileLogSource() {
        this(new NioFileAccess());
    }

    /**
     * Creates a source with an internal filesystem access strategy.
     *
     * @param fileAccess
     *            the filesystem access strategy
     */
    FileLogSource(FileAccess fileAccess) {

        if (fileAccess == null) {
            throw new IllegalArgumentException("Filesystem access must not be null.");
        }

        this.fileAccess = fileAccess;
    }

    @Override
    public LogLineReader open(Path source) throws IOException {

        Path validatedPath = validator.validate(source);

        BasicFileAttributes before = fileAccess.readAttributes(validatedPath);

        if (!before.isRegularFile()) {
            throw new IOException("Input source is no longer a regular file.");
        }

        SeekableByteChannel channel = fileAccess.openReadOnly(validatedPath);

        try {

            verifyOpenedSource(validatedPath, before, channel);

            InputStream input = Channels.newInputStream(channel);

            BoundedInputStream boundedInput = new BoundedInputStream(input, FileSourceValidator.MAX_FILE_SIZE_BYTES);

            InputStreamReader decodedInput = new InputStreamReader(boundedInput, StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT));

            return new BoundedLogReader(decodedInput, BoundedLogReader.MAX_LINE_LENGTH);

        } catch (IOException | RuntimeException | Error exception) {

            try {
                channel.close();
            } catch (IOException closeFailure) {
                exception.addSuppressed(closeFailure);
            }

            throw exception;
        }
    }

    private void verifyOpenedSource(Path source, BasicFileAttributes before, SeekableByteChannel channel)
            throws IOException {

        validator.validate(source);

        BasicFileAttributes after = fileAccess.readAttributes(source);

        if (!after.isRegularFile()) {
            throw new IOException("Input source changed during opening.");
        }

        if (!Objects.equals(before.fileKey(), after.fileKey())) {

            throw new IOException("Input source identity changed during opening.");
        }

        if (channel.size() > FileSourceValidator.MAX_FILE_SIZE_BYTES) {

            throw new InputResourceLimitException("Opened input exceeds the maximum permitted size.");
        }
    }

    /**
     * Defines the internal filesystem operations required during source opening.
     */
    interface FileAccess {

        BasicFileAttributes readAttributes(Path source) throws IOException;

        SeekableByteChannel openReadOnly(Path source) throws IOException;
    }

    private static final class NioFileAccess implements FileAccess {

        @Override
        public BasicFileAttributes readAttributes(Path source) throws IOException {

            return Files.readAttributes(source, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        }

        @Override
        public SeekableByteChannel openReadOnly(Path source) throws IOException {

            return Files.newByteChannel(source, StandardOpenOption.READ, LinkOption.NOFOLLOW_LINKS);
        }
    }
}
