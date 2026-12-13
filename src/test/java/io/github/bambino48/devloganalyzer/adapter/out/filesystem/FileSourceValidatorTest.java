package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.FileSystemException;
import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileSourceValidatorTest {

    @TempDir
    Path tempDirectory;

    private final FileSourceValidator validator = new FileSourceValidator();

    @Test
    void acceptsRegularFile() throws IOException {

        Path source = Files.writeString(tempDirectory.resolve("application.log"),
                "2026-12-08 10:00:00 INFO Application started", StandardCharsets.UTF_8);

        Assertions.assertEquals(source.toAbsolutePath(), validator.validate(source));
    }

    @Test
    void acceptsEmptyFile() throws IOException {

        Path source = Files.createFile(tempDirectory.resolve("empty.log"));

        Assertions.assertEquals(source.toAbsolutePath(), validator.validate(source));
    }

    @Test
    void acceptsFileWithoutExtension() throws IOException {

        Path source = Files.createFile(tempDirectory.resolve("application"));

        Assertions.assertEquals(source.toAbsolutePath(), validator.validate(source));
    }

    @Test
    void acceptsFileInsideRegularDirectory() throws IOException {

        Path directory = Files.createDirectory(tempDirectory.resolve("nested"));

        Path source = Files.createFile(directory.resolve("application.log"));

        Assertions.assertEquals(source.toAbsolutePath(), validator.validate(source));
    }

    @Test
    void rejectsNullSource() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> validator.validate(null));
    }

    @Test
    void rejectsMissingFile() {

        Path source = tempDirectory.resolve("missing.log");

        Assertions.assertThrows(IOException.class, () -> validator.validate(source));
    }

    @Test
    void rejectsDirectory() {

        Assertions.assertThrows(IOException.class, () -> validator.validate(tempDirectory));
    }

    @Test
    void rejectsRegularFileAsIntermediateComponent() throws IOException {

        Path source = Files.createFile(tempDirectory.resolve("regular.log"));

        Assertions.assertThrows(IOException.class, () -> validator.validate(source.resolve("nested.log")));
    }

    @Test
    void acceptsFileAtMaximumSize() throws IOException {

        Path source = createFileWithSize("maximum.log", FileSourceValidator.MAX_FILE_SIZE_BYTES);

        Assertions.assertEquals(source.toAbsolutePath(), validator.validate(source));
    }

    @Test
    void rejectsFileAboveMaximumSize() throws IOException {

        Path source = createFileWithSize("oversized.log", FileSourceValidator.MAX_FILE_SIZE_BYTES + 1L);

        Assertions.assertThrows(InputResourceLimitException.class, () -> validator.validate(source));
    }

    @Test
    void rejectsSymbolicLink() throws IOException {

        Path target = Files.createFile(tempDirectory.resolve("target.log"));

        Path link = createSymbolicLink(tempDirectory.resolve("link.log"), target);

        Assertions.assertThrows(IOException.class, () -> validator.validate(link));
    }

    @Test
    void rejectsBrokenSymbolicLink() throws IOException {

        Path target = tempDirectory.resolve("missing-target.log");

        Path link = createSymbolicLink(tempDirectory.resolve("broken-link.log"), target);

        Assertions.assertThrows(IOException.class, () -> validator.validate(link));
    }

    @Test
    void rejectsSymbolicLinkInParentPath() throws IOException {

        Path targetDirectory = Files.createDirectory(tempDirectory.resolve("target-directory"));

        Files.createFile(targetDirectory.resolve("application.log"));

        Path link = createSymbolicLink(tempDirectory.resolve("linked-directory"), targetDirectory);

        Assertions.assertThrows(IOException.class, () -> validator.validate(link.resolve("application.log")));
    }

    @Test
    void preservesSourceContent() throws IOException {

        Path source = Files.writeString(tempDirectory.resolve("preserved.log"), "Synthetic log content",
                StandardCharsets.UTF_8);

        byte[] before = Files.readAllBytes(source);

        validator.validate(source);

        byte[] after = Files.readAllBytes(source);

        Assertions.assertArrayEquals(before, after);
    }

    @Test
    void resourceLimitDiagnosticDoesNotExposeSourcePath() throws IOException {

        Path source = createFileWithSize("sensitive-source-name.log", FileSourceValidator.MAX_FILE_SIZE_BYTES + 1L);

        InputResourceLimitException exception = Assertions.assertThrows(InputResourceLimitException.class,
                () -> validator.validate(source));

        Assertions.assertFalse(exception.getMessage().contains(source.toString()));
        Assertions.assertFalse(exception.getMessage().contains("sensitive-source-name"));
    }

    private Path createFileWithSize(String filename, long size) throws IOException {

        Path source = tempDirectory.resolve(filename);

        try (RandomAccessFile file = new RandomAccessFile(source.toFile(), "rw")) {

            file.setLength(size);
        }

        return source;
    }

    private Path createSymbolicLink(Path link, Path target) throws IOException {

        try {
            return Files.createSymbolicLink(link, target);
        } catch (FileSystemException exception) {

            if (System.getProperty("os.name", "").startsWith("Windows")) {
                Assumptions.assumeTrue(false,
                        "Windows symbolic link fixture unavailable: " + exception.getClass().getSimpleName());
            }

            throw exception;
        }
    }
}
