package com.aiubi.model;

import com.aiubi.data.USBaseline2024;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UBIPolicyTest {

    @Test
    void zeroUbiHasZeroCost() {
        UBIPolicy ubi = new UBIPolicy();
        assertEquals(0.0, ubi.computeAnnualCost(USBaseline2024.POPULATION, 100.0));
    }

    @Test
    void ubiCostIncludesAdminOverhead() {
        UBIPolicy ubi = new UBIPolicy(12_000, 0.03, false, 1.0);
        double cost = ubi.computeAnnualCost(100, 100.0);
        assertEquals(100 * 12_000 * 1.03, cost, 1.0);
    }

    @Test
    void inflationIndexingIncreasesCost() {
        UBIPolicy ubi = new UBIPolicy(12_000, 0.0, true, 1.0);
        double baseCost = ubi.computeAnnualCost(100, 100.0);
        double inflatedCost = ubi.computeAnnualCost(100, 110.0);
        assertTrue(inflatedCost > baseCost);
    }
}
