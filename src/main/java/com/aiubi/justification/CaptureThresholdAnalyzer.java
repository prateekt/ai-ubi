package com.aiubi.justification;

import com.aiubi.data.USBaseline2024;
import com.aiubi.model.MacroState;
import com.aiubi.simulation.Scenario;
import com.aiubi.simulation.ScenarioLoader;
import com.aiubi.simulation.SimulationEngine;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Finds the minimum AI surplus capture rate required for fiscal sustainability
 * at each UBI tier, holding other policy parameters fixed.
 */
public class CaptureThresholdAnalyzer {

    public record ThresholdResult(
            double ubiAnnualAmount,
            double monthlyUbi,
            double minCaptureRate,
            int firstSustainableYear,
            boolean achievable
    ) {}

    private static final double MIN_CAPTURE = 0.05;
    private static final double MAX_CAPTURE = 0.95;
    private static final int MAX_FIRST_SURPLUS_YEAR = 2034;

    public List<ThresholdResult> analyzeDefaultTiers() {
        double[] tiers = {
                USBaseline2024.UBI_ANCHOR_LOW,
                USBaseline2024.UBI_ANCHOR_MID,
                USBaseline2024.UBI_ANCHOR_HIGH,
                USBaseline2024.UBI_ANCHOR_LUXURY
        };
        List<ThresholdResult> results = new ArrayList<>();
        for (double tier : tiers) {
            results.add(findThreshold(tier));
        }
        return results;
    }

    public ThresholdResult findThreshold(double ubiAnnualAmount) {
        try {
            return findThresholdInternal(ubiAnnualAmount);
        } catch (Exception e) {
            throw new RuntimeException("Capture threshold analysis failed", e);
        }
    }

    private ThresholdResult findThresholdInternal(double ubiAnnualAmount) throws Exception {
        double bestCapture = MAX_CAPTURE;
        int bestYear = -1;
        boolean found = false;

        // Linear scan: first sustainable capture rate = minimum required
        for (int capturePct = 5; capturePct <= 95; capturePct++) {
            double capture = capturePct / 100.0;
            Scenario scenario = new ScenarioLoader().load(Path.of("scenarios/freedom-dividend.json"));
            scenario.getUbiPolicy().setAnnualAmount(ubiAnnualAmount);
            scenario.getAiDynamics().setAiSurplusCaptureRate(capture);
            List<MacroState> history = new SimulationEngine(scenario).run();
            if (SimulationEngine.isStableFromFirstSurplus(history)) {
                int firstYear = SimulationEngine.firstSustainableYear(history);
                if (firstYear > 0 && firstYear <= MAX_FIRST_SURPLUS_YEAR) {
                    bestCapture = capture;
                    bestYear = firstYear;
                    found = true;
                    break;
                }
            }
        }

        return new ThresholdResult(
                ubiAnnualAmount,
                ubiAnnualAmount / 12.0,
                found ? bestCapture : MAX_CAPTURE,
                bestYear,
                found);
    }
}
