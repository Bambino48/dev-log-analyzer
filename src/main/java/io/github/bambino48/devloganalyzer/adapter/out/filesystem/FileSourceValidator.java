package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

/**
 * Validates local filesystem sources before log processing.
 *
 * <p>
 * Validation does not establish an immutable filesystem snapshot and must be complemented by secure opening and actual
 * byte-reading limits.
 * </p>
 */
final class FileSourceValidator {

    static final long MAX_FILE_SIZE_BYTES = 100L * 1024L * 1024L;

    /**
     * Validates the supplied source and returns its absolute path.
     *
     * @param source
     *            the input source path
     * @return the validated absolute source path
     * @throws IOException
     *             if the source is invalid, inaccessible or exceeds the permitted size
     */
    Path validate(Path source) throws IOException {

        if (source == null) {
            throw new IllegalArgumentException("Source path must not be null.");
        }

        Path absolutePath = source.toAbsolutePath();

        validatePathComponents(absolutePath);

        BasicFileAttributes attributes = Files.readAttributes(absolutePath, BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);

        if (!attributes.isRegularFile()) {
            throw new IOException("Input source must be a regular file.");
        }

        if (!Files.isReadable(absolutePath)) {
            throw new IOException("Input source is not readable.");
        }

        if (attributes.size() > MAX_FILE_SIZE_BYTES) {
            throw new InputResourceLimitException("Input file exceeds the maximum permitted size.");
        }

        return absolutePath;
    }

    /**
     * Rejects detectable symbolic links and unsupported intermediate path components.
     *
     * @param source
     *            the absolute source path
     * @throws IOException
     *             if a path component is invalid or unsupported
     */
    private void validatePathComponents(Path source) throws IOException {

        Path current = source.getRoot();

        for (int index = 0; index < source.getNameCount(); index++) {

            current = current.resolve(source.getName(index));

            BasicFileAttributes attributes = Files.readAttributes(current, BasicFileAttributes.class,
                    LinkOption.NOFOLLOW_LINKS);

            if (attributes.isSymbolicLink() || attributes.isOther()) {
                throw new IOException("Unsupported filesystem path component.");
            }

            if (index < source.getNameCount() - 1 && !attributes.isDirectory()) {
                throw new IOException("Invalid input path component.");
            }
        }
    }
}
