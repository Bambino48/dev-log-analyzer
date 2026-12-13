package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import io.github.bambino48.devloganalyzer.application.port.out.LogSource;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.FileSystemException;
import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileLogSourceTest {

    @TempDir
    Path tempDirectory;

    private final LogSource source = new FileLogSource();

    @Test
    void opensAndReadsRegularFile() throws IOException {

        Path file = writeFile("application.log", "first\nsecond\n");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void opensEmptyFile() throws IOException {

        Path file = Files.createFile(tempDirectory.resolve("empty.log"));

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void opensFileWithoutExtension() throws IOException {

        Path file = writeFile("application", "message");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "message");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void readsMixedLineEndings() throws IOException {

        Path file = writeFile("mixed.log", "first\r\nsecond\nthird");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");
            assertLine(reader, 3L, "third");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesEmptyAndBlankLines() throws IOException {

        Path file = writeFile("blank.log", "\n \t \r\nlast");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "");
            assertLine(reader, 2L, " \t ");
            assertLine(reader, 3L, "last");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void readsUtf8UnicodeContent() throws IOException {

        String content = "Caf\u00E9 \u6F22\u5B57 \uD83D\uDE00";

        Path file = writeFile("unicode.log", content);

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, content);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void skipsInitialUtf8ByteOrderMark() throws IOException {

        Path file = writeFile("bom.log", "\uFEFFmessage\n");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "message");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesNonInitialByteOrderMark() throws IOException {

        Path file = writeFile("internal-bom.log", "a\uFEFFb");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "a\uFEFFb");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void rejectsMalformedUtf8() throws IOException {

        Path file = Files.write(tempDirectory.resolve("invalid-utf8.log"), new byte[]{(byte) 0xC3, (byte) 0x28});

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertThrows(CharacterCodingException.class, reader::readNext);
        }
    }

    @Test
    void rejectsTruncatedUtf8Sequence() throws IOException {

        Path file = Files.write(tempDirectory.resolve("truncated-utf8.log"), new byte[]{(byte) 0xE2, (byte) 0x82});

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertThrows(CharacterCodingException.class, reader::readNext);
        }
    }

    @Test
    void cannotResumeAfterDecodingFailure() throws IOException {

        Path file = Files.write(tempDirectory.resolve("fatal.log"), new byte[]{(byte) 0xFF});

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertThrows(CharacterCodingException.class, reader::readNext);

            Assertions.assertThrows(IOException.class, reader::readNext);
        }
    }

    @Test
    void rejectsMissingFile() {

        Path file = tempDirectory.resolve("missing.log");

        Assertions.assertThrows(IOException.class, () -> source.open(file));
    }

    @Test
    void rejectsDirectory() {

        Assertions.assertThrows(IOException.class, () -> source.open(tempDirectory));
    }

    @Test
    void rejectsNullPath() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> source.open(null));
    }

    @Test
    void acceptsFileAtInitialSizeLimit() throws IOException {

        Path file = createFileWithSize("maximum.log", FileSourceValidator.MAX_FILE_SIZE_BYTES);

        try (LogLineReader reader = source.open(file)) {

            // The fixture is accepted at opening, but its
            // physical line exceeds the independent line limit.
            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void rejectsOversizedFileBeforeReading() throws IOException {

        Path file = createFileWithSize("oversized.log", FileSourceValidator.MAX_FILE_SIZE_BYTES + 1L);

        Assertions.assertThrows(InputResourceLimitException.class, () -> source.open(file));
    }

    @Test
    void acceptsLineAtMaximumLength() throws IOException {

        String content = "a".repeat(BoundedLogReader.MAX_LINE_LENGTH);

        Path file = writeFile("maximum-line.log", content + "\r\n");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, content);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void rejectsOversizedPhysicalLine() throws IOException {

        String content = "a".repeat(BoundedLogReader.MAX_LINE_LENGTH + 1);

        Path file = writeFile("oversized-line.log", content);

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void preservesSourceBytes() throws IOException {

        Path file = writeFile("preserved.log", "\uFEFFfirst\r\nsecond\n");

        byte[] before = Files.readAllBytes(file);

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }

        Assertions.assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test
    void opensIndependentReadingSessions() throws IOException {

        Path file = writeFile("sessions.log", "first\nsecond\n");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");
        }

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "first");

            assertLine(reader, 2L, "second");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void rejectsReadingAfterClosure() throws IOException {

        Path file = writeFile("closed.log", "message");

        LogLineReader reader = source.open(file);

        reader.close();

        Assertions.assertThrows(IOException.class, reader::readNext);
    }

    @Test
    void releasesFileAfterNormalProcessing() throws IOException {

        Path file = writeFile("releasable.log", "message");

        try (LogLineReader reader = source.open(file)) {

            assertLine(reader, 1L, "message");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }

        Files.delete(file);

        Assertions.assertFalse(Files.exists(file));
    }

    @Test
    void releasesFileAfterFatalProcessingFailure() throws IOException {

        Path file = Files.write(tempDirectory.resolve("invalid.log"), new byte[]{(byte) 0xFF});

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertThrows(CharacterCodingException.class, reader::readNext);
        }

        Files.delete(file);

        Assertions.assertFalse(Files.exists(file));
    }

    @Test
    void rejectsSymbolicLink() throws IOException {

        Path target = writeFile("target.log", "message");

        Path link = createSymbolicLink(tempDirectory.resolve("link.log"), target);

        Assertions.assertThrows(IOException.class, () -> source.open(link));
    }

    @Test
    void rejectsSymbolicParentDirectory() throws IOException {

        Path directory = Files.createDirectory(tempDirectory.resolve("target-directory"));

        Files.writeString(directory.resolve("application.log"), "message", StandardCharsets.UTF_8);

        Path link = createSymbolicLink(tempDirectory.resolve("linked-directory"), directory);

        Assertions.assertThrows(IOException.class, () -> source.open(link.resolve("application.log")));
    }

    @Test
    void resourceLimitDiagnosticDoesNotExposeRawContent() throws IOException {

        String secret = "synthetic-secret-value";

        String content = secret + "a".repeat(BoundedLogReader.MAX_LINE_LENGTH);

        Path file = writeFile("private-name.log", content);

        try (LogLineReader reader = source.open(file)) {

            InputResourceLimitException exception = Assertions.assertThrows(InputResourceLimitException.class,
                    reader::readNext);

            Assertions.assertFalse(exception.getMessage().contains(secret));

            Assertions.assertFalse(exception.getMessage().contains(file.toString()));
        }
    }

    private Path writeFile(String filename, String content) throws IOException {

        return Files.writeString(tempDirectory.resolve(filename), content, StandardCharsets.UTF_8);
    }

    private Path createFileWithSize(String filename, long size) throws IOException {

        Path file = tempDirectory.resolve(filename);

        try (RandomAccessFile access = new RandomAccessFile(file.toFile(), "rw")) {

            access.setLength(size);
        }

        return file;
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

    private void assertLine(LogLineReader reader, long expectedNumber, String expectedContent) throws IOException {

        RawLogLine line = reader.readNext().orElseThrow();

        Assertions.assertEquals(expectedNumber, line.lineNumber());

        Assertions.assertEquals(expectedContent, line.content());
    }
}
