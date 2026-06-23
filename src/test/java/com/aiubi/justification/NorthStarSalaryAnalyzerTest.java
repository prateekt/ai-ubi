package com.aiubi.justification;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NorthStarSalaryAnalyzerTest {

    @Test
    void salaryDividendExceedsGdpAndPoolCoversSmallFraction() throws Exception {
        var a = new NorthStarSalaryAnalyzer().analyze();

        assertEquals(250_000.0, a.annualSalaryTarget());
        assertTrue(a.annualProgramCost() > 80_000_000_000_000.0);
        assertTrue(a.gdpMultipleRequired() > 2.5);
        assertTrue(a.pctOfNorthStar2024() < 5.0);
        assertTrue(a.poolCoversPctOfSalaryDividend2024() < 5.0);
        assertTrue(a.beyondHorizonWithoutFurtherGrowth());
    }

    @Test
    void projected2053FairShareStillBelowNorthStar() throws Exception {
        var a = new NorthStarSalaryAnalyzer().analyze();
        assertTrue(a.pctOfNorthStar2053() < 100.0);
        assertTrue(a.perCapitaIfFullyShared2053() > a.perCapitaFairShare2024());
    }
}
