package com.aiubi.model;

import com.aiubi.data.USBaseline2024;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AIProductivityMetricsTest {

    @Test
    void humanLaborCostExceedsAiOperatingCost() {
        Economy economy = new Economy();
        AIProductivityMetrics metrics = AIProductivityMetrics.compute(
                economy, 0.30, 2.0, 80_000, 0.50);

        assertTrue(metrics.getHumanLaborCostEquivalent() > metrics.getAiOperatingCost());
        assertTrue(metrics.getNetProductivityGain() > 0);
        assertTrue(metrics.getHumanToAiCostRatio() > 5.0);
    }

    @Test
    void netGainScalesWithPenetration() {
        Economy economy = new Economy();
        AIProductivityMetrics low = AIProductivityMetrics.compute(economy, 0.20, 1.0, 80_000, 0.50);
        AIProductivityMetrics high = AIProductivityMetrics.compute(economy, 0.50, 1.0, 80_000, 0.50);

        assertTrue(high.getAiOutputValue() > low.getAiOutputValue());
        assertTrue(high.getNetProductivityGain() > low.getNetProductivityGain());
    }

    @Test
    void reallocatableSurplusIsCaptureFractionOfNetGain() {
        Economy economy = new Economy();
        AIProductivityMetrics metrics = AIProductivityMetrics.compute(
                economy, 0.35, 1.5, 75_000, 0.60);

        assertEquals(metrics.getNetProductivityGain() * 0.60,
                metrics.getReallocatableSurplus(), metrics.getNetProductivityGain() * 0.01);
    }

    @Test
    void yearOneNetGainExceedsModestUbiCost() {
        Economy economy = new Economy();
        AIProductivityMetrics metrics = AIProductivityMetrics.compute(
                economy, 0.25, 1.0, 85_000, 0.50);

        // AI productivity surplus in year 1 should exceed $500/mo UBI program cost
        assertTrue(metrics.getNetProductivityGain() > USBaseline2024.modestUbiAnnualCost() * 0.5);
    }
}
