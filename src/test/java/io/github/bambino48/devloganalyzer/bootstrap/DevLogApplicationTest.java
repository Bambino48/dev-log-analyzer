
package io.github.bambino48.devloganalyzer.bootstrap;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.parallel.Isolated;

@Isolated
@DisplayName("DevLogAnalyzer application startup contract")
class DevLogApplicationTest {

    private static final List<String> EXPECTED_OUTPUT = List.of("DevLogAnalyzer",
            "Application foundation initialized successfully.");

    private static final long PROCESS_TIMEOUT_SECONDS = 15L;

    @Test
    @DisplayName("Should produce the expected application startup messages")
    void shouldProduceExpectedStartupMessages() {

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;

        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();

        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(outputBuffer, true, StandardCharsets.UTF_8);

                PrintStream capturedErr = new PrintStream(errorBuffer, true, StandardCharsets.UTF_8)) {

            try {
                System.setOut(capturedOut);
                System.setErr(capturedErr);

                DevLogApplication.main(new String[0]);

            } finally {
                System.setOut(originalOut);
                System.setErr(originalErr);
            }
        }

        List<String> actualOutput = outputBuffer.toString(StandardCharsets.UTF_8).lines().toList();

        String actualError = errorBuffer.toString(StandardCharsets.UTF_8);

        assertAll(() -> assertEquals(EXPECTED_OUTPUT, actualOutput), () -> assertEquals("", actualError));
    }

    @Test
    @DisplayName("Should start and terminate successfully in an isolated JVM")
    void shouldStartSuccessfullyInIsolatedJvm(@TempDir Path temporaryDirectory)
            throws IOException, InterruptedException {

        Path javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java");

        if (!Files.isRegularFile(javaExecutable)) {
            javaExecutable = Path.of(System.getProperty("java.home"), "bin", "java.exe");
        }

        assertTrue(Files.isRegularFile(javaExecutable), "Java executable must exist.");

        Path classesDirectory = Path.of("target", "classes").toAbsolutePath();

        assertTrue(Files.isDirectory(classesDirectory), "Compiled application classes must exist.");

        Path outputFile = temporaryDirectory.resolve("startup-output.txt");

        Path errorFile = temporaryDirectory.resolve("startup-error.txt");

        ProcessBuilder processBuilder = new ProcessBuilder(javaExecutable.toString(), "-Dfile.encoding=UTF-8", "-cp",
                classesDirectory.toString(), DevLogApplication.class.getName());

        processBuilder.directory(temporaryDirectory.toFile());
        processBuilder.redirectOutput(outputFile.toFile());
        processBuilder.redirectError(errorFile.toFile());

        Process process = processBuilder.start();

        try {
            boolean completed = process.waitFor(PROCESS_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            assertTrue(completed, "Application startup exceeded the timeout.");

            List<String> actualOutput = Files.readAllLines(outputFile, StandardCharsets.UTF_8);

            String actualError = Files.readString(errorFile, StandardCharsets.UTF_8);

            assertAll(() -> assertEquals(0, process.exitValue()), () -> assertEquals(EXPECTED_OUTPUT, actualOutput),
                    () -> assertEquals("", actualError));

        } finally {
            if (process.isAlive()) {
                process.destroyForcibly();

                assertTrue(process.waitFor(5L, TimeUnit.SECONDS), "Child process must terminate after cleanup.");
            }
        }
    }
}
