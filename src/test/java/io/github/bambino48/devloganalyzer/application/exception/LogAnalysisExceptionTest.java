package io.github.bambino48.devloganalyzer.application.exception;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

final class LogAnalysisExceptionTest {

    @Test
    void shouldPreserveOriginalCause() {

        final IOException cause = new IOException("Synthetic input failure.");

        final LogAnalysisException exception = new LogAnalysisException(cause);

        assertSame(cause, exception.getCause());
    }

    @Test
    void shouldExposeControlledDiagnosticMessage() {

        final IOException cause = new IOException("Synthetic confidential diagnostic.");

        final LogAnalysisException exception = new LogAnalysisException(cause);

        assertEquals("Log analysis could not be completed.", exception.getMessage());
    }

    @Test
    void shouldNotExposeSensitiveCauseInPrimaryDiagnostic() {

        final String sensitiveValue = "SYNTHETIC_SECRET_28";

        final IOException cause = new IOException(sensitiveValue);

        final LogAnalysisException exception = new LogAnalysisException(cause);

        assertFalse(exception.getMessage().contains(sensitiveValue));
        assertFalse(exception.toString().contains(sensitiveValue));
    }

    @Test
    void shouldPreserveResourceLimitFailure() {

        final InputResourceLimitException cause = new InputResourceLimitException("Synthetic resource limit exceeded.");

        final LogAnalysisException exception = new LogAnalysisException(cause);

        assertSame(cause, exception.getCause());
    }

    @ParameterizedTest
    @NullSource
    void shouldRejectMissingCause(final IOException cause) {

        assertThrows(NullPointerException.class, () -> {
            final LogAnalysisException exception = new LogAnalysisException(cause);
            assertSame(cause, exception.getCause());
        });
    }
}
