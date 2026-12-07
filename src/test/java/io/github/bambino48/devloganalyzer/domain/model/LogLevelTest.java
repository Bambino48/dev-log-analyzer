
package io.github.bambino48.devloganalyzer.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumSet;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Log level contract")
class LogLevelTest {

    @Test
    @DisplayName("Should expose exactly the six supported severity levels")
    void shouldExposeSupportedSeverityLevels() {

        EnumSet<LogLevel> expectedLevels = EnumSet.of(LogLevel.TRACE, LogLevel.DEBUG, LogLevel.INFO, LogLevel.WARN,
                LogLevel.ERROR, LogLevel.FATAL);

        EnumSet<LogLevel> actualLevels = EnumSet.allOf(LogLevel.class);

        assertEquals(expectedLevels, actualLevels);
    }
}
