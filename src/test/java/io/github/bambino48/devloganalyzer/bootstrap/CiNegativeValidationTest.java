package io.github.bambino48.devloganalyzer.bootstrap;

import static org.junit.jupiter.api.Assertions.fail;

import org.junit.jupiter.api.Test;

class CiNegativeValidationTest {

    @Test
    void shouldDemonstrateContinuousIntegrationFailure() {
        fail("CI-NEG-001: intentional failure for pipeline validation");
    }
}
