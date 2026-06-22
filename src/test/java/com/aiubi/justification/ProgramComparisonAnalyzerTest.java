package com.aiubi.justification;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProgramComparisonAnalyzerTest {

    @Test
    void aiNetGainComparableToMajorPrograms() {
        var comparisons = new ProgramComparisonAnalyzer().compare2024();
        var aiGain = comparisons.stream()
                .filter(c -> c.item().contains("AI net productivity"))
                .findFirst().orElseThrow();
        assertTrue(aiGain.annualAmount() > 1_000_000_000_000.0);
        assertTrue(aiGain.multipleOfSocialSecurity() > 1.0);
    }
}
