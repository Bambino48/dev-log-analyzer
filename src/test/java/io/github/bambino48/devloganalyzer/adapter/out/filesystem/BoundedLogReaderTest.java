package io.github.bambino48.devloganalyzer.adapter.out.filesystem;

import io.github.bambino48.devloganalyzer.application.exception.InputResourceLimitException;
import io.github.bambino48.devloganalyzer.application.model.RawLogLine;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class BoundedLogReaderTest {

    @Test
    void rejectsNullReader() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> new BoundedLogReader(null, 10));
    }

    @Test
    void rejectsZeroLineLimit() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> new BoundedLogReader(new StringReader(""), 0));
    }

    @Test
    void rejectsNegativeLineLimit() {

        Assertions.assertThrows(IllegalArgumentException.class, () -> new BoundedLogReader(new StringReader(""), -1));
    }

    @Test
    void acceptsEmptyInput() throws IOException {

        try (BoundedLogReader reader = createReader("", 10)) {

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void readsUnterminatedFinalLine() throws IOException {

        try (BoundedLogReader reader = createReader("hello", 10)) {

            assertLine(reader, 1L, "hello");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void readsLfSeparatedLines() throws IOException {

        try (BoundedLogReader reader = createReader("first\nsecond\nthird\n", 10)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");
            assertLine(reader, 3L, "third");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void readsCrLfSeparatedLines() throws IOException {

        try (BoundedLogReader reader = createReader("first\r\nsecond\r\n", 10)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void readsMixedSupportedLineEndings() throws IOException {

        try (BoundedLogReader reader = createReader("first\nsecond\r\nthird", 10)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "second");
            assertLine(reader, 3L, "third");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void doesNotCreateArtificialTrailingLine() throws IOException {

        try (BoundedLogReader reader = createReader("hello\n", 10)) {

            assertLine(reader, 1L, "hello");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesEmptyPhysicalLines() throws IOException {

        try (BoundedLogReader reader = createReader("\n\n", 10)) {

            assertLine(reader, 1L, "");
            assertLine(reader, 2L, "");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesEmptyCrLfLines() throws IOException {

        try (BoundedLogReader reader = createReader("\r\n\r\n", 10)) {

            assertLine(reader, 1L, "");
            assertLine(reader, 2L, "");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesBlankLineContent() throws IOException {

        try (BoundedLogReader reader = createReader(" \t \n", 10)) {

            assertLine(reader, 1L, " \t ");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesIsolatedCarriageReturn() throws IOException {

        try (BoundedLogReader reader = createReader("a\rb\n", 10)) {

            assertLine(reader, 1L, "a\rb");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesTrailingIsolatedCarriageReturn() throws IOException {

        try (BoundedLogReader reader = createReader("abc\r", 10)) {

            assertLine(reader, 1L, "abc\r");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesConsecutiveCarriageReturns() throws IOException {

        try (BoundedLogReader reader = createReader("a\r\r\n", 10)) {

            assertLine(reader, 1L, "a\r");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void skipsInitialByteOrderMark() throws IOException {

        try (BoundedLogReader reader = createReader("\uFEFFhello\n", 10)) {

            assertLine(reader, 1L, "hello");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void acceptsByteOrderMarkOnlyInput() throws IOException {

        try (BoundedLogReader reader = createReader("\uFEFF", 10)) {

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void preservesNonInitialByteOrderMark() throws IOException {

        try (BoundedLogReader reader = createReader("a\uFEFFb\n\uFEFFc", 10)) {

            assertLine(reader, 1L, "a\uFEFFb");
            assertLine(reader, 2L, "\uFEFFc");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void skipsOnlyOneInitialByteOrderMark() throws IOException {

        try (BoundedLogReader reader = createReader("\uFEFF\uFEFFa", 10)) {

            assertLine(reader, 1L, "\uFEFFa");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void acceptsLineAtExactLimit() throws IOException {

        try (BoundedLogReader reader = createReader("abcde", 5)) {

            assertLine(reader, 1L, "abcde");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void excludesLfFromLineLength() throws IOException {

        try (BoundedLogReader reader = createReader("abcde\n", 5)) {

            assertLine(reader, 1L, "abcde");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void excludesCrLfFromLineLength() throws IOException {

        try (BoundedLogReader reader = createReader("abcde\r\n", 5)) {

            assertLine(reader, 1L, "abcde");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void rejectsLineAboveLimit() throws IOException {

        try (BoundedLogReader reader = createReader("abcdef\n", 5)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void countsIsolatedCarriageReturnTowardsLimit() throws IOException {

        try (BoundedLogReader reader = createReader("abcde\r", 5)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void rejectsPendingCarriageReturnAboveLimit() throws IOException {

        try (BoundedLogReader reader = createReader("abcde\ra", 5)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void preservesUnicodeContent() throws IOException {

        String content = "Caf\u00E9 \u6F22\u5B57";

        try (BoundedLogReader reader = createReader(content, 20)) {

            assertLine(reader, 1L, content);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void countsSupplementaryCharacterAsTwoCodeUnits() throws IOException {

        String content = "\uD83D\uDE00";

        try (BoundedLogReader reader = createReader(content, 2)) {

            assertLine(reader, 1L, content);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void rejectsSupplementaryCharacterAboveCodeUnitLimit() throws IOException {

        try (BoundedLogReader reader = createReader("\uD83D\uDE00", 1)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void acceptsOfficialMaximumLineLength() throws IOException {

        String content = "a".repeat(BoundedLogReader.MAX_LINE_LENGTH);

        try (BoundedLogReader reader = createReader(content + "\r\n", BoundedLogReader.MAX_LINE_LENGTH)) {

            assertLine(reader, 1L, content);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void rejectsOfficialMaximumLineLengthPlusOne() throws IOException {

        String content = "a".repeat(BoundedLogReader.MAX_LINE_LENGTH + 1);

        try (BoundedLogReader reader = createReader(content, BoundedLogReader.MAX_LINE_LENGTH)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);
        }
    }

    @Test
    void maintainsPhysicalLineNumbering() throws IOException {

        try (BoundedLogReader reader = createReader("first\n\nthird\n", 10)) {

            assertLine(reader, 1L, "first");
            assertLine(reader, 2L, "");
            assertLine(reader, 3L, "third");

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void returnsStableEndOfInput() throws IOException {

        try (BoundedLogReader reader = createReader("hello", 10)) {

            assertLine(reader, 1L, "hello");

            Assertions.assertTrue(reader.readNext().isEmpty());
            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void cannotResumeAfterLineLimitFailure() throws IOException {

        try (BoundedLogReader reader = createReader("abcdef\nok\n", 5)) {

            Assertions.assertThrows(InputResourceLimitException.class, reader::readNext);

            Assertions.assertThrows(IOException.class, reader::readNext);
        }
    }

    @Test
    void propagatesUnderlyingReadFailure() throws IOException {

        try (BoundedLogReader reader = new BoundedLogReader(new FailingReader(), 10)) {

            Assertions.assertThrows(IOException.class, reader::readNext);

            Assertions.assertThrows(IOException.class, reader::readNext);
        }
    }

    @Test
    void propagatesStrictUtf8DecodingFailure() throws IOException {

        byte[] invalidUtf8 = {(byte) 0xC3, (byte) 0x28};

        try (BoundedLogReader reader = createUtf8Reader(invalidUtf8, 10)) {

            Assertions.assertThrows(CharacterCodingException.class, reader::readNext);

            Assertions.assertThrows(IOException.class, reader::readNext);
        }
    }

    @Test
    void readsValidUtf8Content() throws IOException {

        String content = "Caf\u00E9 \uD83D\uDE00";

        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        try (BoundedLogReader reader = createUtf8Reader(bytes, 20)) {

            assertLine(reader, 1L, content);

            Assertions.assertTrue(reader.readNext().isEmpty());
        }
    }

    @Test
    void doesNotExposeRawContentInLimitDiagnostic() throws IOException {

        try (BoundedLogReader reader = createReader("synthetic-secret-value", 5)) {

            InputResourceLimitException exception = Assertions.assertThrows(InputResourceLimitException.class,
                    reader::readNext);

            Assertions.assertFalse(exception.getMessage().contains("synthetic-secret-value"));
        }
    }

    @Test
    void closesUnderlyingReader() throws IOException {

        CloseTrackingReader delegate = new CloseTrackingReader();

        try (BoundedLogReader reader = new BoundedLogReader(delegate, 10)) {

            Assertions.assertEquals(0, delegate.closeCount);
            Assertions.assertTrue(reader.readNext().isEmpty());
        }

        Assertions.assertEquals(1, delegate.closeCount);
    }

    @Test
    void closesUnderlyingReaderOnlyOnce() throws IOException {

        CloseTrackingReader delegate = new CloseTrackingReader();

        BoundedLogReader reader = new BoundedLogReader(delegate, 10);

        reader.close();
        reader.close();

        Assertions.assertEquals(1, delegate.closeCount);
    }

    @Test
    void rejectsReadAfterClosure() throws IOException {

        BoundedLogReader reader = createReader("hello", 10);

        reader.close();

        Assertions.assertThrows(IOException.class, reader::readNext);
    }

    @Test
    void propagatesUnderlyingCloseFailure() throws IOException {

        BoundedLogReader reader = new BoundedLogReader(new CloseFailingReader(), 10);

        Assertions.assertThrows(IOException.class, reader::close);

        Assertions.assertThrows(IOException.class, reader::readNext);
    }

    private BoundedLogReader createReader(String content, int limit) {

        return new BoundedLogReader(new StringReader(content), limit);
    }

    private BoundedLogReader createUtf8Reader(byte[] content, int limit) {

        InputStreamReader reader = new InputStreamReader(new ByteArrayInputStream(content),
                StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT));

        return new BoundedLogReader(reader, limit);
    }

    private void assertLine(BoundedLogReader reader, long expectedNumber, String expectedContent) throws IOException {

        Optional<RawLogLine> result = reader.readNext();

        Assertions.assertTrue(result.isPresent());

        RawLogLine line = result.orElseThrow();

        Assertions.assertEquals(expectedNumber, line.lineNumber());

        Assertions.assertEquals(expectedContent, line.content());
    }

    private static final class FailingReader extends Reader {

        @Override
        public int read(char[] buffer, int offset, int length) throws IOException {

            throw new IOException("Synthetic character read failure.");
        }

        @Override
        public void close() {
            // No external resource is owned by this test fixture.
        }
    }

    private static final class CloseTrackingReader extends Reader {

        private int closeCount;

        @Override
        public int read(char[] buffer, int offset, int length) {

            return -1;
        }

        @Override
        public void close() {

            closeCount++;
        }
    }

    private static final class CloseFailingReader extends Reader {

        @Override
        public int read(char[] buffer, int offset, int length) {

            return -1;
        }

        @Override
        public void close() throws IOException {

            throw new IOException("Synthetic resource closure failure.");
        }
    }
}
