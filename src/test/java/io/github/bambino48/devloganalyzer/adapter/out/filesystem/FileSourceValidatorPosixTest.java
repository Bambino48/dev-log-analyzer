package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFilePermission;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifies filesystem validation against native Linux permissions and special filesystem objects.
 */
@EnabledOnOs(OS.LINUX)
class FileSourceValidatorPosixTest {

    @TempDir
    Path tempDirectory;

    private final FileSourceValidator validator = new FileSourceValidator();

    @Test
    void rejectsUnreadableRegularFile() throws IOException {

        Path file = Files.writeString(tempDirectory.resolve("unreadable.log"), "synthetic log content",
                StandardCharsets.UTF_8);

        Set<PosixFilePermission> originalPermissions = Files.getPosixFilePermissions(file);

        try {

            Files.setPosixFilePermissions(file, Set.of());

            Assertions.assertFalse(Files.isReadable(file), "Permission fixture must be unreadable.");

            IOException failure = Assertions.assertThrows(IOException.class, () -> validator.validate(file));

            Assertions.assertEquals("Input source is not readable.", failure.getMessage());

        } finally {

            Files.setPosixFilePermissions(file, originalPermissions);
        }
    }

    @Test
    void rejectsNamedPipe() throws IOException, InterruptedException {

        Path pipe = tempDirectory.resolve("input.fifo");

        Process process = new ProcessBuilder("mkfifo", pipe.toString()).redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.DISCARD).start();

        try {

            boolean completed = process.waitFor(10L, TimeUnit.SECONDS);

            Assertions.assertTrue(completed, "FIFO fixture creation timed out.");

            Assertions.assertEquals(0, process.exitValue());

        } finally {

            if (process.isAlive()) {
                process.destroyForcibly();
            }
        }

        BasicFileAttributes attributes = Files.readAttributes(pipe, BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);

        Assertions.assertTrue(attributes.isOther());

        IOException failure = Assertions.assertThrows(IOException.class, () -> validator.validate(pipe));

        Assertions.assertEquals("Unsupported filesystem path component.", failure.getMessage());
    }

    @Test
    void rejectsCharacterDevice() throws IOException {

        Path device = Path.of("/dev/null");

        BasicFileAttributes attributes = Files.readAttributes(device, BasicFileAttributes.class,
                LinkOption.NOFOLLOW_LINKS);

        Assertions.assertTrue(attributes.isOther());

        IOException failure = Assertions.assertThrows(IOException.class, () -> validator.validate(device));

        Assertions.assertEquals("Unsupported filesystem path component.", failure.getMessage());
    }

    @Test
    void acceptsReadOnlyRegularFile() throws IOException {

        Path file = Files.writeString(tempDirectory.resolve("readonly.log"), "synthetic log content",
                StandardCharsets.UTF_8);

        Set<PosixFilePermission> originalPermissions = Files.getPosixFilePermissions(file);

        try {

            Files.setPosixFilePermissions(file, PosixFilePermissions.fromString("r--------"));

            Assertions.assertTrue(Files.isReadable(file));

            Assertions.assertFalse(Files.isWritable(file));

            Assertions.assertEquals(file.toAbsolutePath(), validator.validate(file));

        } finally {

            Files.setPosixFilePermissions(file, originalPermissions);
        }
    }
}
