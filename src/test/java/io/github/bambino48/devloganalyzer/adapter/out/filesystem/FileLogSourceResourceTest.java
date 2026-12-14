package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import io.github.bambino48.devloganalyzer.application.port.out.LogLineReader;
import io.github.bambino48.devloganalyzer.application.port.out.LogSource;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies effective resource limits against real local files.
 */
class FileLogSourceResourceTest {

    private static final int PHYSICAL_LINE_BYTES = 1_024;

    private static final int GENERATION_BUFFER_BYTES = 8_192;

    private static final long MAX_FILE_BYTES = FileSourceValidator.MAX_FILE_SIZE_BYTES;

    private static final long EXPECTED_LINE_COUNT = MAX_FILE_BYTES / PHYSICAL_LINE_BYTES;

    private static final long REFERENCE_HEAP_BYTES = 256L * 1024L * 1024L;

    private static final String EXPECTED_CONTENT = "a".repeat(PHYSICAL_LINE_BYTES - 1);

    @TempDir
    Path tempDirectory;

    private final LogSource source = new FileLogSource();

    @Test
    void readsCompleteFileAtMaximumSize() throws IOException {

        Path file = createMaximumSizeFile("maximum-valid.log");

        Assertions.assertEquals(MAX_FILE_BYTES, Files.size(file));

        long lineCount;

        try (LogLineReader reader = source.open(file)) {

            lineCount = consumeAndValidateLines(reader);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }

        Assertions.assertEquals(EXPECTED_LINE_COUNT, lineCount);

        Assertions.assertEquals(MAX_FILE_BYTES, Files.size(file));
    }

    @Test
    void readsMaximumSizeFileUnderReferenceHeap() throws IOException {

        long actualHeapLimit = Runtime.getRuntime().maxMemory();

        if (Boolean.getBoolean("devlog.requireBoundedHeap")) {

            Assertions.assertTrue(actualHeapLimit <= REFERENCE_HEAP_BYTES,
                    "Test JVM exceeds the reference heap limit.");
        }

        Path file = createMaximumSizeFile("bounded-heap.log");

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertEquals(EXPECTED_LINE_COUNT, consumeAndValidateLines(reader));
        }
    }

    @Test
    void rejectsFileAboveMaximumSize() throws IOException {

        Path file = createMaximumSizeFile("oversized.log");

        Files.write(file, new byte[]{'a'}, StandardOpenOption.APPEND);

        Assertions.assertEquals(MAX_FILE_BYTES + 1L, Files.size(file));

        Assertions.assertThrows(InputResourceLimitException.class, () -> {
            try (LogLineReader reader = source.open(file)) {

                Assertions.fail("Oversized source was accepted: " + reader.readNext().isPresent());
            }
        });
    }

    @Test
    void detectsFileGrowthAfterOpening() throws IOException {

        Path file = createMaximumSizeFile("growing.log");

        try (LogLineReader reader = source.open(file)) {

            Files.write(file, "additional-line\n".getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);

            Assertions.assertTrue(Files.size(file) > MAX_FILE_BYTES);

            Assertions.assertThrows(InputResourceLimitException.class, () -> Assertions
                    .fail("Oversized input completed with " + consumeAndValidateLines(reader) + " lines."));
        }
    }

    @Test
    void cannotResumeAfterEffectiveByteLimitFailure() throws IOException {

        Path file = createMaximumSizeFile("terminal-limit.log");

        try (LogLineReader reader = source.open(file)) {

            Files.write(file, "extra\n".getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);

            Assertions.assertThrows(InputResourceLimitException.class, () -> Assertions
                    .fail("Oversized input completed with " + consumeAndValidateLines(reader) + " lines."));

            Assertions.assertThrows(IOException.class, reader::readNext);

            Assertions.assertThrows(IOException.class, reader::readNext);
        }
    }

    @Test
    void preservesMaximumSizeSourceIntegrity() throws IOException, NoSuchAlgorithmException {

        Path file = createMaximumSizeFile("integrity.log");

        byte[] originalDigest = calculateSha256(file);

        try (LogLineReader reader = source.open(file)) {

            Assertions.assertEquals(EXPECTED_LINE_COUNT, consumeAndValidateLines(reader));
        }

        byte[] finalDigest = calculateSha256(file);

        Assertions.assertArrayEquals(originalDigest, finalDigest);

        Assertions.assertEquals(MAX_FILE_BYTES, Files.size(file));
    }

    private Path createMaximumSizeFile(String filename) throws IOException {

        Path file = tempDirectory.resolve(filename);

        byte[] block = createGenerationBlock();

        long blockCount = MAX_FILE_BYTES / block.length;

        try (OutputStream output = Files.newOutputStream(file, StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {

            for (long index = 0; index < blockCount; index++) {
                output.write(block);
            }
        }

        return file;
    }

    private byte[] createGenerationBlock() {

        byte[] block = new byte[GENERATION_BUFFER_BYTES];

        Arrays.fill(block, (byte) 'a');

        for (int index = PHYSICAL_LINE_BYTES - 1; index < block.length; index += PHYSICAL_LINE_BYTES) {

            block[index] = (byte) '\n';
        }

        return block;
    }

    private long consumeAndValidateLines(LogLineReader reader) throws IOException {

        long count = 0L;

        Optional<RawLogLine> next = reader.readNext();

        while (next.isPresent()) {

            RawLogLine line = next.orElseThrow();

            count++;

            Assertions.assertEquals(count, line.lineNumber());

            Assertions.assertEquals(EXPECTED_CONTENT, line.content());

            next = reader.readNext();
        }

        return count;
    }

    private byte[] calculateSha256(Path file) throws IOException, NoSuchAlgorithmException {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        try (DigestInputStream input = new DigestInputStream(Files.newInputStream(file), digest)) {

            input.transferTo(OutputStream.nullOutputStream());
        }

        return digest.digest();
    }
}
